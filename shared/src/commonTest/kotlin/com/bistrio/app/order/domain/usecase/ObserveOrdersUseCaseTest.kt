package com.bistrio.app.order.domain.usecase

import com.bistrio.app.core.domain.valueobject.Money
import com.bistrio.app.order.domain.model.Order
import com.bistrio.app.order.domain.model.OrderStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveOrdersUseCaseTest {
    private val repository = FakeOrderRepository()

    private fun order(id: String, createdAt: Long, status: OrderStatus = OrderStatus.PENDING_PAYMENT) =
        Order(id, emptyList(), Money(100), "", status, createdAt)

    @Test
    fun myOrders_areSortedNewestFirst() = runTest {
        repository.orders.value = listOf(order("old", 1), order("new", 3), order("mid", 2))
        val orders = ObserveMyOrdersUseCase(repository)().first()
        assertEquals(listOf("new", "mid", "old"), orders.map { it.id })
    }

    @Test
    fun myOrders_keepsOnlyTheMostRecent() = runTest {
        repository.orders.value = (1..MAX_RECENT_ORDERS + 5).map { order("o$it", it.toLong()) }
        val orders = ObserveMyOrdersUseCase(repository)().first()
        assertEquals(MAX_RECENT_ORDERS, orders.size)
        assertEquals("o${MAX_RECENT_ORDERS + 5}", orders.first().id)
    }

    @Test
    fun order_emitsEachStatusChangeAndNullWhenMissing() = runTest(UnconfinedTestDispatcher()) {
        repository.orders.value = listOf(order("a", 1))
        val emitted = mutableListOf<Order?>()
        val job = launch { ObserveOrderUseCase(repository)("a").take(3).toList(emitted) }
        repository.orders.value = listOf(order("a", 1, OrderStatus.IN_PREPARATION))
        repository.orders.value = emptyList()
        job.join()
        assertEquals(OrderStatus.PENDING_PAYMENT, emitted[0]?.status)
        assertEquals(OrderStatus.IN_PREPARATION, emitted[1]?.status)
        assertNull(emitted[2])
    }
}
