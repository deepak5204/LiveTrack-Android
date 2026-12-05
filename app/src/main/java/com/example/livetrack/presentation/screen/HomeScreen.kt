package com.example.livetrack.presentation.screen

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.livetrack.presentation.components.CurrentLocationCard
import com.example.livetrack.presentation.components.LiveMap
import com.example.livetrack.presentation.components.LocationAction
import com.example.livetrack.presentation.components.checkDeviceLocationSettings
import com.example.livetrack.presentation.viewmodel.LocationViewModel


@Composable
fun HomeScreen(
    viewModel: LocationViewModel,
    onStartTracking: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var pendingAction by remember {
        mutableStateOf<LocationAction?>(null)
    }

    // Check whether either foreground location permission is granted
    fun hasLocationPermission(): Boolean {
        val fineLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return fineLocation || coarseLocation
    }

    // Handle the result after enabling device location
    val locationSettingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            when (pendingAction) {
                LocationAction.FETCH_LOCATION ->
                    viewModel.fetchCurrentLocation()

                LocationAction.START_TRACKING ->
                    onStartTracking()

                null -> Unit
            }
        } else {
            Toast.makeText(
                context,
                "Please enable device location to continue",
                Toast.LENGTH_SHORT
            ).show()
        }

        pendingAction = null
    }

    // Check device GPS before performing the requested action
    fun checkLocationSettings(action: LocationAction) {
        pendingAction = action

        checkDeviceLocationSettings(
            context = context,
            onLocationEnabled = {
                when (action) {
                    LocationAction.FETCH_LOCATION ->
                        viewModel.fetchCurrentLocation()

                    LocationAction.START_TRACKING ->
                        onStartTracking()
                }

                pendingAction = null
            },
            onResolutionRequired = { request ->
                locationSettingsLauncher.launch(request)
            },
            onError = {
                pendingAction = null

                Toast.makeText(
                    context,
                    "Unable to access device location settings",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    // Request permission first, then check device GPS
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->

        val granted = permissions.values.any { it }

        if (granted) {
            pendingAction?.let { action ->
                checkLocationSettings(action)
            }
        } else {
            pendingAction = null

            Toast.makeText(
                context,
                "Location permission is required",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Common entry point for both buttons
    fun handleLocationAction(action: LocationAction) {
        if (hasLocationPermission()) {
            checkLocationSettings(action)
        } else {
            pendingAction = action

            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val latitude = uiState.latitude
    val longitude = uiState.longitude
    val hasLocation = latitude != null && longitude != null

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .padding(top = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            // Header
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "LiveTrack",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )

                Text(
                    text = "Track your journeys in real time.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            CurrentLocationCard(
                uiState = uiState,
                onFetchLocation = {
                    handleLocationAction(LocationAction.FETCH_LOCATION)
                }
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {
                LiveMap(
                    modifier = Modifier.fillMaxSize(),
                    latitude = latitude,
                    longitude = longitude,
                    followLocation = hasLocation
                )
            }

            ExploreTrackSection(
                hasLocationPermission = hasLocationPermission(),
                onStartTracking = {
                    handleLocationAction(LocationAction.START_TRACKING)
                }
            )
        }
    }
}



@Composable
private fun ExploreTrackSection(
    hasLocationPermission: Boolean,
    onStartTracking: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Ready to explore?",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold
            )
        )

        Text(
            text = "Start tracking your journey and see your route live.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Button(
            onClick = onStartTracking,
            enabled = hasLocationPermission,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = CircleShape
        ) {
            Text("Track Journey")

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null
            )
        }

        if (!hasLocationPermission) {
            Text(
                text = "Allow location permission to start tracking.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

