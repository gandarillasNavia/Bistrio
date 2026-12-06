package com.bistrio.app.push.domain.usecase

import com.bistrio.app.auth.domain.model.Role
import com.bistrio.app.auth.domain.model.Session
import com.bistrio.app.auth.domain.repository.SessionRepository
import com.bistrio.app.push.domain.repository.PushTokenRepository
import com.bistrio.app.push.domain.service.PushService

class FakePushService(private val token: String? = "token-1") : PushService {
    val subscribed = mutableSetOf<String>()
    var tokenDeleted = false
    override suspend fun getToken() = token
    override suspend fun subscribe(topic: String) { subscribed += topic }
    override suspend fun unsubscribe(topic: String) { subscribed -= topic }
    override suspend fun deleteToken() { tokenDeleted = true }
}

class FakePushTokenRepository(private val fails: Boolean = false) : PushTokenRepository {
    val saved = mutableSetOf<String>()
    override suspend fun addToken(token: String): Result<Unit> =
        if (fails) Result.failure(IllegalStateException("offline")) else Result.success(Unit).also { saved += token }
    override suspend fun removeToken(token: String): Result<Unit> =
        if (fails) Result.failure(IllegalStateException("offline")) else Result.success(Unit).also { saved -= token }
}

class FakeSessions(private var session: Session?) : SessionRepository {
    constructor(role: Role?) : this(role?.let { Session(it) })
    override suspend fun currentSession() = session
    override suspend fun clear() { session = null }
}
