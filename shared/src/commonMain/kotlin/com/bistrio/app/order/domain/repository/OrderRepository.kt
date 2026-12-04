package com.bistrio.app.order.domain.repository

import com.bistrio.app.order.domain.model.Order
import com.bistrio.app.order.domain.model.OrderDraft
import kotlinx.coroutines.flow.Flow

interface OrderRepository {
    suspend fun create(draft: OrderDraft): Result<String>

    suspend fun getOrder(id: String): Result<Order>

    fun observeOrder(id: String): Flow<Order?>

    fun observeMyOrders(): Flow<List<Order>>
}
