package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.core.domain.connectivity.OfflineException
import com.bistrio.app.core.domain.time.BoliviaDate
import com.bistrio.app.core.domain.usecase.RequireOnlineUseCase
import com.bistrio.app.menu.domain.model.PromotionError
import com.bistrio.app.menu.domain.model.PromotionException
import com.bistrio.app.menu.domain.model.PromotionInput
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SetProductPromotionUseCaseTest {
    private fun useCase(repo: FakeMenuRepository, online: Boolean = true) =
        SetProductPromotionUseCase(repo, RequireOnlineUseCase(FakeConnectivity(online)))

    private fun input(discount: String = "20", from: String = "01/03/2027", to: String = "31/03/2027") =
        PromotionInput(discount, from, to, active = true)

    private fun errorsOf(result: Result<Unit>) = (result.exceptionOrNull() as PromotionException).errors

    @Test
    fun validInput_isSavedWithBoliviaDayLimits() = runTest {
        val repo = FakeMenuRepository()
        val result = useCase(repo)("p1", input(discount = " 20 "))
        assertTrue(result.isSuccess)
        val (id, promotion) = repo.promotion ?: error("not saved")
        assertEquals("p1", id)
        assertEquals(20, promotion?.discountPct)
        assertEquals(BoliviaDate.startOfDay("01/03/2027"), promotion?.from)
        assertEquals(BoliviaDate.endOfDay("31/03/2027"), promotion?.to)
        assertEquals(true, promotion?.active)
    }

    @Test
    fun discountOutOfRange_isRejected() = runTest {
        for (text in listOf("0", "91", "-5", "abc", "", "12.5")) {
            val repo = FakeMenuRepository()
            val result = useCase(repo)("p1", input(discount = text))
            assertEquals(setOf(PromotionError.DISCOUNT_INVALID), errorsOf(result), text)
            assertNull(repo.promotion)
        }
    }

    @Test
    fun boundaryDiscounts_areAccepted() = runTest {
        assertTrue(useCase(FakeMenuRepository())("p1", input(discount = "1")).isSuccess)
        assertTrue(useCase(FakeMenuRepository())("p1", input(discount = "90")).isSuccess)
    }

    @Test
    fun invalidDates_reportEachField() = runTest {
        val repo = FakeMenuRepository()
        val result = useCase(repo)("p1", input(from = "31/02/2027", to = "mañana"))
        assertEquals(setOf(PromotionError.FROM_INVALID, PromotionError.TO_INVALID), errorsOf(result))
        assertNull(repo.promotion)
    }

    @Test
    fun endBeforeStart_isRejected() = runTest {
        val repo = FakeMenuRepository()
        val result = useCase(repo)("p1", input(from = "10/03/2027", to = "09/03/2027"))
        assertEquals(setOf(PromotionError.RANGE_INVALID), errorsOf(result))
        assertNull(repo.promotion)
    }

    @Test
    fun sameDay_isAValidRange() = runTest {
        assertTrue(useCase(FakeMenuRepository())("p1", input(from = "10/03/2027", to = "10/03/2027")).isSuccess)
    }

    @Test
    fun offline_failsAndDoesNotSave() = runTest {
        val repo = FakeMenuRepository()
        val result = useCase(repo, online = false)("p1", input())
        assertIs<OfflineException>(result.exceptionOrNull())
        assertNull(repo.promotion)
    }

    @Test
    fun removeUseCase_clearsThePromotion() = runTest {
        val repo = FakeMenuRepository()
        assertTrue(RemoveProductPromotionUseCase(repo, RequireOnlineUseCase(FakeConnectivity(true)))("p1").isSuccess)
        assertEquals("p1" to null, repo.promotion)
    }
}
