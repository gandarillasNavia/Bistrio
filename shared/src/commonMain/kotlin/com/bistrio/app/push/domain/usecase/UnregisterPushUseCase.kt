package com.bistrio.app.push.domain.usecase

import com.bistrio.app.push.domain.repository.PushTokenRepository
import com.bistrio.app.push.domain.service.PushService
import com.bistrio.app.push.domain.service.STAFF_TOPIC

class UnregisterPushUseCase(
    private val push: PushService,
    private val tokens: PushTokenRepository
) {
    suspend operator fun invoke(): Result<Unit> = runCatching {
        val token = push.getToken() ?: return@runCatching
        tokens.removeToken(token).getOrThrow()
        push.unsubscribe(STAFF_TOPIC)
        push.deleteToken()
    }
}
