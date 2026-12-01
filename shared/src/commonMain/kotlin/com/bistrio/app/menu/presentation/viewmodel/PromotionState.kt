package com.bistrio.app.menu.presentation.viewmodel

import com.bistrio.app.menu.domain.model.PromotionError

data class PromotionDialogState(
    val productId: String,
    val productName: String,
    val discountText: String,
    val fromText: String,
    val toText: String,
    val active: Boolean,
    val hasPromotion: Boolean,
    val errors: Set<PromotionError> = emptySet(),
    val saving: Boolean = false
)

data class PromotionState(
    val dialog: PromotionDialogState? = null
)
