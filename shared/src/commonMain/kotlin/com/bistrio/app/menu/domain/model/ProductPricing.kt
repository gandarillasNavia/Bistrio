package com.bistrio.app.menu.domain.model

import com.bistrio.app.core.domain.valueobject.Money

fun Product.runningPromotion(now: Long): Promotion? =
    promotion?.takeIf { it.statusAt(now) == PromotionStatus.RUNNING }

fun Product.currentPrice(now: Long): Money =
    runningPromotion(now)?.let { Promotion.discounted(price, it.discountPct) } ?: price
