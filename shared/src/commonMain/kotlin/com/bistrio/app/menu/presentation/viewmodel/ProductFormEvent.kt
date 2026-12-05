package com.bistrio.app.menu.presentation.viewmodel

sealed interface ProductFormEvent {
    data class OnNameChange(val value: String) : ProductFormEvent
    data class OnDescriptionChange(val value: String) : ProductFormEvent
    data class OnPriceChange(val value: String) : ProductFormEvent
    data class OnCategoryChange(val categoryId: String) : ProductFormEvent
    data class OnImagePicked(val bytes: ByteArray) : ProductFormEvent
    data object OnSave : ProductFormEvent
    data object OnRetryLoad : ProductFormEvent
}
