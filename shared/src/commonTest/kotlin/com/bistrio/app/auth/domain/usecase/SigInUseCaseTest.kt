package com.bistrio.app.auth.domain.usecase

import com.bistrio.app.auth.domain.model.LoginError
import com.bistrio.app.auth.domain.model.LoginException
import com.bistrio.app.auth.domain.repository.AuthRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SigInUseCaseTest {
    private class FalsoAuthRepository(private val resultado: Result<Unit>) : AuthRepository {
        var llamadas = 0
        override suspend fun signIn(email: String, password: String): Result<Unit> {
            llamadas++
            return resultado
        }
    }

    @Test
    fun camposVacios_noLlamaAlRepositorio() = runTest {
        val repo = FalsoAuthRepository(Result.success(Unit))
        val r = SigInUseCase(repo)("  ", "")
        assertEquals(LoginError.CAMPOS_VACIOS, (r.exceptionOrNull() as LoginException).error)
        assertEquals(0, repo.llamadas)
    }

    @Test
    fun camposValidos_delegaEnElRepositorio() = runTest {
        val repo = FalsoAuthRepository(Result.success(Unit))
        assertTrue(SigInUseCase(repo)("a@b.com", "123456").isSuccess)
        assertEquals(1, repo.llamadas)
    }
}