package com.bistrio.app.menu.presentation.viewmodel

import com.bistrio.app.menu.domain.model.Product

sealed interface ProductListEvent {
    data object OnRetry : ProductListEvent
    data object OnAddClick : ProductListEvent
    data class OnEditClick(val product: Product) : ProductListEvent
    data class OnDeactivateClick(val product: Product) : ProductListEvent
    data object OnDeactivateConfirm : ProductListEvent
    data object OnDeactivateDismiss : ProductListEvent
    data class OnReactivateClick(val product: Product) : ProductListEvent
}
