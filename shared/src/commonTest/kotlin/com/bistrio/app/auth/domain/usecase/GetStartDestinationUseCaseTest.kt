package com.bistrio.app.auth.domain.usecase

import com.bistrio.app.auth.domain.model.Role
import com.bistrio.app.auth.domain.model.Session
import com.bistrio.app.auth.domain.repository.SessionRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class GetStartDestinationUseCaseTest {
    private class FakeSessionRepository(private var session: Session?) : SessionRepository {
        override suspend fun currentSession() = session
        override suspend fun clear() { session = null }
    }

    private suspend fun destination(session: Session?) =
        GetStartDestinationUseCase(FakeSessionRepository(session))()

    @Test
    fun withoutSession_goesToLogin() = runTest { assertEquals(StartDestination.LOGIN, destination(null)) }

    @Test
    fun eachRole_goesToItsHome() = runTest {
        assertEquals(StartDestination.CUSTOMER, destination(Session(Role.CUSTOMER)))
        assertEquals(StartDestination.STAFF, destination(Session(Role.STAFF)))
        assertEquals(StartDestination.ADMIN, destination(Session(Role.ADMIN)))
    }
}
