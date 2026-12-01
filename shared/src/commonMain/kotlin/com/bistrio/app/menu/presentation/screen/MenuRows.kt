package com.bistrio.app.menu.presentation.screen

import com.bistrio.app.menu.domain.model.Category
import com.bistrio.app.menu.domain.model.MenuSection
import com.bistrio.app.menu.domain.model.Product

internal sealed interface MenuRow {
    val key: String

    data class Promotions(val products: List<Product>) : MenuRow {
        override val key = "promotions"
    }

    data class Header(val sectionIndex: Int, val category: Category?) : MenuRow {
        override val key = "header-$sectionIndex"
    }

    data class Item(val product: Product) : MenuRow {
        override val key = "product-${product.id}"
    }
}

internal data class MenuLayout(
    val rows: List<MenuRow>,
    val headerIndexes: List<Int>,
    val sectionStartByProduct: Map<String, Int>
)

internal fun menuLayout(sections: List<MenuSection>, promotions: List<Product>): MenuLayout {
    val rows = mutableListOf<MenuRow>()
    val headerIndexes = mutableListOf<Int>()
    val sectionStartByProduct = mutableMapOf<String, Int>()
    if (promotions.isNotEmpty()) rows += MenuRow.Promotions(promotions)
    sections.forEachIndexed { sectionIndex, section ->
        headerIndexes += rows.size
        section.products.forEach { sectionStartByProduct[it.id] = rows.size }
        rows += MenuRow.Header(sectionIndex, section.category)
        section.products.forEach { rows += MenuRow.Item(it) }
    }
    return MenuLayout(rows, headerIndexes, sectionStartByProduct)
}
