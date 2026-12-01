package com.bistrio.app.menu.domain.model

fun List<MenuSection>.runningPromotions(now: Long): List<Product> =
    flatMap { it.products }
        .filter { it.available && it.runningPromotion(now) != null }
        .sortedWith(
            compareByDescending<Product> { it.runningPromotion(now)?.discountPct ?: 0 }
                .thenBy { it.name.lowercase() }
        )
