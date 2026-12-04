package com.bistrio.app.payment.data.export

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSData
import platform.Foundation.create
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.popoverPresentationController
import platform.UIKit.UIImage
import platform.UIKit.UIImageWriteToSavedPhotosAlbum
import platform.UIKit.UIViewController

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private fun ByteArray.toUIImage(): UIImage {
    require(isNotEmpty()) { "The QR image is empty" }
    val data = usePinned { NSData.create(bytes = it.addressOf(0), length = size.toULong()) }
    return UIImage.imageWithData(data) ?: error("The QR image could not be decoded")
}

@OptIn(ExperimentalForeignApi::class)
actual fun saveImageToGallery(bytes: ByteArray, fileName: String) {
    UIImageWriteToSavedPhotosAlbum(bytes.toUIImage(), null, null, null)
}

@OptIn(ExperimentalForeignApi::class)
actual fun shareImage(bytes: ByteArray, fileName: String) {
    val top = topViewController() ?: error("There is no screen to show the share sheet")
    val controller = UIActivityViewController(activityItems = listOf(bytes.toUIImage()), applicationActivities = null)
    controller.popoverPresentationController?.let { popover ->
        popover.sourceView = top.view
        popover.sourceRect = top.view.bounds.useContents { CGRectMake(size.width / 2, size.height / 2, 0.0, 0.0) }
        popover.permittedArrowDirections = 0uL
    }
    top.presentViewController(controller, animated = true, completion = null)
}

@Suppress("DEPRECATION")
private fun topViewController(): UIViewController? {
    var top = UIApplication.sharedApplication.keyWindow?.rootViewController
    while (top?.presentedViewController != null) {
        top = top.presentedViewController
    }
    return top
}
