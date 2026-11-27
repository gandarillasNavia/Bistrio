package com.bistrio.app.auth.domain.usecase

import com.bistrio.app.auth.domain.repository.SessionRepository

class SignOutUseCase(private val sessionRepository: SessionRepository) {
    suspend operator fun invoke() = sessionRepository.clear()
}
