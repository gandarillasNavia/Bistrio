package com.bistrio.app.menu.data.repository

import com.bistrio.app.core.data.audit.AuditStamper
import com.bistrio.app.core.data.suspendResult
import com.bistrio.app.menu.data.datasource.remote.CategoryRemoteDataSource
import com.bistrio.app.menu.data.dto.CategoryDto
import com.bistrio.app.menu.data.mapper.toDomain
import com.bistrio.app.menu.domain.model.Category
import com.bistrio.app.menu.domain.model.CategoryDraft
import com.bistrio.app.menu.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class CategoryRepositoryImpl(
    private val remote: CategoryRemoteDataSource,
    private val auditStamper: AuditStamper
) : CategoryRepository {

    override fun observeCategories(): Flow<List<Category>> = remote.observeAll().map { list ->
        list.map { (id, dto) -> dto.toDomain(id) }
            .sortedWith(compareBy({ it.sortOrder }, { it.name.lowercase() }))
    }

    override suspend fun getCategories(): Result<List<Category>> = suspendResult { observeCategories().first() }

    override suspend fun saveCategory(draft: CategoryDraft): Result<Unit> = suspendResult {
        if (draft.id == null) create(draft) else rename(draft.id, draft)
    }

    override suspend fun deleteCategory(id: String): Result<Unit> = suspendResult { remote.delete(id) }

    override suspend fun reorder(ordered: List<Category>): Result<Unit> = suspendResult {
        ordered.forEachIndexed { index, category ->
            if (category.sortOrder != index) updateOrder(category.id, index)
        }
    }

    private suspend fun create(draft: CategoryDraft) {
        val audit = auditStamper.forCreate()
        remote.create(
            CategoryDto(
                name = draft.name,
                sortOrder = draft.sortOrder,
                iconKey = draft.iconKey,
                createdAt = audit.createdAt,
                createdBy = audit.createdBy,
                lastModifiedAt = audit.lastModifiedAt,
                lastModifiedBy = audit.lastModifiedBy
            )
        )
    }

    private suspend fun rename(id: String, draft: CategoryDraft) {
        val current = fetch(id)
        val audit = auditStamper.forUpdate(current)
        remote.save(
            id,
            current.copy(
                name = draft.name,
                iconKey = draft.iconKey,
                lastModifiedAt = audit.lastModifiedAt,
                lastModifiedBy = audit.lastModifiedBy
            )
        )
    }

    private suspend fun updateOrder(id: String, sortOrder: Int) {
        val current = fetch(id)
        val audit = auditStamper.forUpdate(current)
        remote.save(
            id,
            current.copy(
                sortOrder = sortOrder,
                lastModifiedAt = audit.lastModifiedAt,
                lastModifiedBy = audit.lastModifiedBy
            )
        )
    }

    private suspend fun fetch(id: String): CategoryDto =
        remote.fetch(id) ?: throw NoSuchElementException("Category $id not found")
}
