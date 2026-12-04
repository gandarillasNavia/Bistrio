package com.bistrio.app.payment.data.gateway

import com.bistrio.app.core.data.suspendResult
import com.bistrio.app.payment.data.dto.OrderRequestDto
import com.bistrio.app.payment.data.dto.PaymentStatusDto
import com.bistrio.app.payment.data.dto.QrChargeDto
import com.bistrio.app.payment.data.dto.toDomain
import com.bistrio.app.payment.domain.gateway.PaymentGateway
import com.bistrio.app.payment.domain.model.PaymentCharge
import com.bistrio.app.payment.domain.model.PaymentStatus
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore
import dev.gitlive.firebase.functions.functions
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.transformWhile
import kotlinx.serialization.Serializable

class CloudFunctionsPaymentGateway : PaymentGateway {
    private val orders get() = Firebase.firestore.collection("orders")

    override suspend fun createCharge(orderId: String): Result<PaymentCharge> = suspendResult {
        Firebase.functions.httpsCallable(CREATE_FUNCTION)
            .invoke(OrderRequestDto(orderId))
            .data<QrChargeDto>()
            .toDomain()
    }

    override fun observeStatus(orderId: String): Flow<PaymentStatus> =
        orders.document(orderId).snapshots
            .map { snapshot ->
                if (snapshot.exists) snapshot.data<OrderStatusDto>().toPaymentStatus() else PaymentStatus.PENDING
            }
            .transformWhile { status ->
                emit(status)
                !status.isFinal
            }

    override suspend fun cancel(orderId: String): Result<Unit> =
        suspendResult { Firebase.functions.httpsCallable(CANCEL_FUNCTION).invoke(OrderRequestDto(orderId)) }
            .map { }

    override suspend fun verify(orderId: String): Result<PaymentStatus> = suspendResult {
        Firebase.functions.httpsCallable(VERIFY_FUNCTION)
            .invoke(OrderRequestDto(orderId))
            .data<PaymentStatusDto>()
            .toDomain()
    }

    private companion object {
        const val VERIFY_FUNCTION = "verifyQrPayment"
        const val CREATE_FUNCTION = "createQrCharge"
        const val CANCEL_FUNCTION = "cancelQrCharge"
    }
}

@Serializable
private data class OrderStatusDto(val status: String = "")

private fun OrderStatusDto.toPaymentStatus(): PaymentStatus = when (status) {
    "CONFIRMED", "IN_PREPARATION", "READY", "DELIVERED" -> PaymentStatus.PAID
    "CANCELLED" -> PaymentStatus.CANCELLED
    "REJECTED" -> PaymentStatus.FAILED
    else -> PaymentStatus.PENDING
}
