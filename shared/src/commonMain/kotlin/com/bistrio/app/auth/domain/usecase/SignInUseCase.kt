package com.bistrio.app.auth.domain.usecase

import com.bistrio.app.auth.domain.model.LoginError
import com.bistrio.app.auth.domain.model.LoginException
import com.bistrio.app.auth.domain.repository.AuthRepository

class SignInUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): Result<Unit> {
        if (email.isBlank() || password.isBlank()) {
            return Result.failure(LoginException(LoginError.EMPTY_FIELDS))
        }
        return repository.signIn(email, password)
    }
}
