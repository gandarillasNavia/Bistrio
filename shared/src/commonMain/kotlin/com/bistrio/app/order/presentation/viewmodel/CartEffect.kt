package com.bistrio.app.order.presentation.viewmodel

import com.bistrio.app.core.presentation.UiError

sealed interface CartEffect {
    data class OrderPlaced(val orderId: String) : CartEffect
    data class ShowError(val error: UiError) : CartEffect
}
