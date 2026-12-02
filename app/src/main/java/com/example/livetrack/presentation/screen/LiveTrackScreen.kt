package com.example.livetrack.presentation.screen


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.livetrack.presentation.viewmodel.LocationViewModel

@Composable
fun LocationScreen(
    viewModel: LocationViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "LiveTrack",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { viewModel.fetchCurrentLocation() },
            enabled = !uiState.isLoading
        ) {
            Text("Get Current Location")
        }

        Spacer(modifier = Modifier.height(24.dp))

        when {
            uiState.isLoading -> {
                CircularProgressIndicator()
                Text("Fetching location...")
            }

            uiState.latitude != null && uiState.longitude != null -> {
                Text("Latitude: ${uiState.latitude}")
                Text("Longitude: ${uiState.longitude}")
                Text("Accuracy: ${uiState.accuracy} meters")
            }

            uiState.errorMessage != null -> {
                Text(
                    text = uiState.errorMessage ?: "No Location found. Please try again...",
                    color = MaterialTheme.colorScheme.error
                )
            }

            else -> {
                Text("Location not fetched yet")
            }
        }
    }
}
