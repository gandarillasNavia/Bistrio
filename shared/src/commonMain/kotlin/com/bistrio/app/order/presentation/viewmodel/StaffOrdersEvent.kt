package com.bistrio.app.order.presentation.viewmodel

import com.bistrio.app.order.domain.model.Order

sealed interface StaffOrdersEvent {
    data object OnRetry : StaffOrdersEvent
    data class OnAdvance(val order: Order) : StaffOrdersEvent
}
