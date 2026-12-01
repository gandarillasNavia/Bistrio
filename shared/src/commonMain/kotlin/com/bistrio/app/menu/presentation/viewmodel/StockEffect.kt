package com.bistrio.app.menu.presentation.viewmodel

import com.bistrio.app.core.presentation.UiError

sealed interface StockEffect {
    data class ShowError(val error: UiError) : StockEffect
}
