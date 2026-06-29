package com.example.pokedexkmp.hardware

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

actual class PermissionManager(private val onAsk: () -> Unit) {
    actual fun askPermissions() {
        onAsk()
    }
}

@Composable
actual fun rememberPermissionManager(
    onPermissionGranted: () -> Unit,
    onPermissionDenied: () -> Unit
): PermissionManager {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Verifica se todas as permissões pedidas foram concedidas
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            onPermissionGranted()
        } else {
            onPermissionDenied()
        }
    }

    // API: ActivityResultContracts.RequestMultiplePermissions()
    return remember {
        PermissionManager {
            launcher.launch(
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }
}