package com.bistrio.app.menu.domain.model

import com.bistrio.app.core.domain.valueobject.Money

data class ProductDraft(
    val id: String?,
    val name: String,
    val description: String,
    val categoryId: String,
    val price: Money,
)
