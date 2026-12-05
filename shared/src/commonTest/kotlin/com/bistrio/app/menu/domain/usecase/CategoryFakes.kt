package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.core.domain.connectivity.ConnectivityObserver
import com.bistrio.app.core.domain.valueobject.Money
import com.bistrio.app.menu.domain.model.Category
import com.bistrio.app.menu.domain.model.CategoryDraft
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.domain.model.ProductDraft
import com.bistrio.app.menu.domain.model.Promotion
import com.bistrio.app.menu.domain.repository.CategoryRepository
import com.bistrio.app.menu.domain.repository.MenuRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf

class FakeConnectivity(online: Boolean = true) : ConnectivityObserver {
    override val isOnline: StateFlow<Boolean> = MutableStateFlow(online)
}

class FakeCategoryRepository(initial: List<Category> = emptyList()) : CategoryRepository {
    var categories = initial
    var saved: CategoryDraft? = null
    var deleted: String? = null
    var reordered: List<Category>? = null

    override fun observeCategories(): Flow<List<Category>> = flowOf(categories)
    override suspend fun getCategories(): Result<List<Category>> = Result.success(categories)
    override suspend fun saveCategory(draft: CategoryDraft): Result<Unit> {
        saved = draft
        return Result.success(Unit)
    }
    override suspend fun deleteCategory(id: String): Result<Unit> {
        deleted = id
        return Result.success(Unit)
    }
    override suspend fun reorder(ordered: List<Category>): Result<Unit> {
        reordered = ordered
        return Result.success(Unit)
    }
}

class FakeMenuRepository(private val products: List<Product> = emptyList()) : MenuRepository {
    var availability: Pair<String, Boolean>? = null
    var promotion: Pair<String, Promotion?>? = null
    var stock: Triple<String, Boolean, Int>? = null
    var decremented: Map<String, Int>? = null
    var decrementResult: Result<Unit> = Result.success(Unit)
    override fun observeAllProducts(): Flow<List<Product>> = flowOf(products)
    override suspend fun getProduct(id: String): Result<Product> = Result.failure(NoSuchElementException())
    override suspend fun saveProduct(draft: ProductDraft): Result<String> = Result.success(draft.id ?: "new-id")
    override suspend fun setProductActive(id: String, active: Boolean): Result<Unit> = Result.success(Unit)
    override suspend fun setProductPromotion(id: String, promotion: Promotion?): Result<Unit> {
        this.promotion = id to promotion
        return Result.success(Unit)
    }
    override suspend fun setProductAvailable(id: String, available: Boolean): Result<Unit> {
        availability = id to available
        return Result.success(Unit)
    }
    override suspend fun setProductStock(id: String, trackStock: Boolean, stock: Int): Result<Unit> {
        this.stock = Triple(id, trackStock, stock)
        return Result.success(Unit)
    }
    override suspend fun decrementStock(quantities: Map<String, Int>): Result<Unit> {
        decremented = quantities
        return decrementResult
    }
}

fun product(id: String, categoryId: String) = Product(
    id = id, name = id, description = "", categoryId = categoryId, price = Money(100),
    available = true, stock = 0, thumbnailUrl = "", imageUrl = "", active = true
)
