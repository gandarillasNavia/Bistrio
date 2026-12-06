package com.bistrio.app.navigation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PendingOrderLink {
    private val pending = MutableStateFlow<String?>(null)
    val orderId: StateFlow<String?> = pending

    fun open(orderId: String) {
        pending.value = orderId
    }

    fun consume() {
        pending.value = null
    }
}
