package com.bistrio.app.auth.data.mapper

import com.bistrio.app.auth.data.dto.UserDto
import com.bistrio.app.auth.domain.model.Role

fun UserDto.toRole(): Role? = when (role) {
    "CUSTOMER" -> Role.CUSTOMER
    "STAFF" -> Role.STAFF
    "ADMIN" -> Role.ADMIN
    else -> null
}
