package com.bistrio.app.menu.presentation.viewmodel

data class StockDialogState(
    val productId: String,
    val productName: String,
    val quantityText: String,
    val invalid: Boolean = false,
    val saving: Boolean = false
)

data class StockState(
    val dialog: StockDialogState? = null,
    val updatingIds: Set<String> = emptySet()
)
