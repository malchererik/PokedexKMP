package com.example.pokedexkmp.hardware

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
    return remember {
        // No iOS, as permissões são pedidas nativamente quando o hardware é instanciado.
        PermissionManager { onPermissionGranted() }
    }
}