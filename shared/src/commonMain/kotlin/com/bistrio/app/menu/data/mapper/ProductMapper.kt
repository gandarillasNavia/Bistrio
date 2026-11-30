package com.bistrio.app.menu.data.mapper

import com.bistrio.app.core.domain.valueobject.Money
import com.bistrio.app.menu.data.dto.ProductDto
import com.bistrio.app.menu.domain.model.Product

fun ProductDto.toDomain(id: String) = Product(
    id = id,
    name = name,
    description = description,
    categoryId = categoryId,
    price = Money(priceCents),
    available = available,
    stock = stock,
    thumbnailUrl = thumbnailUrl,
    imageUrl = imageUrl,
    active = active
)
