package com.bistrio.app.menu.domain.model

import com.bistrio.app.core.domain.valueobject.Money
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ProductStockTest {
    private fun product(available: Boolean = true, trackStock: Boolean = false, stock: Int = 0) = Product(
        id = "p1", name = "Café", description = "", categoryId = "c1", price = Money(1_000),
        available = available, stock = stock, thumbnailUrl = "", imageUrl = "", active = true,
        trackStock = trackStock
    )

    @Test
    fun withoutTracking_theQuantityIsIgnored() {
        assertFalse(product(trackStock = false, stock = 0).isSoldOut)
    }

    @Test
    fun withTracking_zeroQuantityIsSoldOut() {
        assertTrue(product(trackStock = true, stock = 0).isSoldOut)
        assertFalse(product(trackStock = true, stock = 1).isSoldOut)
    }

    @Test
    fun markedUnavailable_isSoldOutWhateverTheQuantity() {
        assertTrue(product(available = false, trackStock = true, stock = 10).isSoldOut)
        assertTrue(product(available = false).isSoldOut)
    }

    @Test
    fun soldOutByQuantity_leavesThePromotionCarousel() {
        val promotion = Promotion(discountPct = 10, from = 0, to = 10, active = true)
        val section = { stock: Int ->
            MenuSection(null, listOf(product(trackStock = true, stock = stock).copy(promotion = promotion)))
        }
        assertEquals(1, listOf(section(3)).runningPromotions(5).size)
        assertEquals(0, listOf(section(0)).runningPromotions(5).size)
    }
}
