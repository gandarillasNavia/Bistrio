package com.bistrio.app.push.domain.usecase

import com.bistrio.app.auth.domain.model.Role
import com.bistrio.app.push.domain.service.STAFF_TOPIC
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RegisterPushUseCaseTest {
    private val push = FakePushService()
    private val tokens = FakePushTokenRepository()

    private fun useCase(role: Role?) = RegisterPushUseCase(push, tokens, FakeSessions(role))

    @Test
    fun staff_savesTokenAndSubscribesToStaffTopic() = runTest {
        useCase(Role.STAFF)()
        assertEquals(setOf("token-1"), tokens.saved)
        assertTrue(STAFF_TOPIC in push.subscribed)
    }

    @Test
    fun admin_subscribesToStaffTopic() = runTest {
        useCase(Role.ADMIN)()
        assertTrue(STAFF_TOPIC in push.subscribed)
    }

    @Test
    fun customer_savesTokenButDoesNotSubscribe() = runTest {
        push.subscribe(STAFF_TOPIC) // a previous staff session on this device
        useCase(Role.CUSTOMER)()
        assertEquals(setOf("token-1"), tokens.saved)
        assertTrue(push.subscribed.isEmpty())
    }

    @Test
    fun withoutSession_doesNothing() = runTest {
        val result = useCase(null)()
        assertTrue(result.isSuccess)
        assertTrue(tokens.saved.isEmpty())
        assertTrue(push.subscribed.isEmpty())
    }

    @Test
    fun withoutToken_doesNothing() = runTest {
        val noToken = RegisterPushUseCase(FakePushService(token = null), tokens, FakeSessions(Role.STAFF))
        assertTrue(noToken().isSuccess)
        assertTrue(tokens.saved.isEmpty())
    }

    @Test
    fun renewedToken_isTheOneSaved() = runTest {
        useCase(Role.CUSTOMER)("token-2")
        assertEquals(setOf("token-2"), tokens.saved)
    }

    @Test
    fun whenSavingFails_returnsFailureAndDoesNotSubscribe() = runTest {
        val failing = RegisterPushUseCase(push, FakePushTokenRepository(fails = true), FakeSessions(Role.STAFF))
        assertTrue(failing().isFailure)
        assertTrue(push.subscribed.isEmpty())
    }
}
