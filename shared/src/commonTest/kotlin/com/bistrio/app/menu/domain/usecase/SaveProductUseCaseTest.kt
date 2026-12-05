package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.core.domain.connectivity.ConnectivityObserver
import com.bistrio.app.core.domain.connectivity.OfflineException
import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.domain.model.ProductDraft
import com.bistrio.app.menu.domain.model.ProductError
import com.bistrio.app.menu.domain.model.ProductException
import com.bistrio.app.menu.domain.model.Promotion
import com.bistrio.app.menu.domain.repository.MenuRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SaveProductUseCaseTest {
    private class FakeConnectivity(online: Boolean) : ConnectivityObserver {
        override val isOnline: StateFlow<Boolean> = MutableStateFlow(online)
    }

    private class FakeRepository : MenuRepository {
        var saved: ProductDraft? = null
        override fun observeAllProducts(): Flow<List<Product>> = emptyFlow()
        override suspend fun getProduct(id: String): Result<Product> = Result.failure(NoSuchElementException())
        override suspend fun saveProduct(draft: ProductDraft): Result<String> {
            saved = draft
            return Result.success(draft.id ?: "new-id")
        }
        override suspend fun setProductActive(id: String, active: Boolean): Result<Unit> = Result.success(Unit)
        override suspend fun setProductAvailable(id: String, available: Boolean): Result<Unit> = Result.success(Unit)
        override suspend fun setProductStock(id: String, trackStock: Boolean, stock: Int): Result<Unit> =
            Result.success(Unit)
        override suspend fun decrementStock(quantities: Map<String, Int>): Result<Unit> = Result.success(Unit)
        override suspend fun setProductPromotion(id: String, promotion: Promotion?): Result<Unit> =
            Result.success(Unit)
    }

    private fun useCase(repo: FakeRepository, online: Boolean = true) =
        SaveProductUseCase(repo, RequireOnlineUseCase(FakeConnectivity(online)), ValidateProductUseCase())

    @Test
    fun validProduct_isSavedWithTrimmedValuesAndCents() = runTest {
        val repo = FakeRepository()
        val result = useCase(repo)(null, "  Café  ", " Con leche ", "", "12,5")
        assertTrue(result.isSuccess)
        assertEquals("Café", repo.saved?.name)
        assertEquals("Con leche", repo.saved?.description)
        assertEquals(1250L, repo.saved?.price?.cents)
        assertEquals("new-id", result.getOrNull())
        assertNull(repo.saved?.id)
    }

    @Test
    fun blankNameAndBadPrice_reportBothErrors_andDoNotSave() = runTest {
        val repo = FakeRepository()
        val result = useCase(repo)(null, " ", "", "", "0")
        val errors = (result.exceptionOrNull() as ProductException).errors
        assertEquals(setOf(ProductError.NAME_BLANK, ProductError.PRICE_INVALID), errors)
        assertNull(repo.saved)
    }

    @Test
    fun offline_failsWithOfflineException_andDoesNotSave() = runTest {
        val repo = FakeRepository()
        val result = useCase(repo, online = false)(null, "Café", "", "", "10")
        assertIs<OfflineException>(result.exceptionOrNull())
        assertNull(repo.saved)
    }

    @Test
    fun editKeepsTheProductId() = runTest {
        val repo = FakeRepository()
        useCase(repo)("p1", "Café", "", "", "10")
        assertEquals("p1", repo.saved?.id)
    }
}
