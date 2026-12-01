package com.bistrio.app.core.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.bistrio.app.core.domain.time.currentTimeMillis
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

@Composable
fun rememberNow(refresh: Duration = 1.minutes): Long {
    var now by remember { mutableLongStateOf(currentTimeMillis()) }
    LaunchedEffect(refresh) {
        while (true) {
            delay(refresh)
            now = currentTimeMillis()
        }
    }
    return now
}
