package com.bistrio.app.order.domain.usecase

import com.bistrio.app.core.domain.valueobject.Money
import com.bistrio.app.order.domain.model.Order
import com.bistrio.app.order.domain.model.OrderDraft
import com.bistrio.app.order.domain.model.OrderStatus
import com.bistrio.app.order.domain.model.STAFF_BOARD_STATUSES
import com.bistrio.app.order.domain.repository.OrderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeOrderRepository : OrderRepository {
    var created: OrderDraft? = null
    val orders = MutableStateFlow<List<Order>>(emptyList())

    override suspend fun create(draft: OrderDraft): Result<String> {
        created = draft
        return Result.success("order-1")
    }

    override suspend fun getOrder(id: String): Result<Order> =
        Result.success(Order(id, emptyList(), Money.ZERO, "", OrderStatus.PENDING_PAYMENT))

    override fun observeOrder(id: String): Flow<Order?> = orders.map { list -> list.firstOrNull { it.id == id } }

    override fun observeMyOrders(): Flow<List<Order>> = orders

    override fun observeActiveOrders(): Flow<List<Order>> =
        orders.map { list -> list.filter { it.status in STAFF_BOARD_STATUSES } }

    override fun observeOrdersSince(since: Long): Flow<List<Order>> =
        orders.map { list -> list.filter { it.createdAt >= since } }

    var advanced: Triple<String, OrderStatus, OrderStatus>? = null
    var advanceResult: Result<Unit> = Result.success(Unit)

    override suspend fun advance(id: String, from: OrderStatus, to: OrderStatus): Result<Unit> {
        advanced = Triple(id, from, to)
        return advanceResult
    }
}
