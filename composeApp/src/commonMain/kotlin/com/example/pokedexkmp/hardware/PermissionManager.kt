package com.example.pokedexkmp.hardware

import androidx.compose.runtime.Composable

//  Ponte para solicitar permissões em tempo de execução
expect class PermissionManager {
    fun askPermissions()
}

@Composable
expect fun rememberPermissionManager(
    onPermissionGranted: () -> Unit,
    onPermissionDenied: () -> Unit
): PermissionManager