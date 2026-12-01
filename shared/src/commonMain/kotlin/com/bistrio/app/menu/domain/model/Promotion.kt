package com.bistrio.app.menu.domain.model

import com.bistrio.app.core.domain.valueobject.Money

enum class PromotionStatus { RUNNING, PAUSED, SCHEDULED, EXPIRED }

data class Promotion(
    val discountPct: Int,
    val from: Long,
    val to: Long,
    val active: Boolean
) {
    fun statusAt(now: Long): PromotionStatus = when {
        !active -> PromotionStatus.PAUSED
        now < from -> PromotionStatus.SCHEDULED
        now > to -> PromotionStatus.EXPIRED
        else -> PromotionStatus.RUNNING
    }

    companion object {
        const val MIN_DISCOUNT = 1
        const val MAX_DISCOUNT = 90
        private const val HALF = 50
        private const val FULL = 100

        fun discounted(price: Money, discountPct: Int): Money =
            Money((price.cents * (FULL - discountPct) + HALF) / FULL)
    }
}

data class PromotionInput(
    val discountText: String,
    val fromText: String,
    val toText: String,
    val active: Boolean
)

enum class PromotionError { DISCOUNT_INVALID, FROM_INVALID, TO_INVALID, RANGE_INVALID }

class PromotionException(val errors: Set<PromotionError>) : Exception(errors.joinToString())
