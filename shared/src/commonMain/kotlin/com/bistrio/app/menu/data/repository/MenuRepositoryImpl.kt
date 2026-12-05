package com.bistrio.app.menu.data.repository

import com.bistrio.app.core.data.audit.AuditStamper
import com.bistrio.app.core.data.suspendResult
import com.bistrio.app.menu.data.datasource.remote.MenuRemoteDataSource
import com.bistrio.app.menu.data.dto.ProductDto
import com.bistrio.app.menu.data.mapper.toDomain
import com.bistrio.app.menu.data.mapper.toDto
import com.bistrio.app.menu.domain.model.InsufficientStockException
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.domain.model.ProductDraft
import com.bistrio.app.menu.domain.model.Promotion
import com.bistrio.app.menu.domain.repository.MenuRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MenuRepositoryImpl(
    private val remote: MenuRemoteDataSource,
    private val auditStamper: AuditStamper
) : MenuRepository {

    override fun observeAllProducts(): Flow<List<Product>> = remote.observeAll().map { list ->
        list.map { (id, dto) -> dto.toDomain(id) }.sortedBy { it.name.lowercase() }
    }

    override suspend fun getProduct(id: String): Result<Product> = suspendResult {
        val dto = remote.fetch(id) ?: throw NoSuchElementException("Product $id not found")
        dto.toDomain(id)
    }

    override suspend fun saveProduct(draft: ProductDraft): Result<String> = suspendResult {
        if (draft.id == null) create(draft) else update(draft.id, draft)
    }

    override suspend fun setProductActive(id: String, active: Boolean): Result<Unit> = suspendResult {
        val current = remote.fetch(id) ?: throw NoSuchElementException("Product $id not found")
        val audit = auditStamper.forUpdate(current)
        remote.save(
            id,
            current.copy(
                active = active,
                lastModifiedAt = audit.lastModifiedAt,
                lastModifiedBy = audit.lastModifiedBy
            )
        )
    }

    override suspend fun setProductAvailable(id: String, available: Boolean): Result<Unit> = suspendResult {
        val current = remote.fetch(id) ?: throw NoSuchElementException("Product $id not found")
        val audit = auditStamper.forUpdate(current)
        remote.updateAvailability(id, available, audit.lastModifiedAt, audit.lastModifiedBy)
    }

    override suspend fun setProductPromotion(id: String, promotion: Promotion?): Result<Unit> = suspendResult {
        val current = remote.fetch(id) ?: throw NoSuchElementException("Product $id not found")
        val audit = auditStamper.forUpdate(current)
        remote.save(
            id,
            current.copy(
                promotion = promotion?.toDto(),
                lastModifiedAt = audit.lastModifiedAt,
                lastModifiedBy = audit.lastModifiedBy
            )
        )
    }

    override suspend fun setProductStock(id: String, trackStock: Boolean, stock: Int): Result<Unit> = suspendResult {
        val current = remote.fetch(id) ?: throw NoSuchElementException("Product $id not found")
        val audit = auditStamper.forUpdate(current)
        remote.updateStock(id, trackStock, stock, audit.lastModifiedAt, audit.lastModifiedBy)
    }

    override suspend fun decrementStock(quantities: Map<String, Int>): Result<Unit> =
        suspendResult {
            try {
                remote.decrementStock(quantities, auditStamper::forUpdate)
            } catch (e: Exception) {
                // Some platforms wrap what a transaction throws; hand back the original cause.
                throw generateSequence<Throwable>(e) { it.cause }.filterIsInstance<InsufficientStockException>()
                    .firstOrNull() ?: e
            }
        }

    private suspend fun create(draft: ProductDraft): String {
        val audit = auditStamper.forCreate()
        return remote.create(
            ProductDto(
                name = draft.name,
                priceCents = draft.price.cents,
                description = draft.description,
                categoryId = draft.categoryId,
                createdAt = audit.createdAt,
                createdBy = audit.createdBy,
                lastModifiedAt = audit.lastModifiedAt,
                lastModifiedBy = audit.lastModifiedBy
            )
        )
    }

    private suspend fun update(id: String, draft: ProductDraft): String {
        val current = remote.fetch(id) ?: throw NoSuchElementException("Product $id not found")
        val audit = auditStamper.forUpdate(current)
        remote.save(
            id,
            current.copy(
                name = draft.name,
                priceCents = draft.price.cents,
                description = draft.description,
                categoryId = draft.categoryId,
                lastModifiedAt = audit.lastModifiedAt,
                lastModifiedBy = audit.lastModifiedBy
            )
        )
        return id
    }
}
