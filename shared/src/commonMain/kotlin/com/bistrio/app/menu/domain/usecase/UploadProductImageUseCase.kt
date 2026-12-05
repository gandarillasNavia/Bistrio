package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.core.domain.image.PreparedImage
import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.menu.domain.repository.ProductImageRepository

class UploadProductImageUseCase(
    private val repository: ProductImageRepository,
    private val requireOnline: RequireOnlineUseCase
) {
    suspend operator fun invoke(productId: String, image: PreparedImage): Result<Unit> {
        requireOnline().onFailure { return Result.failure(it) }
        return repository.upload(productId, image)
    }
}
