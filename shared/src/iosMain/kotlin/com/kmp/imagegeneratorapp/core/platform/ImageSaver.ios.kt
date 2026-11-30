package com.kmp.imagegeneratorapp.core.platform

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSData
import platform.Foundation.NSError
import platform.Foundation.create
import platform.Photos.PHAssetChangeRequest
import platform.Photos.PHAuthorizationStatus
import platform.Photos.PHAuthorizationStatusAuthorized
import platform.Photos.PHAuthorizationStatusLimited
import platform.Photos.PHPhotoLibrary
import platform.UIKit.UIImage
import kotlin.coroutines.resume

/** iOS-реализация: сохранение в библиотеку фото через Photos framework. */
actual class ImageSaver {

    @OptIn(ExperimentalForeignApi::class)
    actual suspend fun saveToGallery(bytes: ByteArray, fileName: String, mimeType: String): Result<Unit> =
        suspendCancellableCoroutine { cont ->
            if (bytes.isEmpty()) {
                cont.resume(Result.failure(IllegalArgumentException("Empty image data")))
                return@suspendCancellableCoroutine
            }

            val data: NSData = bytes.usePinned { pinned ->
                NSData.create(bytes = pinned.addressOf(0), length = bytes.size.convert())
            }

            val image = UIImage.imageWithData(data)
            if (image == null) {
                cont.resume(Result.failure(IllegalStateException("Cannot decode image")))
                return@suspendCancellableCoroutine
            }

            PHPhotoLibrary.requestAuthorization { status: PHAuthorizationStatus ->
                if (status != PHAuthorizationStatusAuthorized && status != PHAuthorizationStatusLimited) {
                    cont.resume(Result.failure(IllegalStateException("Photo library access denied")))
                    return@requestAuthorization
                }
                PHPhotoLibrary.sharedPhotoLibrary().performChanges(
                    changeBlock = {
                        PHAssetChangeRequest.creationRequestForAssetFromImage(image)
                    },
                    completionHandler = { success: Boolean, error: NSError? ->
                        if (success) {
                            cont.resume(Result.success(Unit))
                        } else {
                            cont.resume(
                                Result.failure(
                                    IllegalStateException(error?.localizedDescription ?: "Photos save failed")
                                )
                            )
                        }
                    },
                )
            }
        }
}
