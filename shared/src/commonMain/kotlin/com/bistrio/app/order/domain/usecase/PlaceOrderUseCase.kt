package com.bistrio.app.order.domain.usecase

import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.order.domain.model.Cart
import com.bistrio.app.order.domain.model.EmptyCartException
import com.bistrio.app.order.domain.model.MAX_ORDER_LINES
import com.bistrio.app.order.domain.model.OrderTooLargeException
import com.bistrio.app.order.domain.model.toDraft
import com.bistrio.app.order.domain.repository.OrderRepository

class PlaceOrderUseCase(
    private val repository: OrderRepository,
    private val requireOnline: RequireOnlineUseCase
) {
    suspend operator fun invoke(cart: Cart, now: Long): Result<String> {
        if (cart.isEmpty) return Result.failure(EmptyCartException())
        if (cart.lines.size > MAX_ORDER_LINES) return Result.failure(OrderTooLargeException())
        requireOnline().onFailure { return Result.failure(it) }
        return repository.create(cart.toDraft(now))
    }
}
