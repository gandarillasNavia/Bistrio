package com.bistrio.app.menu.domain.model

import com.bistrio.app.core.domain.valueobject.Money
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MenuPromotionsTest {
    private val now = 1_500L

    private fun product(
        id: String,
        discount: Int? = null,
        available: Boolean = true,
        from: Long = 1_000,
        to: Long = 2_000,
        active: Boolean = true
    ) = Product(
        id = id, name = id, description = "", categoryId = "c1", price = Money(1_000),
        available = available, stock = 0, thumbnailUrl = "", imageUrl = "", active = true,
        promotion = discount?.let { Promotion(it, from, to, active) }
    )

    private fun section(vararg products: Product) = MenuSection(Category("c1", "Café", 1), products.toList())

    @Test
    fun onlyRunningAvailablePromotions_areListed() {
        val sections = listOf(
            section(
                product("running", discount = 10),
                product("noPromotion"),
                product("soldOut", discount = 10, available = false),
                product("paused", discount = 10, active = false),
                product("expired", discount = 10, to = 1_200),
                product("scheduled", discount = 10, from = 1_800)
            )
        )
        assertEquals(listOf("running"), sections.runningPromotions(now).map { it.id })
    }

    @Test
    fun biggestDiscountFirst_thenByName() {
        val sections = listOf(
            section(product("b", discount = 20), product("a", discount = 20), product("c", discount = 30)),
            MenuSection(null, listOf(product("d", discount = 5)))
        )
        assertEquals(listOf("c", "a", "b", "d"), sections.runningPromotions(now).map { it.id })
    }

    @Test
    fun noPromotions_giveEmptyList() {
        assertTrue(listOf(section(product("a"))).runningPromotions(now).isEmpty())
        assertTrue(emptyList<MenuSection>().runningPromotions(now).isEmpty())
    }

    @Test
    fun promotionLeavesTheCarouselWhenItExpires() {
        val sections = listOf(section(product("a", discount = 10)))
        assertEquals(1, sections.runningPromotions(2_000).size)
        assertTrue(sections.runningPromotions(2_001).isEmpty())
    }
}
