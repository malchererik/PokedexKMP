package com.example.pokedexkmp.hardware

import androidx.compose.runtime.Composable

//  Ponte para abrir a Câmera nativa
expect class CameraManager {
    fun launchCamera()
}

@Composable
expect fun rememberCameraManager(onResult: (ByteArray?) -> Unit): CameraManager

//  Ponte para salvar o arquivo de imagem no armazenamento do dispositivo
expect class ImageStorageManager {
    fun saveImage(bytes: ByteArray, fileName: String): String
}

@Composable
expect fun rememberImageStorageManager(): ImageStorageManager