package com.bistrio.app.payment.data.gateway

import com.bistrio.app.payment.domain.model.PaymentStatus
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi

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
        val id = gateway.createCharge("o1").getOrThrow().chargeId
        assertEquals(listOf(PaymentStatus.PENDING, PaymentStatus.PAID), gateway.observeStatus(id).toList())
    }

    @Test
    fun expiredScenario_goesFromPendingToExpired() = runTest {
        val gateway = gateway(PaymentScenario.EXPIRED)
        val id = gateway.createCharge("o1").getOrThrow().chargeId
        assertEquals(listOf(PaymentStatus.PENDING, PaymentStatus.EXPIRED), gateway.observeStatus(id).toList())
    }

    @Test
    fun failedScenario_goesFromPendingToFailed() = runTest {
        val gateway = gateway(PaymentScenario.FAILED)
        val id = gateway.createCharge("o1").getOrThrow().chargeId
        assertEquals(listOf(PaymentStatus.PENDING, PaymentStatus.FAILED), gateway.observeStatus(id).toList())
    }

    @Test
    fun cancelBeforeItResolves_endsInCancelled() = runTest {
        val gateway = gateway(PaymentScenario.PAID)
        val id = gateway.createCharge("o1").getOrThrow().chargeId
        val seen = mutableListOf<PaymentStatus>()
        val job = launch { gateway.observeStatus(id).toList(seen) }
        advanceTimeBy(500)
        assertTrue(gateway.cancel(id).isSuccess)
        job.join()
        assertEquals(listOf(PaymentStatus.PENDING, PaymentStatus.CANCELLED), seen)
    }

    @Test
    fun cancelAfterItWasPaid_fails() = runTest {
        val gateway = gateway(PaymentScenario.PAID)
        val id = gateway.createCharge("o1").getOrThrow().chargeId
        gateway.observeStatus(id).toList()
        assertTrue(gateway.cancel(id).isFailure)
    }

    @Test
    fun unknownCharge_failsToCancelAndToObserve() = runTest {
        val gateway = gateway(PaymentScenario.PAID)
        assertTrue(gateway.cancel("nope").isFailure)
        assertTrue(runCatching { gateway.observeStatus("nope").toList() }.isFailure)
    }

    @Test
    fun everyChargeGetsItsOwnId() = runTest {
        val gateway = gateway(PaymentScenario.PAID)
        val first = gateway.createCharge("o1").getOrThrow().chargeId
        val second = gateway.createCharge("o1").getOrThrow().chargeId
        assertFalse(first == second)
    }
}
