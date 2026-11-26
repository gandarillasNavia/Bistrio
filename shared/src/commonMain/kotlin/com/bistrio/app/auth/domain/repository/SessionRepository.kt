package com.bistrio.app.auth.domain.repository

import com.bistrio.app.auth.domain.model.Session

interface SessionRepository {
    fun currentSession(): Session?
    fun save(session: Session)
    fun clear()
}