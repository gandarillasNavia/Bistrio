package com.bistrio.app.menu.presentation.viewmodel

import com.bistrio.app.core.presentation.ViewState
import com.bistrio.app.menu.domain.model.Product

data class ProductListState(
    val products: ViewState<List<Product>> = ViewState.Loading,
    val categoryNames: Map<String, String> = emptyMap(),
    val pendingDeactivation: Product? = null
)
