package com.bistrio.app.core.data.image

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.NSData
import platform.Foundation.create
import platform.UIKit.UIGraphicsImageRenderer
import platform.UIKit.UIGraphicsImageRendererFormat
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.posix.memcpy
import kotlin.math.max

private const val PERCENT = 100.0

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
actual fun resizeToJpeg(source: ByteArray, maxSide: Int, quality: Int): ByteArray {
    require(source.isNotEmpty()) { "The bytes are not an image" }
    val data = source.usePinned { NSData.create(bytes = it.addressOf(0), length = source.size.toULong()) }
    val image = UIImage.imageWithData(data) ?: error("The bytes are not an image")
    val (width, height) = image.size.useContents { width to height }
    val ratio = if (max(width, height) > maxSide) maxSide / max(width, height) else 1.0
    val target = CGSizeMake(width * ratio, height * ratio)
    val format = UIGraphicsImageRendererFormat.defaultFormat().apply {
        scale = 1.0
        opaque = true
    }
    val resized = UIGraphicsImageRenderer(size = target, format = format).imageWithActions {
        image.drawInRect(CGRectMake(0.0, 0.0, width * ratio, height * ratio))
    }
    val jpeg = UIImageJPEGRepresentation(resized, quality / PERCENT) ?: error("The image could not be encoded")
    return jpeg.toByteArray()
}

@OptIn(ExperimentalForeignApi::class)
internal fun NSData.toByteArray(): ByteArray {
    val result = ByteArray(length.toInt())
    if (result.isNotEmpty()) result.usePinned { memcpy(it.addressOf(0), bytes, length) }
    return result
}
