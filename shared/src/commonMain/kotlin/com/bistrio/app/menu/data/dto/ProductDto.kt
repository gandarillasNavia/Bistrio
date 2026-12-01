package com.bistrio.app.menu.data.dto

import com.bistrio.app.core.data.dto.Auditable
import kotlinx.serialization.Serializable

@Serializable
data class ProductDto(
    val name: String,
    val priceCents: Long,
    val description: String = "",
    val categoryId: String = "",
    val available: Boolean = true,
    val stock: Int = 0,
    val trackStock: Boolean = false,
    val thumbnailUrl: String = "",
    val imageUrl: String = "",
    val active: Boolean = true,
    val promotion: PromotionDto? = null,
    override val createdAt: Long,
    override val createdBy: String,
    override val lastModifiedAt: Long,
    override val lastModifiedBy: String
) : Auditable
