package com.bistrio.app.auth.presentation.viewmodel

sealed interface RegisterEffect {
    data object Registered : RegisterEffect
}
