package com.bistrio.app.auth.data.repository

import com.bistrio.app.auth.domain.model.LoginError
import com.bistrio.app.auth.domain.model.LoginException
import com.bistrio.app.auth.domain.repository.AuthRepository

class AuthRepositoryImpl : AuthRepository {
    override suspend fun signIn(email: String, password: String): Result<Unit> =
        Result.failure(LoginException(LoginError.NO_DISPONIBLE))
}