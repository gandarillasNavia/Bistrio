package com.bistrio.app.menu.domain.model
enum class CategoryError { NAME_BLANK, NAME_TOO_LONG, NAME_DUPLICATE }

class CategoryException(val error: CategoryError) : Exception(error.name)

class CategoryInUseException(val productCount: Int) : Exception("Category has $productCount products")
