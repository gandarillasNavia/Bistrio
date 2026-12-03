package com.bistrio.app.order.domain.model

import com.bistrio.app.core.domain.valueobject.Money
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.domain.model.Promotion
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CartTest {
    private val now = 1_000L

    private fun product(id: String, cents: Long = 1_000) = Product(
        id = id, name = id, description = "", categoryId = "c", price = Money(cents),
        available = true, stock = 0, thumbnailUrl = "", imageUrl = "", active = true
    )

    @Test
    fun add_createsALine_andRepeatedAddsIncreaseTheQuantity() {
        val cart = Cart().add(product("a")).add(product("a")).add(product("b"))
        assertEquals(2, cart.quantityOf("a"))
        assertEquals(1, cart.quantityOf("b"))
        assertEquals(3, cart.itemCount)
        assertEquals(listOf("a", "b"), cart.lines.map { it.product.id })
    }

    @Test
    fun decrement_toZero_removesTheLine() {
        val cart = Cart().add(product("a")).decrement("a")
        assertTrue(cart.isEmpty)
    }

    @Test
    fun increment_stopsAtTheLineLimit() {
        var cart = Cart().add(product("a"))
        repeat(MAX_LINE_QUANTITY + 5) { cart = cart.increment("a") }
        assertEquals(MAX_LINE_QUANTITY, cart.quantityOf("a"))
    }

    @Test
    fun increment_stopsAtTheStock_whenTracked() {
        val tracked = product("a").copy(trackStock = true, stock = 2)
        val cart = Cart().add(tracked).increment("a").increment("a")
        assertEquals(2, cart.quantityOf("a"))
    }

    @Test
    fun soldOutProducts_cannotBeAdded() {
        assertTrue(Cart().add(product("a").copy(available = false)).isEmpty)
        assertTrue(Cart().add(product("b").copy(trackStock = true, stock = 0)).isEmpty)
    }

    @Test
    fun unknownProduct_leavesTheCartUntouched() {
        val cart = Cart().add(product("a"))
        assertEquals(cart, cart.increment("x").decrement("x").remove("x"))
    }

    @Test
    fun total_usesTheRunningPromotionPrice() {
        val promo = Promotion(discountPct = 50, from = 0, to = 2_000, active = true)
        val discounted = product("a", 1_000).copy(promotion = promo)
        val cart = Cart().add(discounted).add(discounted).add(product("b", 300))
        assertEquals(Money(1_300), cart.total(now))
    }

    @Test
    fun total_ignoresAnExpiredPromotion() {
        val promo = Promotion(discountPct = 50, from = 0, to = 500, active = true)
        assertEquals(Money(1_000), Cart().add(product("a", 1_000).copy(promotion = promo)).total(now))
    }

    @Test
    fun note_isTrimmedToTheLimit_andForgottenWhenTheCartEmpties() {
        val cart = Cart().add(product("a")).withNote("x".repeat(MAX_NOTE_LENGTH + 10))
        assertEquals(MAX_NOTE_LENGTH, cart.note.length)
        assertEquals(Cart(), cart.remove("a"))
    }

    @Test
    fun reconcile_refreshesPrices_dropsMissingAndSoldOut_andLowersToTheStock() {
        val cart = Cart().add(product("a")).add(product("b")).add(product("c"))
            .increment("c").increment("c").withNote("sin azúcar")
        val menu = listOf(
            product("a", 2_000),
            product("c").copy(trackStock = true, stock = 2),
            product("b").copy(available = false)
        )
        val result = cart.reconcile(menu)
        assertEquals(listOf("a", "c"), result.lines.map { it.product.id })
        assertEquals(Money(2_000), result.lines.first().product.price)
        assertEquals(2, result.quantityOf("c"))
        assertEquals("sin azúcar", result.note)
    }

    @Test
    fun reconcile_withNothingLeft_returnsAnEmptyCart() {
        assertEquals(Cart(), Cart().add(product("a")).withNote("x").reconcile(emptyList()))
    }
}
