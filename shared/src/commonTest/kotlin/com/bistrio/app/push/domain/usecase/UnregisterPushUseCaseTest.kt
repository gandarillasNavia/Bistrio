package com.bistrio.app.push.domain.usecase

import com.bistrio.app.push.domain.service.STAFF_TOPIC
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class UnregisterPushUseCaseTest {
    @Test
    fun removesOnlyThisDeviceToken_unsubscribesAndDeletesToken() = runTest {
        val push = FakePushService("token-1").also { it.subscribe(STAFF_TOPIC) }
        val tokens = FakePushTokenRepository().also { it.saved += setOf("token-1", "other-phone") }

        val result = UnregisterPushUseCase(push, tokens)()

        assertTrue(result.isSuccess)
        assertEquals(setOf("other-phone"), tokens.saved)
        assertFalse(STAFF_TOPIC in push.subscribed)
        assertTrue(push.tokenDeleted)
    }

    @Test
    fun withoutToken_doesNothing() = runTest {
        val push = FakePushService(token = null)
        assertTrue(UnregisterPushUseCase(push, FakePushTokenRepository())().isSuccess)
        assertFalse(push.tokenDeleted)
    }

    @Test
    fun whenRemovingFails_returnsFailureAndKeepsTheToken() = runTest {
        val push = FakePushService()
        val result = UnregisterPushUseCase(push, FakePushTokenRepository(fails = true))()
        assertTrue(result.isFailure)
        assertFalse(push.tokenDeleted)
    }
}
