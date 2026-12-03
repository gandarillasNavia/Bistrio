package com.bistrio.app.order.presentation.viewmodel

import com.bistrio.app.menu.domain.model.Product

sealed interface CartEvent {
    data class OnAdd(val product: Product) : CartEvent
    data class OnIncrement(val productId: String) : CartEvent
    data class OnDecrement(val productId: String) : CartEvent
    data class OnRemove(val productId: String) : CartEvent
    data class OnNoteChange(val text: String) : CartEvent
    data object OnClear : CartEvent
    data object OnConfirm : CartEvent
}
