package com.bistrio.app.menu.presentation.viewmodel

import com.bistrio.app.menu.domain.model.Product

sealed interface PromotionEvent {
    data class OnOpen(val product: Product) : PromotionEvent
    data class OnDiscountChange(val value: String) : PromotionEvent
    data class OnFromChange(val value: String) : PromotionEvent
    data class OnToChange(val value: String) : PromotionEvent
    data class OnActiveChange(val value: Boolean) : PromotionEvent
    data object OnSave : PromotionEvent
    data object OnRemove : PromotionEvent
    data object OnDismiss : PromotionEvent
}
