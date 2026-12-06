package com.bistrio.app.push.domain.repository

interface PushTokenRepository {
    suspend fun addToken(token: String): Result<Unit>
    suspend fun removeToken(token: String): Result<Unit>
}
