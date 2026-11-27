package com.bistrio.app.auth.presentation.viewmodel

sealed interface LoginEvent {
    data class OnEmailChange(val valor: String) : LoginEvent
    data class OnPasswordChange(val valor: String) : LoginEvent
    data object OnSigIn : LoginEvent
}
