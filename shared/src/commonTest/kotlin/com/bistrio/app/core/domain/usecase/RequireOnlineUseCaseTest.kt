package com.bistrio.app.core.domain.usecase

import com.bistrio.app.core.domain.connectivity.ConnectivityObserver
import com.bistrio.app.core.domain.connectivity.OfflineException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertTrue

class RequireOnlineUseCaseTest {
    private class FakeConnectivity(online: Boolean) : ConnectivityObserver {
        val state = MutableStateFlow(online)
        override val isOnline: StateFlow<Boolean> = state
    }

    @Test
    fun online_succeeds() {
        assertTrue(RequireOnlineUseCase(FakeConnectivity(online = true))().isSuccess)
    }

    @Test
    fun offline_failsWithOfflineException() {
        val result = RequireOnlineUseCase(FakeConnectivity(online = false))()
        assertIs<OfflineException>(result.exceptionOrNull())
    }

    @Test
    fun reactsWhenConnectionReturns() {
        val connectivity = FakeConnectivity(online = false)
        val requireOnline = RequireOnlineUseCase(connectivity)
        assertTrue(requireOnline().isFailure)
        connectivity.state.value = true
        assertTrue(requireOnline().isSuccess)
    }
}
