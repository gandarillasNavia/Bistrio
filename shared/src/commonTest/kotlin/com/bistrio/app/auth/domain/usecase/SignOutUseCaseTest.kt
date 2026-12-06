package com.bistrio.app.auth.domain.usecase

import com.bistrio.app.auth.domain.model.Role
import com.bistrio.app.push.domain.usecase.FakePushService
import com.bistrio.app.push.domain.usecase.FakePushTokenRepository
import com.bistrio.app.push.domain.usecase.FakeSessions
import com.bistrio.app.push.domain.usecase.UnregisterPushUseCase
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SignOutUseCaseTest {
    @Test
    fun clearsSessionAndUnregistersTheDevice() = runTest {
        val sessions = FakeSessions(Role.CUSTOMER)
        val push = FakePushService()
        SignOutUseCase(sessions, UnregisterPushUseCase(push, FakePushTokenRepository()))()
        assertNull(sessions.currentSession())
        assertTrue(push.tokenDeleted)
    }

    @Test
    fun signsOutEvenIfUnregisteringFails() = runTest {
        val sessions = FakeSessions(Role.STAFF)
        SignOutUseCase(sessions, UnregisterPushUseCase(FakePushService(), FakePushTokenRepository(fails = true)))()
        assertNull(sessions.currentSession())
    }
}
