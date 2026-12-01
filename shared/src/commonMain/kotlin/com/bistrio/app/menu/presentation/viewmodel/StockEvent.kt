package com.bistrio.app.menu.presentation.viewmodel

import com.bistrio.app.menu.domain.model.Product

sealed interface StockEvent {
    data class OnTrackChange(val product: Product, val track: Boolean) : StockEvent
    data class OnOpen(val product: Product) : StockEvent
    data class OnQuantityChange(val value: String) : StockEvent
    data object OnSave : StockEvent
    data object OnDismiss : StockEvent
}
