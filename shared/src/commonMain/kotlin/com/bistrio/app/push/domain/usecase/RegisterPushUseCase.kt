package com.bistrio.app.push.domain.usecase

import com.bistrio.app.auth.domain.model.Role
import com.bistrio.app.auth.domain.repository.SessionRepository
import com.bistrio.app.push.domain.repository.PushTokenRepository
import com.bistrio.app.push.domain.service.PushService
import com.bistrio.app.push.domain.service.STAFF_TOPIC

class RegisterPushUseCase(
    private val push: PushService,
    private val tokens: PushTokenRepository,
    private val sessions: SessionRepository
) {
    suspend operator fun invoke(newToken: String? = null): Result<Unit> = runCatching {
        val role = sessions.currentSession()?.role ?: return@runCatching
        val token = newToken ?: push.getToken() ?: return@runCatching
        tokens.addToken(token).getOrThrow()
        if (role == Role.STAFF || role == Role.ADMIN) {
            push.subscribe(STAFF_TOPIC)
        } else {
            push.unsubscribe(STAFF_TOPIC)
        }
    }
}
