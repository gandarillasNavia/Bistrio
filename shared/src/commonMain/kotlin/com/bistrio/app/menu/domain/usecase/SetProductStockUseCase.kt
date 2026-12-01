package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.menu.domain.model.InvalidStockException
import com.bistrio.app.menu.domain.model.MAX_STOCK
import com.bistrio.app.menu.domain.repository.MenuRepository

class SetProductStockUseCase(
    private val repository: MenuRepository,
    private val requireOnline: RequireOnlineUseCase
) {
    suspend operator fun invoke(id: String, trackStock: Boolean, quantityText: String): Result<Unit> {
        val quantity = quantityText.trim().toIntOrNull()?.takeIf { it in 0..MAX_STOCK }
            ?: return Result.failure(InvalidStockException())
        requireOnline().onFailure { return Result.failure(it) }
        return repository.setProductStock(id, trackStock, quantity)
    }
}
