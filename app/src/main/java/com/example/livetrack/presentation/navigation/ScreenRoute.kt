package com.example.livetrack.presentation.navigation


sealed class ScreenRoute(val route: String) {
    data object Home : ScreenRoute("home")
    data object Tracking : ScreenRoute("tracking")
}