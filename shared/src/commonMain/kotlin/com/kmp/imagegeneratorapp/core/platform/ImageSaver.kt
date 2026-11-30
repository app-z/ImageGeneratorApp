package com.kmp.imagegeneratorapp.core.platform

/**
 * Сохранение сгенерированного изображения в галерею устройства.
 * Реализации: androidMain (MediaStore), iosMain (Photos).
 */
expect class ImageSaver {
    suspend fun saveToGallery(bytes: ByteArray, fileName: String, mimeType: String): Result<Unit>
}
