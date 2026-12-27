package com.example.util

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

object ImageStorageHelper {
    suspend fun copyPickedImageToInternalStorage(context: Context, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.filesDir, "custom_images").apply { mkdirs() }
                val dest = File(dir, "prod_${UUID.randomUUID()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                } ?: return@runCatching null
                "file:${dest.absolutePath}"
            }.getOrNull()
        }

    fun toCoilModel(imagePath: String): Any? = when {
        imagePath.startsWith("asset:") -> "file:///android_asset/${imagePath.removePrefix("asset:")}"
        imagePath.startsWith("file:") -> File(imagePath.removePrefix("file:"))
        imagePath.startsWith("content://") -> Uri.parse(imagePath)
        imagePath.isNotBlank() -> File(imagePath)
        else -> null
    }
}
