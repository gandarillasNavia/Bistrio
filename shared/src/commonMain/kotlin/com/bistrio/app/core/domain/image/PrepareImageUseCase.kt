package com.bistrio.app.core.domain.image

class PrepareImageUseCase(private val processor: ImageProcessor) {
    suspend operator fun invoke(source: ByteArray): Result<PreparedImage> = when {
        source.isEmpty() -> Result.failure(InvalidImageException())
        source.size > MAX_IMAGE_SOURCE_BYTES -> Result.failure(ImageTooLargeException())
        else -> processor.prepare(source)
    }
}
