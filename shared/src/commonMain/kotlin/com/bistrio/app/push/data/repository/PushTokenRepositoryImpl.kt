package com.bistrio.app.push.data.repository

import com.bistrio.app.auth.data.datasource.remote.AuthRemoteDataSource
import com.bistrio.app.core.data.suspendResult
import com.bistrio.app.core.domain.time.currentTimeMillis
import com.bistrio.app.push.data.datasource.PushTokenRemoteDataSource
import com.bistrio.app.push.domain.repository.PushTokenRepository

class PushTokenRepositoryImpl(
    private val remote: PushTokenRemoteDataSource,
    private val auth: AuthRemoteDataSource
) : PushTokenRepository {
    override suspend fun addToken(token: String): Result<Unit> = suspendResult {
        remote.add(requireUid(), token, currentTimeMillis())
    }

    override suspend fun removeToken(token: String): Result<Unit> = suspendResult {
        remote.remove(requireUid(), token, currentTimeMillis())
    }

    private fun requireUid() = auth.currentUid() ?: error("A signed-in user is required to save a push token")
}
