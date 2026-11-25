package com.bistrio.app.auth.presentation.viewmodel

sealed interface LoginEffect {
    data object LoginSuccess : LoginEffect
}