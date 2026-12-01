package com.bistrio.app.core.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.bistrio.app.core.domain.time.currentTimeMillis
import kotlinx.coroutines.delay

private const val DEFAULT_REFRESH_MILLIS = 60_000L

@Composable
fun rememberNow(refreshMillis: Long = DEFAULT_REFRESH_MILLIS): Long {
    var now by remember { mutableLongStateOf(currentTimeMillis()) }
    LaunchedEffect(refreshMillis) {
        while (true) {
            delay(refreshMillis)
            now = currentTimeMillis()
        }
    }
    return now
}
