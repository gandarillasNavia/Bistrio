package com.bistrio.app.order.domain.usecase

import com.bistrio.app.core.domain.valueobject.Money
import com.bistrio.app.order.domain.model.Order
import com.bistrio.app.order.domain.model.OrderStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StaffOrdersUseCasesTest {
    private fun order(id: String, status: OrderStatus, createdAt: Long = 0) =
        Order(id, emptyList(), Money.ZERO, "", status, createdAt)

    @Test
    fun activeOrders_comeOldestFirst() = runTest {
        val repository = FakeOrderRepository()
        repository.orders.value = listOf(
            order("b", OrderStatus.READY, createdAt = 30),
            order("a", OrderStatus.CONFIRMED, createdAt = 10),
            order("c", OrderStatus.IN_PREPARATION, createdAt = 20)
        )
        assertEquals(listOf("a", "c", "b"), ObserveActiveOrdersUseCase(repository)().first().map { it.id })
    }

    @Test
    fun advance_movesToTheNextStepFromTheShownState() = runTest {
        val repository = FakeOrderRepository()
        val result = AdvanceOrderStatusUseCase(repository)(order("o1", OrderStatus.CONFIRMED))
        assertTrue(result.isSuccess)
        assertEquals(Triple("o1", OrderStatus.CONFIRMED, OrderStatus.IN_PREPARATION), repository.advanced)
    }

    @Test
    fun advance_failsWithoutTouchingDataWhenThereIsNoNextStep() = runTest {
        val repository = FakeOrderRepository()
        val result = AdvanceOrderStatusUseCase(repository)(order("o1", OrderStatus.DELIVERED))
        assertTrue(result.isFailure)
        assertNull(repository.advanced)
    }

    @Test
    fun advance_returnsTheRepositoryFailure() = runTest {
        val repository = FakeOrderRepository().apply { advanceResult = Result.failure(IllegalStateException("x")) }
        assertTrue(AdvanceOrderStatusUseCase(repository)(order("o1", OrderStatus.READY)).isFailure)
    }
}
