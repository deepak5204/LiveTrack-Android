
package com.example.livetrack.presentation.viewmodel

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.livetrack.data.repository.LocationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onCompletion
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
    val locations: StateFlow<List<Location>> = _locations.asStateFlow()

    private val _totalDistanceMeters = MutableStateFlow(0f)
    val totalDistanceMeters = _totalDistanceMeters.asStateFlow()

    private var previousLocation: Location? = null

    private var trackingJob: Job? = null

    private companion object {
        private const val MAX_ACCURACY_METERS = 10f
        private const val MIN_DISTANCE_METERS = 3f
    }

    // Fetch standalone current location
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

    // Start live tracking
    fun startTracking() {
        if (_isTracking.value) return

        trackingJob = viewModelScope.launch {

            _isTracking.value = true

            // Reset previous tracking session
            _locations.value = emptyList()
            _totalDistanceMeters.value = 0f
            previousLocation = null

            locationRepository.trackLocation()
                .catch { exception ->

                    if (exception is CancellationException) {
                        throw exception
                    }

                    _uiState.value = LocationUiState(
                        errorMessage = exception.message
                            ?: "Location tracking failed."
                    )
                }
                .onCompletion {
                    _isTracking.value = false
                    previousLocation = null
                }
                .collect { location ->

                    // Reject inaccurate locations
                    if (
                        !location.hasAccuracy() ||
                        location.accuracy > MAX_ACCURACY_METERS
                    ) {
                        return@collect
                    }

                    // Store every accurate tracking sample
                    _locations.value = _locations.value + location

                    val previous = previousLocation

                    if (previous == null) {
                        previousLocation = location
                        return@collect
                    }

                    val distance = previous.distanceTo(location)

                    if (distance >= MIN_DISTANCE_METERS) {
                        _totalDistanceMeters.value += distance

                        previousLocation = location
                    }
                }
        }
    }

    // Stop live tracking
    fun stopTracking() {
        trackingJob?.cancel()
        trackingJob = null

        _isTracking.value = false
        previousLocation = null
    }
}
