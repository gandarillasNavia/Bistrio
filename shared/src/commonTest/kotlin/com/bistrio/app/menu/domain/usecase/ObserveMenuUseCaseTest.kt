package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.menu.domain.model.Category
import com.bistrio.app.menu.domain.model.Product
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ObserveMenuUseCaseTest {
    private val coffee = Category("c1", "Café", 0)
    private val food = Category("c2", "Comida", 1)

    private fun menu(categories: List<Category>, products: List<Product>) =
        ObserveMenuUseCase(FakeCategoryRepository(categories), FakeMenuRepository(products))

    @Test
    fun sectionsFollowTheCategoryOrder_notTheInputOrder() = runTest {
        val result = menu(listOf(food, coffee), listOf(product("a", "c1"), product("b", "c2"))).invoke().first()
        assertEquals(listOf("c1", "c2"), result.map { it.category?.id })
    }

    @Test
    fun inactiveProducts_areHidden_andEmptyCategoriesOmitted() = runTest {
        val products = listOf(product("a", "c1").copy(active = false), product("b", "c2"))
        val result = menu(listOf(coffee, food), products).invoke().first()
        assertEquals(listOf("c2"), result.map { it.category?.id })
    }

    @Test
    fun unavailableProducts_stayInTheMenu() = runTest {
        val result = menu(listOf(coffee), listOf(product("a", "c1").copy(available = false))).invoke().first()
        assertEquals(1, result.single().products.size)
    }

    @Test
    fun productsWithoutValidCategory_goToALastSectionWithoutCategory() = runTest {
        val products = listOf(product("a", "c1"), product("b", ""), product("c", "deleted"))
        val result = menu(listOf(coffee), products).invoke().first()
        assertEquals(2, result.size)
        assertNull(result.last().category)
        assertEquals(listOf("b", "c"), result.last().products.map { it.id })
    }

    @Test
    fun productsInsideASection_areSortedByName() = runTest {
        val result = menu(listOf(coffee), listOf(product("zeta", "c1"), product("Alfa", "c1"))).invoke().first()
        assertEquals(listOf("Alfa", "zeta"), result.single().products.map { it.id })
    }

    @Test
    fun noProducts_givesAnEmptyMenu() = runTest {
        assertEquals(emptyList(), menu(listOf(coffee), emptyList()).invoke().first())
    }
}
