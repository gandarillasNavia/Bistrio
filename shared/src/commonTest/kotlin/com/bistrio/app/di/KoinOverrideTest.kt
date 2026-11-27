package com.bistrio.app.di

import com.bistrio.app.auth.domain.repository.AuthRepository
import com.bistrio.app.auth.domain.usecase.SignInUseCase
import kotlinx.coroutines.test.runTest
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertTrue

class KoinOverrideTest {
    @Test
    fun repositorioFalsoReemplazaAlReal() = runTest {
        val falso = object : AuthRepository {
            override suspend fun signIn(email: String, password: String) = Result.success(Unit)
        }
        val koin = koinApplication {
            modules(sharedModules() + module { single<AuthRepository> { falso } })
        }.koin
        assertTrue(koin.get<SignInUseCase>()("a@b.com", "123456").isSuccess)
    }
}
