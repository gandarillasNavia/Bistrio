package com.bistrio.app.payment.domain.model

enum class PaymentStatus {
    PENDING,
    PAID,
    CANCELLED,
    EXPIRED,
    FAILED;

    val isFinal: Boolean get() = this != PENDING
}
