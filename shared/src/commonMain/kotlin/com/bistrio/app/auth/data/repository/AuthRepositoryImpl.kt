package com.bistrio.app.auth.data.repository

import com.bistrio.app.auth.domain.model.LoginError
import com.bistrio.app.auth.domain.model.LoginException
import com.bistrio.app.auth.domain.model.Role
import com.bistrio.app.auth.domain.model.Session
import com.bistrio.app.auth.domain.repository.AuthRepository
import com.bistrio.app.auth.domain.repository.SessionRepository

class AuthRepositoryImpl(private val sessionRepository: SessionRepository) : AuthRepository {
    private val demoAccounts = mapOf("socio@demo.test" to Role.PARTNER, "admin@demo.test" to Role.ADMIN)

    override suspend fun signIn(email: String, password: String): Result<Unit> {
        val role = demoAccounts[email.lowercase()]
        if (role == null || password != "demo123") {
            return Result.failure(LoginException(LoginError.INVALID_CREDENTIALS))
        }
        sessionRepository.save(Session(role))
        return Result.success(Unit)
    }
}