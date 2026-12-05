
package com.example.livetrack.presentation.components

import android.content.Context
import androidx.activity.result.IntentSenderRequest
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.Priority

fun checkDeviceLocationSettings(
    context: Context,
    onLocationEnabled: () -> Unit,
    onResolutionRequired: (IntentSenderRequest) -> Unit,
    onError: () -> Unit
) {
    val locationRequest = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY,
        10_000L
    ).build()

    val settingsRequest = LocationSettingsRequest.Builder()
        .addLocationRequest(locationRequest)
        .setAlwaysShow(true)
        .build()

    LocationServices.getSettingsClient(context)
        .checkLocationSettings(settingsRequest)
        .addOnSuccessListener {
            onLocationEnabled()
        }
        .addOnFailureListener { exception ->
            if (exception is ResolvableApiException) {
                val request = IntentSenderRequest.Builder(
                    exception.resolution
                ).build()

                onResolutionRequired(request)
            } else {
                onError()
            }
        }
}
