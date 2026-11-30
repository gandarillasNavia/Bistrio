package com.bistrio.app.menu.presentation.viewmodel

import com.bistrio.app.core.presentation.UiError

sealed interface ProductListEffect {
    data class NavigateToForm(val productId: String?) : ProductListEffect
    data class ShowError(val error: UiError) : ProductListEffect
}
