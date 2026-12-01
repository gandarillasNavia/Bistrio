package com.bistrio.app.menu.domain.model

import com.bistrio.app.core.domain.valueobject.Money

data class Product(
    val id: String,
    val name: String,
    val description: String,
    val categoryId: String,
    val price: Money,
    val available: Boolean,
    val stock: Int,
    val thumbnailUrl: String,
    val imageUrl: String,
    val active: Boolean,
    val promotion: Promotion? = null,
    val trackStock: Boolean = false
)
