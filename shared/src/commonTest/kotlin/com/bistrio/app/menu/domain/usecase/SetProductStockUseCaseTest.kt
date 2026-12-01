package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.core.domain.connectivity.OfflineException
import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.menu.domain.model.InvalidStockException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SetProductStockUseCaseTest {
    private fun useCase(repo: FakeMenuRepository, online: Boolean = true) =
        SetProductStockUseCase(repo, RequireOnlineUseCase(FakeConnectivity(online)))

    @Test
    fun validQuantity_isSaved() = runTest {
        val repo = FakeMenuRepository()
        assertTrue(useCase(repo)("p1", true, " 12 ").isSuccess)
        assertEquals(Triple("p1", true, 12), repo.stock)
    }

    @Test
    fun boundaries_areAccepted() = runTest {
        assertTrue(useCase(FakeMenuRepository())("p1", true, "0").isSuccess)
        assertTrue(useCase(FakeMenuRepository())("p1", true, "9999").isSuccess)
    }

    @Test
    fun invalidQuantity_isRejectedWithoutWriting() = runTest {
        for (text in listOf("", "abc", "-1", "10000", "1.5")) {
            val repo = FakeMenuRepository()
            assertIs<InvalidStockException>(useCase(repo)("p1", true, text).exceptionOrNull(), text)
            assertNull(repo.stock)
        }
    }

    @Test
    fun offline_failsAndDoesNotWrite() = runTest {
        val repo = FakeMenuRepository()
        assertIs<OfflineException>(useCase(repo, online = false)("p1", true, "5").exceptionOrNull())
        assertNull(repo.stock)
    }
}
