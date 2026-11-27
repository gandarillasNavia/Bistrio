package com.bistrio.app.auth.domain.model

enum class LoginError { EMPTY_FIELDS, INVALID_CREDENTIALS, NO_ROLE, UNAVAILABLE }

class LoginException(val error: LoginError) : Exception(error.name)
