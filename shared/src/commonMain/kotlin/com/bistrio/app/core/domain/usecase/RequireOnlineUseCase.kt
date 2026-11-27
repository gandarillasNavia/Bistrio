package com.bistrio.app.core.domain.usecase

import com.bistrio.app.core.domain.connectivity.ConnectivityObserver
import com.bistrio.app.core.domain.connectivity.OfflineException

class RequireOnlineUseCase(private val connectivity: ConnectivityObserver) {
    operator fun invoke(): Result<Unit> =
        if (connectivity.isOnline.value) Result.success(Unit) else Result.failure(OfflineException())
}
