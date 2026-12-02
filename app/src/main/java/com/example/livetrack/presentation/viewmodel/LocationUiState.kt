package com.example.livetrack.presentation.viewmodel

data class LocationUiState(
    val isLoading: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val accuracy: Float? = null,
    val errorMessage: String? = null
)