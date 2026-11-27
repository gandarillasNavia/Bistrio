package com.bistrio.app.auth.domain.model

import com.bistrio.app.core.domain.valueobject.Phone

data class CustomerRegistration(
    val name: String,
    val phone: Phone,
    val email: String,
    val password: String
)
