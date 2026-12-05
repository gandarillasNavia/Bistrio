package com.bistrio.app.menu.presentation.viewmodel

import com.bistrio.app.core.domain.image.PreparedImage
import com.bistrio.app.core.presentation.UiError
import com.bistrio.app.menu.domain.model.Category
import com.bistrio.app.menu.domain.model.ProductError

data class ProductFormState(
    val loading: Boolean = false,
    val loadError: UiError? = null,
    val name: String = "",
    val description: String = "",
    val priceText: String = "",
    val categoryId: String = "",
    val categories: List<Category> = emptyList(),
    val errors: Set<ProductError> = emptySet(),
    val saving: Boolean = false,
    val imageUrl: String = "",
    val newImage: PreparedImage? = null,
    val processingImage: Boolean = false,
    val imageError: ImageError? = null
)

enum class ImageError { INVALID, TOO_LARGE }
