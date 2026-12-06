package com.bistrio.app.auth.domain.usecase

import com.bistrio.app.auth.domain.repository.SessionRepository
import com.bistrio.app.push.domain.usecase.UnregisterPushUseCase

class SignOutUseCase(
    private val sessionRepository: SessionRepository,
    private val unregisterPush: UnregisterPushUseCase
) {
    suspend operator fun invoke() {
        unregisterPush()
        sessionRepository.clear()
    }
}
