package com.bistrio.app.payment.data.gateway

import com.bistrio.app.payment.domain.model.PaymentStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FakePaymentGatewayTest {
    private fun gateway(scenario: PaymentScenario) =
        FakePaymentGateway(scenario, resolveAfterMillis = 1_000, now = { 0 })

    @Test
    fun createCharge_returnsATestQrThatExpiresInFifteenMinutes() = runTest {
        val charge = gateway(PaymentScenario.PAID).createCharge("o1").getOrThrow()
        assertTrue(charge.qrImageBase64.isNotBlank())
        assertEquals(15 * 60 * 1_000L, charge.expiresAt)
    }

    @Test
    fun paidScenario_goesFromPendingToPaid() = runTest {
        val gateway = gateway(PaymentScenario.PAID)
        gateway.createCharge("o1")
        assertEquals(listOf(PaymentStatus.PENDING, PaymentStatus.PAID), gateway.observeStatus("o1").toList())
    }

    @Test
    fun expiredScenario_goesFromPendingToExpired() = runTest {
        val gateway = gateway(PaymentScenario.EXPIRED)
        gateway.createCharge("o1")
        assertEquals(listOf(PaymentStatus.PENDING, PaymentStatus.EXPIRED), gateway.observeStatus("o1").toList())
    }

    @Test
    fun failedScenario_goesFromPendingToFailed() = runTest {
        val gateway = gateway(PaymentScenario.FAILED)
        gateway.createCharge("o1")
        assertEquals(listOf(PaymentStatus.PENDING, PaymentStatus.FAILED), gateway.observeStatus("o1").toList())
    }

    @Test
    fun cancelBeforeItResolves_endsInCancelled() = runTest {
        val gateway = gateway(PaymentScenario.PAID)
        gateway.createCharge("o1")
        val seen = mutableListOf<PaymentStatus>()
        val job = launch { gateway.observeStatus("o1").toList(seen) }
        advanceTimeBy(500)
        assertTrue(gateway.cancel("o1").isSuccess)
        job.join()
        assertEquals(listOf(PaymentStatus.PENDING, PaymentStatus.CANCELLED), seen)
    }

    @Test
    fun cancelAfterItWasPaid_fails() = runTest {
        val gateway = gateway(PaymentScenario.PAID)
        gateway.createCharge("o1")
        gateway.observeStatus("o1").toList()
        assertTrue(gateway.cancel("o1").isFailure)
    }

    @Test
    fun orderWithoutCharge_failsToCancelAndToObserve() = runTest {
        val gateway = gateway(PaymentScenario.PAID)
        assertTrue(gateway.cancel("nope").isFailure)
        assertTrue(runCatching { gateway.observeStatus("nope").toList() }.isFailure)
    }

    @Test
    fun askingAgainForTheSameOrder_givesANewQrAndRestartsAsPending() = runTest {
        val gateway = gateway(PaymentScenario.EXPIRED)
        val first = gateway.createCharge("o1").getOrThrow()
        gateway.observeStatus("o1").toList()
        val second = gateway.createCharge("o1").getOrThrow()
        assertFalse(first.qrId == second.qrId)
        assertEquals(PaymentStatus.PENDING, gateway.observeStatus("o1").toList().first())
    }

    @Test
    fun verify_inThePaidScenario_findsThePayment() = runTest {
        val gateway = gateway(PaymentScenario.PAID)
        gateway.createCharge("o1")
        assertEquals(PaymentStatus.PAID, gateway.verify("o1").getOrThrow())
        assertEquals(listOf(PaymentStatus.PAID), gateway.observeStatus("o1").toList())
    }

    @Test
    fun verify_inOtherScenarios_findsNothingYet() = runTest {
        val gateway = gateway(PaymentScenario.EXPIRED)
        gateway.createCharge("o1")
        assertEquals(PaymentStatus.PENDING, gateway.verify("o1").getOrThrow())
    }

    @Test
    fun verify_withoutACharge_fails() = runTest {
        assertTrue(gateway(PaymentScenario.PAID).verify("nope").isFailure)
    }
}
