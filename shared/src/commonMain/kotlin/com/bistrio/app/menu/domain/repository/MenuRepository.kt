package com.bistrio.app.menu.domain.repository

import com.bistrio.app.menu.domain.model.InsufficientStockException
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.domain.model.ProductDraft
import com.bistrio.app.menu.domain.model.Promotion
import kotlinx.coroutines.flow.Flow

interface MenuRepository {
    fun observeAllProducts(): Flow<List<Product>>
    suspend fun getProduct(id: String): Result<Product>
    suspend fun saveProduct(draft: ProductDraft): Result<String>
    suspend fun setProductActive(id: String, active: Boolean): Result<Unit>
    suspend fun setProductAvailable(id: String, available: Boolean): Result<Unit>
    suspend fun setProductPromotion(id: String, promotion: Promotion?): Result<Unit>
    suspend fun setProductStock(id: String, trackStock: Boolean, stock: Int): Result<Unit>
    suspend fun decrementStock(quantities: Map<String, Int>): Result<Unit>
}
