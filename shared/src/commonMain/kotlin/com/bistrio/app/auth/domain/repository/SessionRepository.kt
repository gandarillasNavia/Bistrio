package com.bistrio.app.auth.domain.repository

import com.bistrio.app.auth.domain.model.Session

interface SessionRepository {
    suspend fun currentSession(): Session?
    suspend fun clear()
}
