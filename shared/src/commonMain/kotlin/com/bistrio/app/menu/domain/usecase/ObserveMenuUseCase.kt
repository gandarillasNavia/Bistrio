package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.menu.domain.model.Category
import com.bistrio.app.menu.domain.model.MenuSection
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.domain.repository.CategoryRepository
import com.bistrio.app.menu.domain.repository.MenuRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveMenuUseCase(
    private val categories: CategoryRepository,
    private val menu: MenuRepository
) {
    operator fun invoke(): Flow<List<MenuSection>> =
        combine(categories.observeCategories(), menu.observeAllProducts()) { categoryList, productList ->
            build(categoryList, productList.filter { it.active })
        }

    private fun build(categories: List<Category>, products: List<Product>): List<MenuSection> {
        val byCategory = products.groupBy { it.categoryId }
        val sections = categories.sortedBy { it.sortOrder }.mapNotNull { category ->
            byCategory[category.id]?.let { MenuSection(category, it.sortedBy { product -> product.name.lowercase() }) }
        }
        val knownIds = categories.map { it.id }.toSet()
        val uncategorized = products.filter { it.categoryId !in knownIds }
        return if (uncategorized.isEmpty()) {
            sections
        } else {
            sections + MenuSection(null, uncategorized.sortedBy { it.name.lowercase() })
        }
    }
}
