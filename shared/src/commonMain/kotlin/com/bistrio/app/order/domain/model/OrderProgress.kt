package com.bistrio.app.order.domain.model

val ORDER_PROGRESS: List<OrderStatus> = listOf(
    OrderStatus.PENDING_PAYMENT,
    OrderStatus.CONFIRMED,
    OrderStatus.IN_PREPARATION,
    OrderStatus.READY,
    OrderStatus.DELIVERED
)

fun OrderStatus.progressIndex(): Int = ORDER_PROGRESS.indexOf(this)

val OrderStatus.isInProgress: Boolean
    get() = this != OrderStatus.DELIVERED && this != OrderStatus.CANCELLED

val STAFF_BOARD_STATUSES: List<OrderStatus> = listOf(
    OrderStatus.CONFIRMED,
    OrderStatus.IN_PREPARATION,
    OrderStatus.READY
)

fun OrderStatus.nextStep(): OrderStatus? = when (this) {
    OrderStatus.CONFIRMED -> OrderStatus.IN_PREPARATION
    OrderStatus.IN_PREPARATION -> OrderStatus.READY
    OrderStatus.READY -> OrderStatus.DELIVERED
    else -> null
}
