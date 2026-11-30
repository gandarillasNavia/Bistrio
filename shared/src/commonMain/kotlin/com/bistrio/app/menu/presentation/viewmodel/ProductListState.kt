package com.bistrio.app.menu.presentation.viewmodel

import com.bistrio.app.core.presentation.ViewState
import com.bistrio.app.menu.domain.model.Product

data class ProductListState(
    val products: ViewState<List<Product>> = ViewState.Loading,
    val pendingDeactivation: Product? = null
)
