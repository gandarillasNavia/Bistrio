package com.bistrio.app.menu.domain.model

object CategoryIconKey {
    const val OTHER = "other"
    const val LATTE = "latte"
    const val COFFEE = "coffee"
    const val PASTRY = "pastry"
    const val TEA = "tea"
    const val FRAPPE = "frappe"
    const val SMOOTHIES = "smoothies"
    const val CONFECTIONERY = "confectionery"

    val ALL: List<String> = listOf(LATTE, COFFEE, PASTRY, TEA, FRAPPE, SMOOTHIES, CONFECTIONERY, OTHER)

    fun normalize(key: String?): String = key?.takeIf { it in ALL } ?: OTHER
}
