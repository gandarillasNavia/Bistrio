package com.bistrio.app.core.domain.usecase

import com.bistrio.app.core.domain.connectivity.ConnectivityObserver
import kotlinx.coroutines.flow.StateFlow

class ObserveConnectivityUseCase(private val connectivity: ConnectivityObserver) {
    operator fun invoke(): StateFlow<Boolean> = connectivity.isOnline
}
