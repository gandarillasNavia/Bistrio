package com.bistrio.app.menu.domain.model

const val MAX_STOCK = 9_999

val Product.isSoldOut: Boolean get() = !available || (trackStock && stock <= 0)

class InvalidStockException : Exception("Stock must be a whole number between 0 and $MAX_STOCK")

class InsufficientStockException(val productId: String) : Exception("Not enough stock for product $productId")
