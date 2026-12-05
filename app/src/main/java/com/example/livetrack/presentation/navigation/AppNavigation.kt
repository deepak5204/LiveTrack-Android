package com.example.livetrack.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.livetrack.presentation.screen.HomeScreen
import com.example.livetrack.presentation.screen.LiveTrackScreen
import com.example.livetrack.presentation.viewmodel.LocationViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: LocationViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = ScreenRoute.Home.route
    ) {
        composable(ScreenRoute.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onStartTracking = {
                    navController.navigate(ScreenRoute.Tracking.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(ScreenRoute.Tracking.route) {
            LiveTrackScreen(
                viewModel = viewModel
            )
        }
    }
}