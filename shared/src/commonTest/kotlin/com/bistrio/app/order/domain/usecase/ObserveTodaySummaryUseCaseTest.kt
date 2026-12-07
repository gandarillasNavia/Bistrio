package com.bistrio.app.order.domain.usecase

import com.bistrio.app.core.domain.time.BoliviaDate
import com.bistrio.app.core.domain.time.boliviaHour
import com.bistrio.app.core.domain.valueobject.Money
import com.bistrio.app.order.domain.model.Order
import com.bistrio.app.order.domain.model.OrderStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveTodaySummaryUseCaseTest {
    private val startOfToday = requireNotNull(BoliviaDate.startOfDay("06/12/2026"))
    private val now = startOfToday + HOUR * 15

    private fun order(id: String, status: OrderStatus, cents: Long, createdAt: Long) =
        Order(id, emptyList(), Money(cents), "", status, createdAt)

    @Test
    fun countsOnlyPaidOrdersOfToday() = runTest {
        val repository = FakeOrderRepository()
        repository.orders.value = listOf(
            order("yesterday", OrderStatus.DELIVERED, 5000, startOfToday - 1),
            order("unpaid", OrderStatus.PENDING_PAYMENT, 4000, startOfToday + 1),
            order("cancelled", OrderStatus.CANCELLED, 3000, startOfToday + 2),
            order("delivered", OrderStatus.DELIVERED, 2500, startOfToday + 3),
            order("ready", OrderStatus.READY, 1500, startOfToday + 4)
        )
        val summary = ObserveTodaySummaryUseCase(repository) { now }().first()
        assertEquals(2, summary.orders)
        assertEquals(Money(4000), summary.earnings)
    }

    @Test
    fun pendingIsWhatIsStillToBeDelivered() = runTest {
        val repository = FakeOrderRepository()
        repository.orders.value = listOf(
            order("a", OrderStatus.CONFIRMED, 1000, startOfToday + 1),
            order("b", OrderStatus.DELIVERED, 1000, startOfToday + 2)
        )
        val summary = ObserveTodaySummaryUseCase(repository) { now }().first()
        assertEquals(1, summary.pending)
    }

    @Test
    fun hourOfDayIsInBolivia() {
        assertEquals(15, boliviaHour(now))
        assertEquals(0, boliviaHour(startOfToday))
        assertEquals(23, boliviaHour(startOfToday - 1))
    }

    private companion object {
        const val HOUR = 3_600_000L
    }
}
