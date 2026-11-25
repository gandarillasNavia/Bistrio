package com.bistrio.app.auth.domain.usecase

import com.bistrio.app.auth.domain.model.LoginError
import com.bistrio.app.auth.domain.model.LoginException
import com.bistrio.app.auth.domain.repository.AuthRepository

class SigInUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): Result<Unit> {
        if (email.isBlank() || password.isBlank()) {
            return Result.failure(LoginException(LoginError.CAMPOS_VACIOS))
        }
        return repository.signIn(email, password)
    }
}