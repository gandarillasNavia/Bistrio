package com.bistrio.app.payment.domain.model

data class PaymentCharge(
    val chargeId: String,
    val qrImageBase64: String,
    val expiresAt: Long
)

class PaymentException(message: String) : Exception(message)
