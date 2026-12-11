package com.bistrio.app.payment.domain.usecase

import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.payment.domain.gateway.PaymentGateway
import com.bistrio.app.payment.domain.model.PaymentStatus
import kotlinx.coroutines.delay

class AwaitPaymentUseCase(
    private val gateway: PaymentGateway,
    private val requireOnline: RequireOnlineUseCase,
    private val intervalMillis: Long = DEFAULT_INTERVAL_MILLIS
) {
    suspend operator fun invoke(orderId: String): PaymentStatus {
        while (true) {
            delay(intervalMillis)
            if (requireOnline().isFailure) continue
            val status = gateway.verify(orderId).getOrNull()
            if (status != null && status.isFinal) return status
        }
    }

    companion object {
        const val DEFAULT_INTERVAL_MILLIS = 20_000L
    }
}
