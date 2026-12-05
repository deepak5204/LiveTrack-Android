package com.example.livetrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.livetrack.presentation.navigation.AppNavigation
import com.example.livetrack.ui.theme.LiveTrackTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LiveTrackTheme {
                AppNavigation()
            }
        }
    }
}
