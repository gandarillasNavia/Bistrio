package com.bistrio.app.auth.domain.repository

interface AuthRepository {
    suspend fun signIn(email: String, password: String): Result<Unit>
}
