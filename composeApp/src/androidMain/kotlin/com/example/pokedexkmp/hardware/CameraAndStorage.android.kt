package com.example.pokedexkmp.hardware

import android.content.Context
import android.graphics.Bitmap
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.io.ByteArrayOutputStream
import java.io.File

// câmera nativa do android
actual class CameraManager(
    private val launcher: ManagedActivityResultLauncher<Void?, Bitmap?>
) {
    actual fun launchCamera() {
        launcher.launch(null)
    }
}

@Composable
actual fun rememberCameraManager(onResult: (ByteArray?) -> Unit): CameraManager {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream)
            onResult(stream.toByteArray())
        } else {
            onResult(null)
        }
    }
    return remember { CameraManager(launcher) }
}

// armazenamento local do android
actual class ImageStorageManager(private val context: Context) {
    actual fun saveImage(bytes: ByteArray, fileName: String): String {
        // Salva a imagem na pasta interna do app e retorna o caminho absoluto!
        val file = File(context.filesDir, fileName)
        file.writeBytes(bytes)
        return file.absolutePath
    }
}

@Composable
actual fun rememberImageStorageManager(): ImageStorageManager {
    val context = LocalContext.current
    return remember { ImageStorageManager(context) }
}
