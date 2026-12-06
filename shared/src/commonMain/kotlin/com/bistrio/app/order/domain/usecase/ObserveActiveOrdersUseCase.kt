package com.bistrio.app.order.domain.usecase

import com.bistrio.app.order.domain.model.Order
import com.bistrio.app.order.domain.repository.OrderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveActiveOrdersUseCase(private val repository: OrderRepository) {
    operator fun invoke(): Flow<List<Order>> = repository.observeActiveOrders()
        .map { orders -> orders.sortedBy { it.createdAt } }
}
