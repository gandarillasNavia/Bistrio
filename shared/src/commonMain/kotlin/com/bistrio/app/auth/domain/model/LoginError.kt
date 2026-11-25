package com.bistrio.app.auth.domain.model

enum class LoginError { CAMPOS_VACIOS, CREDENCIALES_INVALIDAS, NO_DISPONIBLE }

class LoginException(val error: LoginError) : Exception(error.name)