package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.menu.domain.repository.MenuRepository

class SetProductActiveUseCase(
    private val repository: MenuRepository,
    private val requireOnline: RequireOnlineUseCase
) {
    suspend operator fun invoke(id: String, active: Boolean): Result<Unit> {
        requireOnline().onFailure { return Result.failure(it) }
        return repository.setProductActive(id, active)
    }
}
