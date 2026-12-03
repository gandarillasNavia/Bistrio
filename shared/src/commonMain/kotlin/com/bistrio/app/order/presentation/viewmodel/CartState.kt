package com.bistrio.app.order.presentation.viewmodel

import com.bistrio.app.order.domain.model.Cart

data class CartState(
    val cart: Cart = Cart(),
    val placing: Boolean = false
)
