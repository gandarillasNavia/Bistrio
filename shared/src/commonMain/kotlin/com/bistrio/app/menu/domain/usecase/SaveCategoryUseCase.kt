package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.menu.domain.model.Category
import com.bistrio.app.menu.domain.model.CategoryDraft
import com.bistrio.app.menu.domain.model.CategoryError
import com.bistrio.app.menu.domain.model.CategoryException
import com.bistrio.app.menu.domain.model.CategoryIconKey
import com.bistrio.app.menu.domain.repository.CategoryRepository

class SaveCategoryUseCase(
    private val repository: CategoryRepository,
    private val requireOnline: RequireOnlineUseCase
) {
    suspend operator fun invoke(
        id: String?,
        rawName: String,
        iconKey: String = CategoryIconKey.OTHER
    ): Result<Unit> = requireOnline().mapCatching {
        val name = rawName.trim()
        val existing = repository.getCategories().getOrThrow()
        validate(name, id, existing)?.let { throw CategoryException(it) }
        val sortOrder = existing.firstOrNull { it.id == id }?.sortOrder
            ?: ((existing.maxOfOrNull { it.sortOrder } ?: -1) + 1)
        repository.saveCategory(CategoryDraft(id, name, sortOrder, CategoryIconKey.normalize(iconKey))).getOrThrow()
    }

    private fun validate(name: String, id: String?, existing: List<Category>): CategoryError? = when {
        name.isEmpty() -> CategoryError.NAME_BLANK
        name.length > MAX_NAME -> CategoryError.NAME_TOO_LONG
        existing.any { it.id != id && it.name.equals(name, ignoreCase = true) } -> CategoryError.NAME_DUPLICATE
        else -> null
    }

    private companion object {
        const val MAX_NAME = 40
    }
}
