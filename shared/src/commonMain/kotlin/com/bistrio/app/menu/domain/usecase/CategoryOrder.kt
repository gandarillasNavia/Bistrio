package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.menu.domain.model.Category

object CategoryOrder {
    fun moved(list: List<Category>, id: String, delta: Int): List<Category> {
        val from = list.indexOfFirst { it.id == id }
        val to = from + delta
        if (from < 0 || to !in list.indices) return list
        return list.toMutableList().apply { add(to, removeAt(from)) }
    }
}
