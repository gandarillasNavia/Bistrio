package com.bistrio.app.auth.domain.model

enum class Role { CUSTOMER, PARTNER, ADMIN }

data class Session(val role: Role)