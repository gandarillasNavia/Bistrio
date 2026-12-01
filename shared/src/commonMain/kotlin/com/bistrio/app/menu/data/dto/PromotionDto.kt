package com.bistrio.app.menu.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class PromotionDto(
    val discountPct: Int,
    val from: Long,
    val to: Long,
    val active: Boolean = true
)
