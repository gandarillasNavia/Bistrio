package com.bistrio.app.menu.data.repository

import com.bistrio.app.core.data.suspendResult
import com.bistrio.app.core.domain.image.PreparedImage
import com.bistrio.app.menu.data.dto.UploadProductImageDto
import com.bistrio.app.menu.domain.repository.ProductImageRepository
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.functions.functions
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

@OptIn(ExperimentalEncodingApi::class)
class ProductImageRepositoryImpl : ProductImageRepository {
    override suspend fun upload(productId: String, image: PreparedImage): Result<Unit> = suspendResult {
        Firebase.functions.httpsCallable(UPLOAD_FUNCTION).invoke(
            UploadProductImageDto(
                productId = productId,
                thumbnail = Base64.encode(image.thumbnail),
                medium = Base64.encode(image.medium)
            )
        )
    }.map { }

    private companion object {
        const val UPLOAD_FUNCTION = "uploadProductImage"
    }
}
