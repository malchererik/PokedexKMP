package com.example.pokedexkmp.hardware

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

actual class CameraManager {
    actual fun launchCamera() { }
}

@Composable
actual fun rememberCameraManager(onResult: (ByteArray?) -> Unit): CameraManager {
    return remember { CameraManager() }
}

actual class ImageStorageManager {
    actual fun saveImage(bytes: ByteArray, fileName: String): String { return "" }
}

@Composable
actual fun rememberImageStorageManager(): ImageStorageManager {
    return remember { ImageStorageManager() }
}