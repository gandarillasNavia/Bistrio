package com.bistrio.app.auth.data.repository

import com.bistrio.app.auth.domain.model.Session
import com.bistrio.app.auth.domain.repository.SessionRepository

class SessionRepositoryImpl : SessionRepository {
    private var session: Session? = null
    override fun currentSession() = session
    override fun save(session: Session) { this.session = session }
    override fun clear() { session = null }
}