package com.bistrio.app.payment.data.gateway

import com.bistrio.app.core.domain.time.currentTimeMillis
import com.bistrio.app.payment.domain.gateway.PaymentGateway
import com.bistrio.app.payment.domain.model.PaymentCharge
import com.bistrio.app.payment.domain.model.PaymentException
import com.bistrio.app.payment.domain.model.PaymentStatus
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.transformWhile
import kotlinx.coroutines.launch

enum class PaymentScenario(internal val outcome: PaymentStatus) {
    PAID(PaymentStatus.PAID),
    EXPIRED(PaymentStatus.EXPIRED),
    FAILED(PaymentStatus.FAILED)
}

class FakePaymentGateway(
    var scenario: PaymentScenario = PaymentScenario.PAID,
    private val resolveAfterMillis: Long = DEFAULT_RESOLVE_MILLIS,
    private val now: () -> Long = ::currentTimeMillis
) : PaymentGateway {
    private val statuses = mutableMapOf<String, MutableStateFlow<PaymentStatus>>()
    private var counter = 0

    override suspend fun createCharge(orderId: String): Result<PaymentCharge> {
        counter += 1
        statuses[orderId] = MutableStateFlow(PaymentStatus.PENDING)
        return Result.success(PaymentCharge("fake-$orderId-$counter", TEST_QR_BASE64, now() + CHARGE_LIFETIME_MILLIS))
    }

    override fun observeStatus(orderId: String): Flow<PaymentStatus> {
        val state = statuses[orderId] ?: return flow { throw PaymentException("No charge for order $orderId") }
        return flow {
            coroutineScope {
                val timer = launch {
                    delay(resolveAfterMillis)
                    state.compareAndSet(PaymentStatus.PENDING, scenario.outcome)
                }
                emitAll(
                    state.transformWhile {
                        emit(it)
                        !it.isFinal
                    }
                )
                timer.cancel()
            }
        }
    }

    override suspend fun cancel(orderId: String): Result<Unit> {
        val state = statuses[orderId] ?: return Result.failure(PaymentException("No charge for order $orderId"))
        return if (state.compareAndSet(PaymentStatus.PENDING, PaymentStatus.CANCELLED)) {
            Result.success(Unit)
        } else {
            Result.failure(PaymentException("The payment is already ${state.value}"))
        }
    }

    override suspend fun verify(orderId: String): Result<PaymentStatus> {
        val state = statuses[orderId] ?: return Result.failure(PaymentException("No charge for order $orderId"))
        if (scenario == PaymentScenario.PAID) state.compareAndSet(PaymentStatus.PENDING, PaymentStatus.PAID)
        return Result.success(state.value)
    }

    private companion object {
        const val DEFAULT_RESOLVE_MILLIS = 3_000L
        const val CHARGE_LIFETIME_MILLIS = 15 * 60 * 1_000L

        const val TEST_QR_BASE64 =
            "iVBORw0KGgoAAAANSUhEUgAAAFQAAABUAQAAAAA0EC1sAAAAeElEQVR42rVTsQ3AMAxCfcD/f8kHFDK0UyU8FEWRB2wT7EAP" +
                    "iF9iAHPACy++Ymh0Ts93eeRa8GeirefTtxb6KdZ64g/Y84Ok1e8dgGlS8snkaOGnp5ykVr/FcFE/bDuk3p+U7/1JhjvU+2Bu" +
                    "Nq7mW0hMohbz/e8/3g0ACaiqWME3AAAAAElFTkSuQmCC"
    }
}
