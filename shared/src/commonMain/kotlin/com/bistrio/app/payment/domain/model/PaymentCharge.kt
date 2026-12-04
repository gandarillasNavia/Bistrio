package com.bistrio.app.payment.domain.model

import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

data class PaymentCharge(
    val qrId: String,
    val qrImageBase64: String,
    val expiresAt: Long
)

class PaymentException(message: String) : Exception(message)

@OptIn(ExperimentalEncodingApi::class)
fun decodeQrImage(base64: String): ByteArray = Base64.decode(base64.substringAfter("base64,"))
