package com.bistrio.app.menu.presentation.viewmodel

sealed interface AvailabilityEvent {
    data object OnRetry : AvailabilityEvent
    data class OnToggle(val productId: String, val available: Boolean) : AvailabilityEvent
}
