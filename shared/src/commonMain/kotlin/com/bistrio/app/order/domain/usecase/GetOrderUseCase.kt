package com.bistrio.app.order.domain.usecase

import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.order.domain.model.Order
import com.bistrio.app.order.domain.repository.OrderRepository

class GetOrderUseCase(
    private val repository: OrderRepository,
    private val requireOnline: RequireOnlineUseCase
) {
    suspend operator fun invoke(id: String): Result<Order> {
        requireOnline().onFailure { return Result.failure(it) }
        return repository.getOrder(id)
    }
}
