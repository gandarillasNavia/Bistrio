package com.bistrio.app.menu.data.dto

import com.bistrio.app.core.data.dto.Auditable
import kotlinx.serialization.Serializable

@Serializable
data class CategoryDto(
    val name: String,
    val sortOrder: Int = 0,
    val iconKey: String = "other",
    override val createdAt: Long,
    override val createdBy: String,
    override val lastModifiedAt: Long,
    override val lastModifiedBy: String
) : Auditable
