package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.menu.domain.model.Category
import com.bistrio.app.menu.domain.repository.CategoryRepository

class ReorderCategoriesUseCase(
    private val repository: CategoryRepository,
    private val requireOnline: RequireOnlineUseCase
) {
    suspend operator fun invoke(ordered: List<Category>): Result<Unit> {
        requireOnline().onFailure { return Result.failure(it) }
        return repository.reorder(ordered)
    }
}
