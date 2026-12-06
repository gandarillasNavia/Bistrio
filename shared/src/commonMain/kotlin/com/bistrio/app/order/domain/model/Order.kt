package com.bistrio.app.order.domain.model

import com.bistrio.app.core.domain.valueobject.Money
import com.bistrio.app.menu.domain.model.currentPrice

enum class OrderStatus {
    PENDING_PAYMENT,
    CONFIRMED,
    IN_PREPARATION,
    READY,
    DELIVERED,
    CANCELLED
}

const val MAX_ORDER_LINES = 30

data class OrderItem(val productId: String, val name: String, val unitPrice: Money, val quantity: Int)

data class OrderDraft(val items: List<OrderItem>, val total: Money, val note: String)

data class Order(
    val id: String,
    val items: List<OrderItem>,
    val total: Money,
    val note: String,
    val status: OrderStatus,
    val createdAt: Long = 0,
    val customerName: String = "",
    val customerPhone: String? = null
)

class StaleOrderException : Exception("The order is no longer in the state that was shown")

class EmptyCartException : Exception("The cart is empty")

class OrderTooLargeException : Exception("An order can have at most $MAX_ORDER_LINES different products")

fun Cart.toDraft(now: Long): OrderDraft = OrderDraft(
    items = lines.map { OrderItem(it.product.id, it.product.name, it.product.currentPrice(now), it.quantity) },
    total = total(now),
    note = note.trim()
)
