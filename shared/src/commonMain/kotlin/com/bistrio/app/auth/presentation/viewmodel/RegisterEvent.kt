package com.bistrio.app.auth.presentation.viewmodel

sealed interface RegisterEvent {
    data class OnNameChange(val value: String) : RegisterEvent
    data class OnPhoneChange(val value: String) : RegisterEvent
    data class OnEmailChange(val value: String) : RegisterEvent
    data class OnPasswordChange(val value: String) : RegisterEvent
    data class OnConfirmationChange(val value: String) : RegisterEvent
    data object OnSubmit : RegisterEvent
}
