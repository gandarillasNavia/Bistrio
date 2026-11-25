package com.bistrio.app.di

import com.bistrio.app.auth.data.repository.AuthRepositoryImpl
import com.bistrio.app.auth.domain.repository.AuthRepository
import org.koin.dsl.module

val dataModule = module {
    single<AuthRepository> { AuthRepositoryImpl() }
}