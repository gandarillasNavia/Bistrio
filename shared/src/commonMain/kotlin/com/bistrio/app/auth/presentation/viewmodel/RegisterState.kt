package com.bistrio.app.auth.presentation.viewmodel

import com.bistrio.app.auth.domain.model.RegisterError

data class RegisterState(
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val password: String = "",
    val confirmation: String = "",
    val loading: Boolean = false,
    val error: RegisterError? = null
)
