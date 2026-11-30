package com.bistrio.app.core.data

import kotlin.coroutines.cancellation.CancellationException

suspend fun <T> suspendResult(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}
