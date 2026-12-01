package com.bistrio.app.menu.domain.model

import com.bistrio.app.core.domain.valueobject.Money
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PromotionTest {
    private val promotion = Promotion(discountPct = 20, from = 1_000, to = 2_000, active = true)

    private fun product(price: Long, promotion: Promotion?) = Product(
        id = "p1", name = "Café", description = "", categoryId = "c1", price = Money(price),
        available = true, stock = 0, thumbnailUrl = "", imageUrl = "", active = true, promotion = promotion
    )

    @Test
    fun status_dependsOnFlagAndDates() {
        assertEquals(PromotionStatus.SCHEDULED, promotion.statusAt(999))
        assertEquals(PromotionStatus.RUNNING, promotion.statusAt(1_000))
        assertEquals(PromotionStatus.RUNNING, promotion.statusAt(2_000))
        assertEquals(PromotionStatus.EXPIRED, promotion.statusAt(2_001))
        assertEquals(PromotionStatus.PAUSED, promotion.copy(active = false).statusAt(1_500))
    }

    @Test
    fun discountedPrice_roundsToNearestCent() {
        assertEquals(Money(1_000), Promotion.discounted(Money(1_250), 20))
        assertEquals(Money(849), Promotion.discounted(Money(999), 15))
        assertEquals(Money(100), Promotion.discounted(Money(1_000), 90))
    }

    @Test
    fun currentPrice_usesPromotionOnlyWhileRunning() {
        val item = product(1_250, promotion)
        assertEquals(Money(1_000), item.currentPrice(1_500))
        assertEquals(Money(1_250), item.currentPrice(500))
        assertEquals(Money(1_250), item.currentPrice(3_000))
        assertEquals(Money(1_250), product(1_250, promotion.copy(active = false)).currentPrice(1_500))
        assertEquals(Money(1_250), product(1_250, null).currentPrice(1_500))
    }

    @Test
    fun runningPromotion_isNullOutsideTheWindow() {
        assertNull(product(1_250, promotion).runningPromotion(3_000))
        assertEquals(promotion, product(1_250, promotion).runningPromotion(1_500))
    }
}
