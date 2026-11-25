package com.bistrio.app.di

import com.bistrio.app.auth.domain.repository.AuthRepository
import com.bistrio.app.auth.domain.usecase.SigInUseCase
import kotlinx.coroutines.test.runTest
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertTrue

class SustitucionKoinTest {
    @Test
    fun repositorioFalsoReemplazaAlReal() = runTest {
        val falso = object : AuthRepository {
            override suspend fun signIn(email: String, password: String) = Result.success(Unit)
        }
        val koin = koinApplication {
            modules(sharedModules() + module { single<AuthRepository> { falso } })
        }.koin
        assertTrue(koin.get<SigInUseCase>()("a@b.com", "123456").isSuccess)
    }
}