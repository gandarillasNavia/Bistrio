package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.menu.domain.repository.MenuRepository

class RemoveProductPromotionUseCase(
    private val repository: MenuRepository,
    private val requireOnline: RequireOnlineUseCase
) {
    suspend operator fun invoke(productId: String): Result<Unit> {
        requireOnline().onFailure { return Result.failure(it) }
        return repository.setProductPromotion(productId, null)
    }
}
