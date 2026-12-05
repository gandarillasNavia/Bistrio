package com.bistrio.app.core.data.image

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.media.ExifInterface
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.min

private const val ROTATE_90 = 90f
private const val ROTATE_180 = 180f
private const val ROTATE_270 = 270f

actual fun resizeToJpeg(source: ByteArray, maxSide: Int, quality: Int): ByteArray {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(source, 0, source.size, bounds)
    require(bounds.outWidth > 0 && bounds.outHeight > 0) { "The bytes are not an image" }
    val options = BitmapFactory.Options().apply {
        inSampleSize = sampleSizeFor(max(bounds.outWidth, bounds.outHeight), maxSide)
    }
    val decoded = BitmapFactory.decodeByteArray(source, 0, source.size, options)
        ?: error("The image could not be decoded")
    val scale = min(1f, maxSide.toFloat() / max(decoded.width, decoded.height))
    val matrix = Matrix().apply {
        postRotate(exifRotation(source))
        postScale(scale, scale)
    }
    val transformed = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
    val opaque = onWhite(transformed)
    return ByteArrayOutputStream().also { opaque.compress(Bitmap.CompressFormat.JPEG, quality, it) }.toByteArray()
}

private fun sampleSizeFor(longest: Int, maxSide: Int): Int {
    var sample = 1
    while (longest / (sample * 2) >= maxSide) sample *= 2
    return sample
}

private fun exifRotation(source: ByteArray): Float = runCatching {
    when (ExifInterface(ByteArrayInputStream(source)).getAttributeInt(ExifInterface.TAG_ORIENTATION, 0)) {
        ExifInterface.ORIENTATION_ROTATE_90 -> ROTATE_90
        ExifInterface.ORIENTATION_ROTATE_180 -> ROTATE_180
        ExifInterface.ORIENTATION_ROTATE_270 -> ROTATE_270
        else -> 0f
    }
}.getOrDefault(0f)

private fun onWhite(bitmap: Bitmap): Bitmap {
    if (!bitmap.hasAlpha()) return bitmap
    val result = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
    Canvas(result).apply {
        drawColor(Color.WHITE)
        drawBitmap(bitmap, 0f, 0f, null)
    }
    return result
}
