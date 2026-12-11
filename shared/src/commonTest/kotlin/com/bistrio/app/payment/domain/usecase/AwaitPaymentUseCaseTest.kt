package com.bistrio.app.payment.domain.usecase

import com.bistrio.app.core.domain.connectivity.ConnectivityObserver
import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.payment.domain.gateway.PaymentGateway
import com.bistrio.app.payment.domain.model.PaymentCharge
import com.bistrio.app.payment.domain.model.PaymentStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AwaitPaymentUseCaseTest {
    private class FakeConnectivity(online: Boolean) : ConnectivityObserver {
        override val isOnline: MutableStateFlow<Boolean> = MutableStateFlow(online)
    }

    private class ScriptedGateway(private val answers: List<Result<PaymentStatus>>) : PaymentGateway {
        var asked = 0
            private set

        override suspend fun verify(orderId: String): Result<PaymentStatus> = answers[asked++]

        override suspend fun createCharge(orderId: String): Result<PaymentCharge> = error("not used")

        override fun observeStatus(orderId: String): Flow<PaymentStatus> = error("not used")

        override suspend fun cancel(orderId: String): Result<Unit> = error("not used")
    }

    private fun useCase(gateway: PaymentGateway, connectivity: ConnectivityObserver) =
        AwaitPaymentUseCase(gateway, RequireOnlineUseCase(connectivity), intervalMillis = 1_000)

    @Test
    fun asksEveryIntervalUntilThePaymentIsNoLongerPending() = runTest {
        val gateway = ScriptedGateway(
            listOf(
                Result.success(PaymentStatus.PENDING),
                Result.success(PaymentStatus.PENDING),
                Result.success(PaymentStatus.PAID)
            )
        )

        val status = useCase(gateway, FakeConnectivity(true))("o1")

        assertEquals(PaymentStatus.PAID, status)
        assertEquals(3, gateway.asked)
        assertEquals(3_000, testScheduler.currentTime)
    }

    @Test
    fun aFailedAskIsTriedAgainOnTheNextTurn() = runTest {
        val gateway = ScriptedGateway(
            listOf(Result.failure(IllegalStateException()), Result.success(PaymentStatus.EXPIRED))
        )

        val status = useCase(gateway, FakeConnectivity(true))("o1")

        assertEquals(PaymentStatus.EXPIRED, status)
        assertEquals(2, gateway.asked)
    }

    @Test
    fun withoutInternetItDoesNotAskTheBankUntilItIsBack() = runTest {
        val connectivity = FakeConnectivity(false)
        val gateway = ScriptedGateway(listOf(Result.success(PaymentStatus.PAID)))
        val waiting = async { useCase(gateway, connectivity)("o1") }

        advanceTimeBy(5_000)
        assertEquals(0, gateway.asked)

        connectivity.isOnline.value = true
        assertEquals(PaymentStatus.PAID, waiting.await())
        assertEquals(1, gateway.asked)
    }
}
