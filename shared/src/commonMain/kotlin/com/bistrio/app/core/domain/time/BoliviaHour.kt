@file:Suppress("MagicNumber")

package com.bistrio.app.core.domain.time

private const val UTC_OFFSET_MILLIS = 4L * 3_600_000L
private const val MILLIS_PER_HOUR = 3_600_000L
private const val MILLIS_PER_DAY = 86_400_000L

fun boliviaHour(millis: Long): Int = ((millis - UTC_OFFSET_MILLIS).mod(MILLIS_PER_DAY) / MILLIS_PER_HOUR).toInt()
