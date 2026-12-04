package com.bistrio.app.payment.presentation.viewmodel

import com.bistrio.app.core.domain.valueobject.Money
import com.bistrio.app.core.presentation.UiError
import com.bistrio.app.payment.domain.model.PaymentCharge
import com.bistrio.app.payment.domain.model.PaymentStatus

data class PaymentState(
    val loading: Boolean = true,
    val error: UiError? = null,
    val total: Money? = null,
    val charge: PaymentCharge? = null,
    val status: PaymentStatus = PaymentStatus.PENDING,
    val cancelling: Boolean = false,
    val verifying: Boolean = false
)
