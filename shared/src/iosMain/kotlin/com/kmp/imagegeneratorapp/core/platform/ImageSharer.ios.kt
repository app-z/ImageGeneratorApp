package com.kmp.imagegeneratorapp.core.platform

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.create
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIImage

actual class ImageSharer {

    @OptIn(ExperimentalForeignApi::class)
    actual fun shareImage(bytes: ByteArray, fileName: String, mimeType: String) {
        if (bytes.isEmpty()) return
        val data: NSData = bytes.usePinned { pinned ->
            NSData.create(bytes = pinned.addressOf(0), length = bytes.size.convert())
        }
        val image = UIImage.imageWithData(data)
        val items = listOfNotNull(image)
        val controller = UIActivityViewController(activityItems = items, applicationActivities = null)
        val root = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return
        root.presentViewController(controller, animated = true, completion = null)
    }
}
