package com.bistrio.app.core.presentation

import com.bistrio.app.core.domain.connectivity.OfflineException
import kotlin.test.Test
import kotlin.test.assertEquals

class ViewStateTest {
    @Test
    fun offlineExceptionMapsToOffline() {
        assertEquals(UiError.OFFLINE, OfflineException().toUiError())
    }

    @Test
    fun anyOtherExceptionMapsToGeneric() {
        assertEquals(UiError.GENERIC, IllegalStateException("boom").toUiError())
    }
}
