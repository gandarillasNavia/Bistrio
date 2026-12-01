package com.bistrio.app.menu.presentation.screen

import com.bistrio.app.core.domain.valueobject.Money
import com.bistrio.app.menu.domain.model.Category
import com.bistrio.app.menu.domain.model.MenuSection
import com.bistrio.app.menu.domain.model.Product
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class MenuLayoutTest {
    private fun product(id: String) = Product(
        id = id, name = id, description = "", categoryId = "c", price = Money(100),
        available = true, stock = 0, thumbnailUrl = "", imageUrl = "", active = true
    )

    private val sections = listOf(
        MenuSection(Category("c1", "Café", 1), listOf(product("a"), product("b"))),
        MenuSection(null, listOf(product("c")))
    )

    @Test
    fun withoutPromotions_startsWithTheFirstHeader() {
        val layout = menuLayout(sections, emptyList())
        assertEquals(listOf(0, 3), layout.headerIndexes)
        assertEquals(5, layout.rows.size)
        assertIs<MenuRow.Header>(layout.rows[0])
        assertEquals(mapOf("a" to 0, "b" to 0, "c" to 3), layout.sectionStartByProduct)
    }

    @Test
    fun withPromotions_theCarouselIsTheFirstRowAndShiftsEverythingByOne() {
        val layout = menuLayout(sections, listOf(product("a")))
        assertIs<MenuRow.Promotions>(layout.rows[0])
        assertEquals(listOf(1, 4), layout.headerIndexes)
        assertEquals(1, layout.sectionStartByProduct["a"])
        assertEquals(4, layout.sectionStartByProduct["c"])
    }

    @Test
    fun rowKeys_areUnique() {
        val keys = menuLayout(sections, listOf(product("a"))).rows.map { it.key }
        assertEquals(keys.size, keys.toSet().size)
    }

    @Test
    fun noSections_giveNoRows() {
        val layout = menuLayout(emptyList(), emptyList())
        assertEquals(0, layout.rows.size)
        assertEquals(0, layout.headerIndexes.size)
    }
}
