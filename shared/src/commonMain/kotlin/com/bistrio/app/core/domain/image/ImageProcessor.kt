package com.bistrio.app.core.domain.image

const val MAX_IMAGE_SOURCE_BYTES = 15 * 1024 * 1024
const val THUMBNAIL_SIDE = 300
const val MEDIUM_SIDE = 1000
const val JPEG_QUALITY = 80

class PreparedImage(val thumbnail: ByteArray, val medium: ByteArray)

class InvalidImageException : Exception("The file is not a valid image")

class ImageTooLargeException : Exception("The image is larger than $MAX_IMAGE_SOURCE_BYTES bytes")

interface ImageProcessor {
    suspend fun prepare(source: ByteArray): Result<PreparedImage>
}
