package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.menu.domain.model.CategoryInUseException
import com.bistrio.app.menu.domain.repository.CategoryRepository
import com.bistrio.app.menu.domain.repository.MenuRepository
import kotlinx.coroutines.flow.first

class DeleteCategoryUseCase(
    private val categories: CategoryRepository,
    private val menu: MenuRepository,
    private val requireOnline: RequireOnlineUseCase
) {
    suspend operator fun invoke(id: String): Result<Unit> = requireOnline().mapCatching {
        val inUse = menu.observeAllProducts().first().count { it.categoryId == id }
        if (inUse > 0) throw CategoryInUseException(inUse)
        categories.deleteCategory(id).getOrThrow()
    }
}
