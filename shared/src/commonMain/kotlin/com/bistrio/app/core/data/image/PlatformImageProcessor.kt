package com.bistrio.app.core.data.image

import com.bistrio.app.core.domain.image.ImageProcessor
import com.bistrio.app.core.domain.image.InvalidImageException
import com.bistrio.app.core.domain.image.JPEG_QUALITY
import com.bistrio.app.core.domain.image.MEDIUM_SIDE
import com.bistrio.app.core.domain.image.PreparedImage
import com.bistrio.app.core.domain.image.THUMBNAIL_SIDE
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

expect fun resizeToJpeg(source: ByteArray, maxSide: Int, quality: Int): ByteArray

class PlatformImageProcessor : ImageProcessor {
    override suspend fun prepare(source: ByteArray): Result<PreparedImage> = withContext(Dispatchers.Default) {
        runCatching {
            PreparedImage(
                thumbnail = resizeToJpeg(source, THUMBNAIL_SIDE, JPEG_QUALITY),
                medium = resizeToJpeg(source, MEDIUM_SIDE, JPEG_QUALITY)
            )
        }.fold(
            onSuccess = { Result.success(it) },
            onFailure = { Result.failure(InvalidImageException()) }
        )
    }
}
