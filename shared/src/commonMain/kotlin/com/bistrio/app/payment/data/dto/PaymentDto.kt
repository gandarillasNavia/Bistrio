package com.bistrio.app.payment.data.dto

import com.bistrio.app.payment.domain.model.PaymentCharge
import com.bistrio.app.payment.domain.model.PaymentStatus
import kotlinx.serialization.Serializable

@Serializable
data class OrderRequestDto(val orderId: String)

@Serializable
data class QrChargeDto(
    val qrId: String = "",
    val qrImage: String = "",
    val expiresAt: Long = 0
)

@Serializable
data class PaymentStatusDto(val status: String = "")

fun PaymentStatusDto.toDomain(): PaymentStatus =
    PaymentStatus.entries.firstOrNull { it.name == status } ?: PaymentStatus.PENDING

fun QrChargeDto.toDomain() = PaymentCharge(qrId, qrImage, expiresAt)
