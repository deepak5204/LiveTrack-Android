package com.example.livetrack.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.livetrack.presentation.components.CurrentLocationCard
import com.example.livetrack.presentation.components.LiveMap
import com.example.livetrack.presentation.viewmodel.LocationViewModel

@Composable
fun HomeScreen(
    viewModel: LocationViewModel,
    onStartTracking: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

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

            // 1. Get Current Location section (Matched to design)
            CurrentLocationCard(
                uiState = uiState,
                onFetchLocation = {
                    viewModel.fetchCurrentLocation()
                }
            )

            // 2. Map preview (Matched to design elevation, shape, and fill)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f), // Map fills remaining vertical space cleanly
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                // MapLibre view inside Card fills it entirely
                LiveMap(
                    modifier = Modifier.fillMaxSize(),
                    latitude = latitude,
                    longitude = longitude,
                    followLocation = hasLocation
                )
            }

            // 3. Start tracking section (Matched to full-width pill button design)
            ExploreTrackSection(
                onStartTracking = {
                    onStartTracking()
                }
            )
        }
    }
}


@Composable
private fun ExploreTrackSection(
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

        // Full-width, rounded pill button with Navigation Arrow icon
        Button(
            onClick = onStartTracking,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF0A58CA),
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Track Journey",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

