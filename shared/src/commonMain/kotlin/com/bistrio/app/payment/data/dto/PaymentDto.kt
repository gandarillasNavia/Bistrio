package com.bistrio.app.payment.data.dto

import com.bistrio.app.payment.domain.model.PaymentCharge
import kotlinx.serialization.Serializable

@Serializable
data class OrderRequestDto(val orderId: String)

@Serializable
data class QrChargeDto(
    val qrId: String = "",
    val qrImage: String = "",
    val expiresAt: Long = 0
)

fun QrChargeDto.toDomain() = PaymentCharge(qrId, qrImage, expiresAt)
