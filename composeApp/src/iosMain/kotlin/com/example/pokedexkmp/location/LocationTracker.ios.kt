package com.example.pokedexkmp.location

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.CoreLocation.CLLocationManager
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents

actual class LocationTracker {

    @OptIn(ExperimentalForeignApi::class)
    actual suspend fun getCurrentLocation(): Pair<Double, Double>? {
        // Usa o CLLocationManager nativo da Apple para pegar as coordenadas
        val locationManager = CLLocationManager()
        val location = locationManager.location

        return if (location != null) {
            val latitude = location.coordinate.useContents { latitude }
            val longitude = location.coordinate.useContents { longitude }
            Pair(latitude, longitude)
        } else {
            null
        }
    }
}

@Composable
actual fun rememberLocationTracker(): LocationTracker {
    return remember { LocationTracker() }
}
