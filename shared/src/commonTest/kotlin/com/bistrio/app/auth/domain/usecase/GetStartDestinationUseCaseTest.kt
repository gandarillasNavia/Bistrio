package com.bistrio.app.auth.domain.usecase

import com.bistrio.app.auth.domain.model.Role
import com.bistrio.app.auth.domain.model.Session
import com.bistrio.app.auth.domain.repository.SessionRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class GetStartDestinationUseCaseTest {
    private class FakeSessionRepository(private var session: Session?) : SessionRepository {
        override fun currentSession() = session
        override fun save(session: Session) { this.session = session }
        override fun clear() { session = null }
    }

    private fun destination(session: Session?) = GetStartDestinationUseCase(FakeSessionRepository(session))()

    @Test
    fun withoutSession_goesToLogin() = assertEquals(StartDestination.LOGIN, destination(null))

    @Test
    fun eachRole_goesToItsHome() {
        assertEquals(StartDestination.CUSTOMER, destination(Session(Role.CUSTOMER)))
        assertEquals(StartDestination.PARTNER, destination(Session(Role.PARTNER)))
        assertEquals(StartDestination.ADMIN, destination(Session(Role.ADMIN)))
    }
}