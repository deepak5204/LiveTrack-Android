
package com.example.livetrack.presentation.screen

import android.Manifest
import android.content.Context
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import android.location.Location
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.livetrack.presentation.components.LiveMap
import com.example.livetrack.presentation.viewmodel.LocationUiState
import com.example.livetrack.presentation.viewmodel.LocationViewModel
import kotlin.math.roundToInt

private enum class LocationAction {
    FETCH_LOCATION,
    START_TRACKING
}

@Composable
fun LocationScreen(
    viewModel: LocationViewModel
) {
    val context = LocalContext.current

    val uiState by viewModel.uiState.collectAsState()
    val isTracking by viewModel.isTracking.collectAsState()
    val locations by viewModel.locations.collectAsState()
    val totalDistance by viewModel.totalDistanceMeters.collectAsState()

    var pendingAction by remember {
        mutableStateOf<LocationAction?>(null)
    }

    val locationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val hasPermission =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (hasPermission) {
                when (pendingAction) {
                    LocationAction.FETCH_LOCATION ->
                        viewModel.fetchCurrentLocation()

                    LocationAction.START_TRACKING ->
                        viewModel.startTracking()

                    null -> Unit
                }
            }

            pendingAction = null
        }

    fun performLocationAction(action: LocationAction) {
        if (context.hasLocationPermission()) {
            when (action) {
                LocationAction.FETCH_LOCATION ->
                    viewModel.fetchCurrentLocation()

                LocationAction.START_TRACKING ->
                    viewModel.startTracking()
            }
        } else {
            pendingAction = action

            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val latestLocation = locations.lastOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            modifier = Modifier
                .padding(horizontal = 8.dp),
            text = "LiveTrack",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onBackground
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(8.dp),
            shadowElevation = 2.dp
        ) {
            LiveMap(
                modifier = Modifier.fillMaxSize(),
                latitude = latestLocation?.latitude ?: uiState.latitude,
                longitude = latestLocation?.longitude ?: uiState.longitude,
                locations = locations
            )
        }



        TrackingCard(
            isTracking = isTracking,
            totalDistance = totalDistance,
            locations = locations,
            onStartTracking = {
                performLocationAction(LocationAction.START_TRACKING)
            },
            onStopTracking = viewModel::stopTracking
        )
    }
}


@Composable
private fun TrackingCard(
    isTracking: Boolean,
    totalDistance: Float,
    locations: List<Location>,
    onStartTracking: () -> Unit,
    onStopTracking: () -> Unit
) {
    // Dynamic status colors
    val statusDotColor = if (isTracking) Color(0xFF16A34A) else Color(0xFFE53935)
    val statusBadgeBg = if (isTracking) Color(0xFFDCFCE7) else Color(0xFFEEF1F8)
    val statusText = if (isTracking) "Active" else "Stopped"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Live Tracking",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = CircleShape,
                    color = statusBadgeBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(statusDotColor)
                        )
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1E293B)
                        )
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = formatDistance(totalDistance), // Make sure formatDistance returns e.g. "0 m" without "Distance:" prefix
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Button(
                onClick = if (isTracking) onStopTracking else onStartTracking,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isTracking) {
                        MaterialTheme.colorScheme.error
                    } else {
                        Color(0xFF0A58CA)
                    },
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = if (isTracking) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isTracking) "Stop Tracking" else "Start Tracking",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private fun formatDistance(distanceMeters: Float): String {
    return if (distanceMeters < 1000f) {
        "Distance: ${distanceMeters.roundToInt()} m"
    } else {
        "Distance: %.2f km".format(distanceMeters / 1000f)
    }
}

private fun Context.hasLocationPermission(): Boolean {
    val fineLocationGranted =
        ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    val coarseLocationGranted =
        ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    return fineLocationGranted || coarseLocationGranted
}
