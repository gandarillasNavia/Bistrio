package com.bistrio.app.order.domain.usecase

import com.bistrio.app.order.domain.model.Order
import com.bistrio.app.order.domain.repository.OrderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

const val MAX_RECENT_ORDERS = 30

class ObserveMyOrdersUseCase(private val repository: OrderRepository) {
    operator fun invoke(): Flow<List<Order>> = repository.observeMyOrders()
        .map { orders -> orders.sortedByDescending { it.createdAt }.take(MAX_RECENT_ORDERS) }
}
