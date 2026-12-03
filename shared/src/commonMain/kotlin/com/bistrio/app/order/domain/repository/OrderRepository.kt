package com.bistrio.app.order.domain.repository

import com.bistrio.app.order.domain.model.Order
import com.bistrio.app.order.domain.model.OrderDraft

interface OrderRepository {
    suspend fun create(draft: OrderDraft): Result<String>

    suspend fun getOrder(id: String): Result<Order>
}
