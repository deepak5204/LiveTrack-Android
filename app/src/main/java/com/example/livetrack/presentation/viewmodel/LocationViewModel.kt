package com.example.livetrack.presentation.viewmodel


import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.livetrack.data.repository.LocationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch


@HiltViewModel
class LocationViewModel @Inject constructor(
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LocationUiState())
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()

    private val _isTracking = MutableStateFlow(false)
    val isTracking = _isTracking.asStateFlow()

    private val _locations = MutableStateFlow<List<Location>>(emptyList())
    val locations = _locations.asStateFlow()


    private val _totalDistanceMeters = MutableStateFlow(0f)
    val totalDistanceMeters = _totalDistanceMeters.asStateFlow()

    private var previousLocation: Location? = null

    private companion object {
        private const val MAX_ACCURACY_METERS = 100f
    }

    private var trackingJob: Job? = null

    fun fetchCurrentLocation() {
        viewModelScope.launch {
            _uiState.value = LocationUiState(isLoading = true)

            try {
                val location = locationRepository.getCurrentLocation()

                if (location != null) {
                    _uiState.value = LocationUiState(
                        latitude = location.latitude,
                        longitude = location.longitude,
                        accuracy = location.accuracy
                    )
                } else {
                    _uiState.value = LocationUiState(
                        errorMessage = "Unable to retrieve current location."
                    )
                }

            } catch (exception: SecurityException) {
                _uiState.value = LocationUiState(
                    errorMessage = "Location permission is required."
                )
            } catch (exception: Exception) {
                _uiState.value = LocationUiState(
                    errorMessage = exception.message
                        ?: "Something went wrong while fetching location."
                )
            }
        }
    }


    fun startTracking() {
        if (_isTracking.value) return

        trackingJob = viewModelScope.launch {
            _isTracking.value = true
            _locations.value = emptyList()

            locationRepository.trackLocation().catch { exception ->
                _isTracking.value = false
                // Handle tracking error
            }.collect { location ->
                _locations.value += location

                if (location.hasAccuracy() && location.accuracy <= MAX_ACCURACY_METERS) {
                    previousLocation?.let { previous ->

                        val distance = previous.distanceTo(location)

                        // Ignore tiny GPS fluctuations
                        if (distance >= 3f) {
                            _totalDistanceMeters.value += distance
                            previousLocation = location
                        }
                    } ?: run {
                        previousLocation = location
                    }
                }
            }
        }
    }

    fun stopTracking() {
        trackingJob?.cancel()
        trackingJob = null
        _isTracking.value = false
    }
}
