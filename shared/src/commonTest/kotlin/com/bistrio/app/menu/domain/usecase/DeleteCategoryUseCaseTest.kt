package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.menu.domain.model.Category
import com.bistrio.app.menu.domain.model.CategoryInUseException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DeleteCategoryUseCaseTest {
    private val categories = listOf(Category("c1", "Café", 0), Category("c2", "Comida", 1))

    private fun useCase(repo: FakeCategoryRepository, menu: FakeMenuRepository) =
        DeleteCategoryUseCase(repo, menu, RequireOnlineUseCase(FakeConnectivity()))

    @Test
    fun categoryWithProducts_isNotDeleted_andReportsTheCount() = runTest {
        val repo = FakeCategoryRepository(categories)
        val menu = FakeMenuRepository(listOf(product("p1", "c1"), product("p2", "c1"), product("p3", "c2")))
        val error = useCase(repo, menu)("c1").exceptionOrNull()
        assertEquals(2, (error as CategoryInUseException).productCount)
        assertNull(repo.deleted)
    }

    @Test
    fun emptyCategory_isDeleted() = runTest {
        val repo = FakeCategoryRepository(categories)
        val menu = FakeMenuRepository(listOf(product("p1", "c1")))
        assertTrue(useCase(repo, menu)("c2").isSuccess)
        assertEquals("c2", repo.deleted)
    }
}
