package com.bistrio.app.auth.presentation.viewmodel

import com.bistrio.app.auth.domain.model.LoginError

data class LoginState(
    val email: String = "",
    val password: String = "",
    val cargando: Boolean = false,
    val error: LoginError? = null
)
