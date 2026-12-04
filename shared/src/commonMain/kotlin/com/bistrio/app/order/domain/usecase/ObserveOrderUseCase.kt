package com.bistrio.app.order.domain.usecase

import com.bistrio.app.order.domain.model.Order
import com.bistrio.app.order.domain.repository.OrderRepository
import kotlinx.coroutines.flow.Flow

class ObserveOrderUseCase(private val repository: OrderRepository) {
    operator fun invoke(id: String): Flow<Order?> = repository.observeOrder(id)
}
