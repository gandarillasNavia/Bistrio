package com.bistrio.app.order.data.dto

import com.bistrio.app.core.data.dto.Auditable
import com.bistrio.app.core.domain.valueobject.Money
import com.bistrio.app.order.domain.model.Order
import com.bistrio.app.order.domain.model.OrderItem
import com.bistrio.app.order.domain.model.OrderStatus
import kotlinx.serialization.Serializable

@Serializable
data class OrderItemDto(
    val productId: String,
    val name: String,
    val priceCents: Long,
    val quantity: Int
)

@Serializable
data class OrderDto(
    val customerId: String,
    val customerName: String,
    val customerPhone: String? = null,
    val items: List<OrderItemDto>,
    val totalCents: Long,
    val status: String,
    val note: String = "",
    override val createdAt: Long,
    override val createdBy: String,
    override val lastModifiedAt: Long,
    override val lastModifiedBy: String
) : Auditable

fun OrderItem.toDto() = OrderItemDto(productId, name, unitPrice.cents, quantity)

fun OrderItemDto.toDomain() = OrderItem(productId, name, Money(priceCents), quantity)

fun OrderDto.toDomain(id: String) = Order(
    id = id,
    items = items.map { it.toDomain() },
    total = Money(totalCents),
    note = note,
    status = OrderStatus.valueOf(status),
    createdAt = createdAt,
    customerName = customerName,
    customerPhone = customerPhone
)
