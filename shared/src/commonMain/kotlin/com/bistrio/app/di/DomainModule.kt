package com.bistrio.app.di

import com.bistrio.app.auth.domain.usecase.GetStartDestinationUseCase
import com.bistrio.app.auth.domain.usecase.RegisterCustomerUseCase
import com.bistrio.app.auth.domain.usecase.SignInUseCase
import com.bistrio.app.auth.domain.usecase.SignOutUseCase
import com.bistrio.app.config.domain.usecase.CheckAppUpdateUseCase
import org.koin.dsl.module

val domainModule = module {
    factory { SignInUseCase(get()) }
    factory { GetStartDestinationUseCase(get()) }
    factory { SignOutUseCase(get()) }
    factory { RegisterCustomerUseCase(get()) }
    factory { CheckAppUpdateUseCase(get()) }
}
