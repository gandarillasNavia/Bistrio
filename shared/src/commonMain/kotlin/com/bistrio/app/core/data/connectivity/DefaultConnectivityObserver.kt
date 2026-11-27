package com.bistrio.app.core.data.connectivity

import com.bistrio.app.core.domain.connectivity.ConnectivityObserver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class DefaultConnectivityObserver : ConnectivityObserver {
    private val scope = CoroutineScope(SupervisorJob())

    override val isOnline: StateFlow<Boolean> =
        platformConnectivityFlow().stateIn(scope, SharingStarted.Eagerly, true)
}
