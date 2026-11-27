package com.bistrio.app.di

import com.bistrio.app.auth.presentation.viewmodel.LoginViewModel
import com.bistrio.app.auth.presentation.viewmodel.RegisterViewModel
import com.bistrio.app.auth.presentation.viewmodel.SplashViewModel
import com.bistrio.app.config.presentation.viewmodel.AppUpdateViewModel
import com.bistrio.app.core.presentation.viewmodel.ConnectivityViewModel
import com.bistrio.app.home.presentation.viewmodel.HomeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val presentationModule = module {
    viewModel { LoginViewModel(get()) }
    viewModel { SplashViewModel(get()) }
    viewModel { HomeViewModel(get()) }
    viewModel { RegisterViewModel(get()) }
    viewModel { AppUpdateViewModel(get()) }
    viewModel { ConnectivityViewModel(get()) }
}
