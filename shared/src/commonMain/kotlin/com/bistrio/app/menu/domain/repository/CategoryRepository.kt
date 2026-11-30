package com.bistrio.app.menu.domain.repository

import com.bistrio.app.menu.domain.model.Category
import com.bistrio.app.menu.domain.model.CategoryDraft
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeCategories(): Flow<List<Category>>
    suspend fun getCategories(): Result<List<Category>>
    suspend fun saveCategory(draft: CategoryDraft): Result<Unit>
    suspend fun deleteCategory(id: String): Result<Unit>
    suspend fun reorder(ordered: List<Category>): Result<Unit>
}
