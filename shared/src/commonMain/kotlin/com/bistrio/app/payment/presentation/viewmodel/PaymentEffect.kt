package com.bistrio.app.payment.presentation.viewmodel

import com.bistrio.app.core.presentation.UiError

sealed interface PaymentEffect {
    data class ShowError(val error: UiError) : PaymentEffect
}
