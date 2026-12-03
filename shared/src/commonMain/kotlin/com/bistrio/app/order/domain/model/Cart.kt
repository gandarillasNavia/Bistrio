package com.bistrio.app.order.domain.model

import com.bistrio.app.core.domain.valueobject.Money
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.domain.model.currentPrice
import com.bistrio.app.menu.domain.model.isSoldOut

const val MAX_LINE_QUANTITY = 20
const val MAX_NOTE_LENGTH = 200

data class CartLine(val product: Product, val quantity: Int)

val Product.maxOrderQuantity: Int
    get() = when {
        isSoldOut -> 0
        trackStock -> minOf(stock, MAX_LINE_QUANTITY)
        else -> MAX_LINE_QUANTITY
    }

data class Cart(val lines: List<CartLine> = emptyList(), val note: String = "") {
    val isEmpty: Boolean get() = lines.isEmpty()

    val itemCount: Int get() = lines.sumOf { it.quantity }

    fun quantityOf(productId: String): Int = lines.firstOrNull { it.product.id == productId }?.quantity ?: 0

    fun total(now: Long): Money =
        lines.fold(Money.ZERO) { sum, line -> sum + line.product.currentPrice(now) * line.quantity }

    fun add(product: Product): Cart = setQuantity(product, quantityOf(product.id) + 1)

    fun increment(productId: String): Cart = lineOf(productId)?.let { setQuantity(it.product, it.quantity + 1) } ?: this

    fun decrement(productId: String): Cart = lineOf(productId)?.let { setQuantity(it.product, it.quantity - 1) } ?: this

    fun remove(productId: String): Cart = rebuild(lines.filterNot { it.product.id == productId })

    fun withNote(text: String): Cart = copy(note = text.take(MAX_NOTE_LENGTH))

    fun reconcile(products: Collection<Product>): Cart {
        val byId = products.associateBy { it.id }
        val refreshed = lines.mapNotNull { line ->
            byId[line.product.id]?.let { fresh ->
                val quantity = minOf(line.quantity, fresh.maxOrderQuantity)
                if (quantity > 0) CartLine(fresh, quantity) else null
            }
        }
        return rebuild(refreshed)
    }

    private fun lineOf(productId: String): CartLine? = lines.firstOrNull { it.product.id == productId }

    private fun setQuantity(product: Product, requested: Int): Cart {
        val quantity = minOf(requested, product.maxOrderQuantity)
        val newLine = CartLine(product, quantity)
        return when {
            quantity <= 0 -> remove(product.id)
            lineOf(product.id) != null -> rebuild(lines.map { if (it.product.id == product.id) newLine else it })
            else -> rebuild(lines + newLine)
        }
    }

    private fun rebuild(newLines: List<CartLine>): Cart =
        if (newLines.isEmpty()) Cart() else copy(lines = newLines)
}
