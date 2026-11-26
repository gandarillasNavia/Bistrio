package com.bistrio.app.di

import com.bistrio.app.auth.data.repository.AuthRepositoryImpl
import com.bistrio.app.auth.data.repository.SessionRepositoryImpl
import com.bistrio.app.auth.domain.repository.AuthRepository
import com.bistrio.app.auth.domain.repository.SessionRepository
import org.koin.dsl.module

val dataModule = module {
    single<SessionRepository> { SessionRepositoryImpl() }
    single<AuthRepository> { AuthRepositoryImpl(get()) }
}