package com.bistrio.app.core.presentation

import com.bistrio.app.core.domain.connectivity.OfflineException

sealed interface ViewState<out T> {
    data object Loading : ViewState<Nothing>
    data class Success<T>(val data: T) : ViewState<T>
    data class Error(val error: UiError) : ViewState<Nothing>
}

enum class UiError { OFFLINE, GENERIC }

fun Throwable.toUiError(): UiError = when (this) {
    is OfflineException -> UiError.OFFLINE
    else -> UiError.GENERIC
}
