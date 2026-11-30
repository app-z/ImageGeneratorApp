package com.kmp.imagegeneratorapp.core.platform

/** Системный шеринг изображения. */
expect class ImageSharer {
    fun shareImage(bytes: ByteArray, fileName: String, mimeType: String)
}
