package com.bistrio.app.core.domain.image

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class PrepareImageUseCaseTest {
    private class FakeProcessor(private val result: Result<PreparedImage>) : ImageProcessor {
        var received: ByteArray? = null
        override suspend fun prepare(source: ByteArray): Result<PreparedImage> {
            received = source
            return result
        }
    }

    private val prepared = PreparedImage(byteArrayOf(1), byteArrayOf(2))

    @Test
    fun validImage_isSentToTheProcessor() = runTest {
        val processor = FakeProcessor(Result.success(prepared))
        val result = PrepareImageUseCase(processor)(byteArrayOf(9, 9))
        assertEquals(prepared, result.getOrNull())
        assertEquals(2, processor.received?.size)
    }

    @Test
    fun emptyFile_isInvalid_andNotProcessed() = runTest {
        val processor = FakeProcessor(Result.success(prepared))
        assertIs<InvalidImageException>(PrepareImageUseCase(processor)(ByteArray(0)).exceptionOrNull())
        assertNull(processor.received)
    }

    @Test
    fun hugeFile_isRejected_andNotProcessed() = runTest {
        val processor = FakeProcessor(Result.success(prepared))
        val result = PrepareImageUseCase(processor)(ByteArray(MAX_IMAGE_SOURCE_BYTES + 1))
        assertIs<ImageTooLargeException>(result.exceptionOrNull())
        assertNull(processor.received)
    }

    @Test
    fun fileOfExactlyTheLimit_isAccepted() = runTest {
        val processor = FakeProcessor(Result.success(prepared))
        assertEquals(prepared, PrepareImageUseCase(processor)(ByteArray(MAX_IMAGE_SOURCE_BYTES)).getOrNull())
    }

    @Test
    fun notAnImage_failsWithTheProcessorsError() = runTest {
        val processor = FakeProcessor(Result.failure(InvalidImageException()))
        assertIs<InvalidImageException>(PrepareImageUseCase(processor)(byteArrayOf(1)).exceptionOrNull())
    }
}
