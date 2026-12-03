package com.bistrio.app.payment.data.gateway

import com.bistrio.app.core.data.suspendResult
import com.bistrio.app.payment.data.dto.ChargeIdDto
import com.bistrio.app.payment.data.dto.PaymentChargeDto
import com.bistrio.app.payment.data.dto.PaymentDto
import com.bistrio.app.payment.data.dto.PaymentRequestDto
import com.bistrio.app.payment.data.dto.toDomain
import com.bistrio.app.payment.data.dto.toStatus
import com.bistrio.app.payment.domain.gateway.PaymentGateway
import com.bistrio.app.payment.domain.model.PaymentCharge
import com.bistrio.app.payment.domain.model.PaymentStatus
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore
import dev.gitlive.firebase.functions.functions
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.transformWhile

class CloudFunctionsPaymentGateway : PaymentGateway {
    private val payments get() = Firebase.firestore.collection("payments")

    override suspend fun createCharge(orderId: String): Result<PaymentCharge> = suspendResult {
        Firebase.functions.httpsCallable(CREATE_FUNCTION)
            .invoke(PaymentRequestDto(orderId))
            .data<PaymentChargeDto>()
            .toDomain()
    }

    override fun observeStatus(chargeId: String): Flow<PaymentStatus> =
        payments.document(chargeId).snapshots
            .map { snapshot -> if (snapshot.exists) snapshot.data<PaymentDto>().toStatus() else PaymentStatus.PENDING }
            .transformWhile { status ->
                emit(status)
                !status.isFinal
            }

    override suspend fun cancel(chargeId: String): Result<Unit> =
        suspendResult { Firebase.functions.httpsCallable(CANCEL_FUNCTION).invoke(ChargeIdDto(chargeId)) }
            .map { }

    private companion object {
        const val CREATE_FUNCTION = "createPayment"
        const val CANCEL_FUNCTION = "cancelPayment"
    }
}
