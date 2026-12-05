package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.core.domain.connectivity.OfflineException
import com.bistrio.app.core.domain.image.PreparedImage
import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.menu.domain.repository.ProductImageRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UploadProductImageUseCaseTest {
    private class FakeRepository : ProductImageRepository {
        var uploadedFor: String? = null
        override suspend fun upload(productId: String, image: PreparedImage): Result<Unit> {
            uploadedFor = productId
            return Result.success(Unit)
        }
    }

    private val image = PreparedImage(byteArrayOf(1), byteArrayOf(2))

    @Test
    fun online_uploadsTheImageOfTheProduct() = runTest {
        val repository = FakeRepository()
        val result = UploadProductImageUseCase(repository, RequireOnlineUseCase(FakeConnectivity(true)))("p1", image)
        assertTrue(result.isSuccess)
        assertEquals("p1", repository.uploadedFor)
    }

    @Test
    fun offline_failsWithoutUploading() = runTest {
        val repository = FakeRepository()
        val result = UploadProductImageUseCase(repository, RequireOnlineUseCase(FakeConnectivity(false)))("p1", image)
        assertIs<OfflineException>(result.exceptionOrNull())
        assertNull(repository.uploadedFor)
    }
}
