package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.core.domain.connectivity.OfflineException
import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.menu.domain.model.Category
import com.bistrio.app.menu.domain.model.CategoryError
import com.bistrio.app.menu.domain.model.CategoryException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SaveCategoryUseCaseTest {
    private val coffee = Category("c1", "Café", 0)
    private val food = Category("c2", "Comida", 1)

    private fun useCase(repo: FakeCategoryRepository, online: Boolean = true) =
        SaveCategoryUseCase(repo, RequireOnlineUseCase(FakeConnectivity(online)))

    @Test
    fun newCategory_goesToTheEnd_withTrimmedName() = runTest {
        val repo = FakeCategoryRepository(listOf(coffee, food))
        assertTrue(useCase(repo)(null, "  Postres ").isSuccess)
        assertEquals("Postres", repo.saved?.name)
        assertEquals(2, repo.saved?.sortOrder)
    }

    @Test
    fun firstCategory_startsAtZero() = runTest {
        val repo = FakeCategoryRepository()
        useCase(repo)(null, "Café")
        assertEquals(0, repo.saved?.sortOrder)
    }

    @Test
    fun rename_keepsTheOrder() = runTest {
        val repo = FakeCategoryRepository(listOf(coffee, food))
        useCase(repo)("c2", "Comidas")
        assertEquals(1, repo.saved?.sortOrder)
        assertEquals("c2", repo.saved?.id)
    }

    @Test
    fun blankName_isRejected() = runTest {
        val repo = FakeCategoryRepository()
        val error = (useCase(repo)(null, "  ").exceptionOrNull() as CategoryException).error
        assertEquals(CategoryError.NAME_BLANK, error)
        assertNull(repo.saved)
    }

    @Test
    fun nameOver40_isRejected() = runTest {
        val result = useCase(FakeCategoryRepository())(null, "a".repeat(41))
        val error = (result.exceptionOrNull() as CategoryException).error
        assertEquals(CategoryError.NAME_TOO_LONG, error)
    }

    @Test
    fun duplicateName_ignoresCase_butNotTheCategoryItself() = runTest {
        val repo = FakeCategoryRepository(listOf(coffee, food))
        val duplicate = (useCase(repo)(null, "café").exceptionOrNull() as CategoryException).error
        assertEquals(CategoryError.NAME_DUPLICATE, duplicate)
        assertTrue(useCase(repo)("c1", "CAFÉ").isSuccess)
    }

    @Test
    fun offline_failsWithOfflineException() = runTest {
        val result = useCase(FakeCategoryRepository(), online = false)(null, "Café")
        assertIs<OfflineException>(result.exceptionOrNull())
    }
}
