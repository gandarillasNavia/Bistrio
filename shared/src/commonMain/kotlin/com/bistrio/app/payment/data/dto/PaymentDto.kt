package com.bistrio.app.payment.data.dto

import com.bistrio.app.payment.domain.model.PaymentCharge
import com.bistrio.app.payment.domain.model.PaymentStatus
import kotlinx.serialization.Serializable

@Serializable
data class PaymentRequestDto(val orderId: String)

@Serializable
data class ChargeIdDto(val chargeId: String)

@Serializable
data class PaymentChargeDto(
    val chargeId: String = "",
    val qrImageBase64: String = "",
    val expiresAt: Long = 0
)

@Serializable
data class PaymentDto(val status: String = "")

fun PaymentChargeDto.toDomain() = PaymentCharge(chargeId, qrImageBase64, expiresAt)

fun PaymentDto.toStatus(): PaymentStatus =
    PaymentStatus.entries.firstOrNull { it.name == status } ?: PaymentStatus.PENDING
