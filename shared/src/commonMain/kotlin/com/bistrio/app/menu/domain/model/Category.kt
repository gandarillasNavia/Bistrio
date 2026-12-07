package com.bistrio.app.menu.domain.model

data class Category(
    val id: String,
    val name: String,
    val sortOrder: Int,
    val iconKey: String = CategoryIconKey.OTHER
)
