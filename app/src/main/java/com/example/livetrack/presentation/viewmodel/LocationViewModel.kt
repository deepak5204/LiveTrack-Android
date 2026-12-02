package com.example.livetrack.presentation.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.livetrack.data.repository.LocationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


@HiltViewModel
class LocationViewModel @Inject constructor(
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LocationUiState())
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()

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
}
