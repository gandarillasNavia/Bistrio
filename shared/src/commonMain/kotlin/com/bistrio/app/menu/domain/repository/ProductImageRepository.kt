package com.bistrio.app.menu.domain.repository

import com.bistrio.app.core.domain.image.PreparedImage

interface ProductImageRepository {
    suspend fun upload(productId: String, image: PreparedImage): Result<Unit>
}
