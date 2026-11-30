package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.core.domain.connectivity.OfflineException
import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class SetProductAvailableUseCaseTest {
    @Test
    fun online_marksTheProduct() = runTest {
        val repo = FakeMenuRepository()
        val result = SetProductAvailableUseCase(repo, RequireOnlineUseCase(FakeConnectivity(true)))("p1", false)
        assertEquals(true, result.isSuccess)
        assertEquals("p1" to false, repo.availability)
    }

    @Test
    fun offline_failsAndDoesNotWrite() = runTest {
        val repo = FakeMenuRepository()
        val result = SetProductAvailableUseCase(repo, RequireOnlineUseCase(FakeConnectivity(false)))("p1", false)
        assertIs<OfflineException>(result.exceptionOrNull())
        assertNull(repo.availability)
    }
}
