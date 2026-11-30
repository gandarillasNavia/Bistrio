package com.bistrio.app.menu.presentation.viewmodel

import com.bistrio.app.core.presentation.UiError

sealed interface CategoryListEffect {
    data class ShowError(val error: UiError) : CategoryListEffect
    data class ShowInUse(val productCount: Int) : CategoryListEffect
}
