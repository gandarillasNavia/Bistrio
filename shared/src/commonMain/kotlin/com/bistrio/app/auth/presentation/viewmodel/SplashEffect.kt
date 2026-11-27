package com.bistrio.app.auth.presentation.viewmodel

import com.bistrio.app.auth.domain.usecase.StartDestination

sealed interface SplashEffect {
    data class NavigateTo(val destination: StartDestination) : SplashEffect
}
