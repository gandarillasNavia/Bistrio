package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.core.domain.connectivity.OfflineException
import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.menu.domain.model.InsufficientStockException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DecrementStockUseCaseTest {
    private fun useCase(repo: FakeMenuRepository, online: Boolean = true) =
        DecrementStockUseCase(repo, RequireOnlineUseCase(FakeConnectivity(online)))

    @Test
    fun orderedQuantities_areSentTogether() = runTest {
        val repo = FakeMenuRepository()
        assertTrue(useCase(repo)(mapOf("a" to 2, "b" to 1)).isSuccess)
        assertEquals(mapOf("a" to 2, "b" to 1), repo.decremented)
    }

    @Test
    fun emptyOrder_doesNothing() = runTest {
        val repo = FakeMenuRepository()
        assertTrue(useCase(repo)(emptyMap()).isSuccess)
        assertNull(repo.decremented)
    }

    @Test
    fun zeroOrNegativeQuantity_isRejected() = runTest {
        val repo = FakeMenuRepository()
        assertIs<IllegalArgumentException>(useCase(repo)(mapOf("a" to 0)).exceptionOrNull())
        assertIs<IllegalArgumentException>(useCase(repo)(mapOf("a" to 1, "b" to -2)).exceptionOrNull())
        assertNull(repo.decremented)
    }

    @Test
    fun insufficientStock_comesBackAsFailure() = runTest {
        val repo = FakeMenuRepository().apply { decrementResult = Result.failure(InsufficientStockException("a")) }
        val error = useCase(repo)(mapOf("a" to 5)).exceptionOrNull()
        assertIs<InsufficientStockException>(error)
        assertEquals("a", error.productId)
    }

    @Test
    fun offline_failsAndDoesNotWrite() = runTest {
        val repo = FakeMenuRepository()
        assertIs<OfflineException>(useCase(repo, online = false)(mapOf("a" to 1)).exceptionOrNull())
        assertNull(repo.decremented)
    }
}
