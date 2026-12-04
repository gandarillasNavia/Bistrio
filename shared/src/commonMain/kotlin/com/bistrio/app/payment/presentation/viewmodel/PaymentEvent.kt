package com.bistrio.app.payment.presentation.viewmodel

sealed interface PaymentEvent {
    data object OnRetry : PaymentEvent
    data object OnCancelOrder : PaymentEvent
    data object OnSaveQr : PaymentEvent
    data object OnShareQr : PaymentEvent
    data object OnVerifyPayment : PaymentEvent
}
