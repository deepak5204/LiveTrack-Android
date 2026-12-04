package com.example.livetrack.presentation.screen

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.livetrack.presentation.components.LiveMap
import com.example.livetrack.presentation.viewmodel.LocationViewModel
import kotlin.math.roundToInt

@Composable
fun LocationScreen(
    viewModel: LocationViewModel
) {
    val context = LocalContext.current

    val uiState by viewModel.uiState.collectAsState()
    val isTracking by viewModel.isTracking.collectAsState()
    val locations by viewModel.locations.collectAsState()
    val totalDistance by viewModel.totalDistanceMeters.collectAsState()

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->

        val hasPermission =
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true || permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (hasPermission) {
            viewModel.fetchCurrentLocation()
        }
    }

    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun requestLocationPermission(onGranted: () -> Unit) {
        if (hasLocationPermission()) {
            onGranted()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Text(
            text = "LiveTrack", style = MaterialTheme.typography.headlineLarge
        )

        LiveMap(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
            latitude = locations.lastOrNull()?.latitude ?: uiState.latitude,
            longitude = locations.lastOrNull()?.longitude ?: uiState.longitude,
            locations = locations
        )

        // Current Location Section
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Current Location", style = MaterialTheme.typography.titleLarge
                )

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
                            text = uiState.errorMessage ?: "Unable to fetch location",
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    else -> {
                        Text("Location not fetched yet")
                    }
                }

                Button(
                    onClick = {
                        requestLocationPermission {
                            viewModel.fetchCurrentLocation()
                        }
                    }, modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Get Current Location")
                }
            }
        }

        // Live Tracking Section
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Live Tracking", style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Status: ${
                        if (isTracking) "Active" else "Stopped"
                    }", color = if (isTracking) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )

                Text(
                    text = if (totalDistance < 1000f) {
                        "Distance: ${totalDistance.roundToInt()} m"
                    } else {
                        "Distance: %.2f km".format(totalDistance / 1000f)
                    }, style = MaterialTheme.typography.headlineMedium
                )

                Text("Locations received: ${locations.size}")

                locations.lastOrNull()?.let { location ->
                    Text("Latest Latitude: ${location.latitude}")
                    Text("Latest Longitude: ${location.longitude}")
                    Text("Accuracy: ${location.accuracy} meters")
                }

                if (isTracking) {
                    Button(
                        onClick = viewModel::stopTracking, modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Stop Tracking")
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            requestLocationPermission {
                                viewModel.startTracking()
                            }
                        }, modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Start Tracking")
                    }
                }
            }
        }
    }
}
