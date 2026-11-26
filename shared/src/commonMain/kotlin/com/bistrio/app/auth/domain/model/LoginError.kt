package com.bistrio.app.auth.domain.model

enum class LoginError { EMPTY_FIELDS, INVALID_CREDENTIALS, UNAVAILABLE }

class LoginException(val error: LoginError) : Exception(error.name)