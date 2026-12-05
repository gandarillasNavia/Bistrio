package com.bistrio.app.menu.presentation.viewmodel

import com.bistrio.app.core.presentation.UiError

sealed interface ProductFormEffect {
    data object Saved : ProductFormEffect
    data object ImageUploadFailed : ProductFormEffect
    data class ShowError(val error: UiError) : ProductFormEffect
}
