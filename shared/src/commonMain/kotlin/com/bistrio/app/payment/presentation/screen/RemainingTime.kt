package com.bistrio.app.payment.presentation.screen

private const val MILLIS_PER_SECOND = 1_000L
private const val SECONDS_PER_MINUTE = 60L

internal fun formatRemaining(millis: Long): String {
    val totalSeconds = (maxOf(millis, 0L) + MILLIS_PER_SECOND - 1) / MILLIS_PER_SECOND
    val minutes = totalSeconds / SECONDS_PER_MINUTE
    val seconds = totalSeconds % SECONDS_PER_MINUTE
    return "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
}
