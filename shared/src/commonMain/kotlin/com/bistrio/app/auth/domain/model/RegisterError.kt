package com.bistrio.app.auth.domain.model

enum class RegisterError {
    EMPTY_NAME, INVALID_PHONE, INVALID_EMAIL, WEAK_PASSWORD,
    PASSWORDS_DONT_MATCH, EMAIL_IN_USE, UNAVAILABLE
}

class RegisterException(val error: RegisterError) : Exception(error.name)
