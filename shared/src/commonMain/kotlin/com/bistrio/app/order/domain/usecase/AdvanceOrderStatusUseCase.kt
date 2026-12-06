package com.bistrio.app.order.domain.usecase

import com.bistrio.app.order.domain.model.Order
import com.bistrio.app.order.domain.model.nextStep
import com.bistrio.app.order.domain.repository.OrderRepository

class AdvanceOrderStatusUseCase(private val repository: OrderRepository) {
    suspend operator fun invoke(order: Order): Result<Unit> {
        val next = order.status.nextStep()
            ?: return Result.failure(IllegalStateException("The order ${order.id} has no next step"))
        return repository.advance(order.id, order.status, next)
    }
}
