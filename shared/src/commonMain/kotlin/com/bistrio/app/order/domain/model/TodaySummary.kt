package com.bistrio.app.order.domain.model

import com.bistrio.app.core.domain.valueobject.Money

data class TodaySummary(val orders: Int, val earnings: Money, val pending: Int)

private val PAID_STATUSES = setOf(
    OrderStatus.CONFIRMED,
    OrderStatus.IN_PREPARATION,
    OrderStatus.READY,
    OrderStatus.DELIVERED
)

fun summarizeToday(todayOrders: List<Order>, activeOrders: List<Order>): TodaySummary {
    val paid = todayOrders.filter { it.status in PAID_STATUSES }
    return TodaySummary(
        orders = paid.size,
        earnings = paid.fold(Money.ZERO) { sum, order -> sum + order.total },
        pending = activeOrders.size
    )
}
