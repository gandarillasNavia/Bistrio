package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.menu.domain.model.Category
import kotlin.test.Test
import kotlin.test.assertEquals

class CategoryOrderTest {
    private val list = listOf(Category("a", "A", 0), Category("b", "B", 1), Category("c", "C", 2))

    @Test fun moveDown_swapsWithTheNext() =
        assertEquals(listOf("b", "a", "c"), CategoryOrder.moved(list, "a", 1).map { it.id })

    @Test fun moveUp_swapsWithThePrevious() =
        assertEquals(listOf("a", "c", "b"), CategoryOrder.moved(list, "c", -1).map { it.id })

    @Test fun firstCannotMoveUp() = assertEquals(list, CategoryOrder.moved(list, "a", -1))

    @Test fun lastCannotMoveDown() = assertEquals(list, CategoryOrder.moved(list, "c", 1))

    @Test fun unknownIdChangesNothing() = assertEquals(list, CategoryOrder.moved(list, "x", 1))
}
