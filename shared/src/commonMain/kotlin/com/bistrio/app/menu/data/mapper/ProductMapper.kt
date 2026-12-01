package com.bistrio.app.menu.data.mapper

import com.bistrio.app.core.domain.valueobject.Money
import com.bistrio.app.menu.data.dto.ProductDto
import com.bistrio.app.menu.data.dto.PromotionDto
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.domain.model.Promotion

fun ProductDto.toDomain(id: String) = Product(
    id = id,
    name = name,
    description = description,
    categoryId = categoryId,
    price = Money(priceCents),
    available = available,
    stock = stock,
    trackStock = trackStock,
    thumbnailUrl = thumbnailUrl,
    imageUrl = imageUrl,
    active = active,
    promotion = promotion?.let { Promotion(it.discountPct, it.from, it.to, it.active) }
)

fun Promotion.toDto() = PromotionDto(discountPct = discountPct, from = from, to = to, active = active)
