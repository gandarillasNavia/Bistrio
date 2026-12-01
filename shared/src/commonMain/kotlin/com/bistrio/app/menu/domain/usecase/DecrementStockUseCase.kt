package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.menu.domain.repository.MenuRepository

class DecrementStockUseCase(
    private val repository: MenuRepository,
    private val requireOnline: RequireOnlineUseCase
) {
    suspend operator fun invoke(quantities: Map<String, Int>): Result<Unit> {
        if (quantities.values.any { it <= 0 }) {
            return Result.failure(IllegalArgumentException("Quantities must be greater than zero"))
        }
        requireOnline().onFailure { return Result.failure(it) }
        return if (quantities.isEmpty()) Result.success(Unit) else repository.decrementStock(quantities)
    }
}
