package com.bistrio.app.auth.data.dto

import com.bistrio.app.core.data.dto.Auditable
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val name: String,
    val role: String,
    val active: Boolean,
    val phone: String? = null,
    override val createdAt: Long,
    override val createdBy: String,
    override val lastModifiedAt: Long,
    override val lastModifiedBy: String
) : Auditable
