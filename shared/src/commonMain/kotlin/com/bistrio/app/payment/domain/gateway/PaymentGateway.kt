package com.bistrio.app.payment.domain.gateway

import com.bistrio.app.payment.domain.model.PaymentCharge
import com.bistrio.app.payment.domain.model.PaymentStatus
import kotlinx.coroutines.flow.Flow

interface PaymentGateway {
    suspend fun createCharge(orderId: String): Result<PaymentCharge>

    fun observeStatus(orderId: String): Flow<PaymentStatus>

    suspend fun cancel(orderId: String): Result<Unit>

    suspend fun verify(orderId: String): Result<PaymentStatus>
}
