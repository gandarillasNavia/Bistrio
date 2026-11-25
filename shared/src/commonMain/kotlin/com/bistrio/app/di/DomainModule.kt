package com.bistrio.app.di

import com.bistrio.app.auth.domain.usecase.SigInUseCase
import org.koin.dsl.module

val domainModule = module {
    factory { SigInUseCase(get()) }
}