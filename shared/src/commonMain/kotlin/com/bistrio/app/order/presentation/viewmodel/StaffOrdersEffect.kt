package com.bistrio.app.order.presentation.viewmodel

import com.bistrio.app.core.presentation.UiError

sealed interface StaffOrdersEffect {
    data class ShowError(val error: UiError) : StaffOrdersEffect
    data object OrderAlreadyChanged : StaffOrdersEffect
}
