package com.bistrio.app.auth.domain.model

enum class Role { CUSTOMER, STAFF, ADMIN }

data class Session(val role: Role)
