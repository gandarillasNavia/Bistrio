package com.bistrio.app.payment.presentation.viewmodel

sealed interface PaymentEvent {
    data object OnRetry : PaymentEvent
    data object OnCancelOrder : PaymentEvent
}
