@file:Suppress("MagicNumber")

package com.bistrio.app.core.domain.time

import kotlin.time.Clock

fun currentTimeMillis(): Long = Clock.System.now().toEpochMilliseconds()

object BoliviaDate {
    private const val UTC_OFFSET_HOURS = 4L
    private const val MILLIS_PER_HOUR = 3_600_000L
    private const val MILLIS_PER_DAY = 86_400_000L
    private const val OFFSET_MILLIS = UTC_OFFSET_HOURS * MILLIS_PER_HOUR
    private val pattern = Regex("""^(\d{1,2})/(\d{1,2})/(\d{4})$""")

    fun startOfDay(text: String): Long? = parseDays(text)?.let { it * MILLIS_PER_DAY + OFFSET_MILLIS }

    fun endOfDay(text: String): Long? = startOfDay(text)?.plus(MILLIS_PER_DAY - 1)

    fun format(millis: Long): String = formatDays((millis - OFFSET_MILLIS).floorDiv(MILLIS_PER_DAY))

    /** The date picker works with the chosen day at 00:00 UTC; these two convert from and to that convention. */
    fun fromPickerMillis(utcMillis: Long): String = formatDays(utcMillis.floorDiv(MILLIS_PER_DAY))

    fun toPickerMillis(text: String): Long? = parseDays(text)?.times(MILLIS_PER_DAY)

    private fun formatDays(epochDays: Long): String {
        val (year, month, day) = civilFromDays(epochDays)
        return "${day.pad()}/${month.pad()}/$year"
    }

    private fun Int.pad() = toString().padStart(2, '0')

    private fun parseDays(text: String): Long? {
        val parts = pattern.matchEntire(text.trim())?.groupValues ?: return null
        val day = parts[1].toInt()
        val month = parts[2].toInt()
        val year = parts[3].toInt()
        return if (month in 1..12 && day in 1..daysInMonth(year, month)) daysFromCivil(year, month, day) else null
    }

    private fun daysInMonth(year: Int, month: Int): Int = when (month) {
        2 -> if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }

    private fun daysFromCivil(year: Int, month: Int, day: Int): Long {
        val y = (if (month <= 2) year - 1 else year).toLong()
        val era = (if (y >= 0) y else y - 399) / 400
        val yearOfEra = y - era * 400
        val shifted = if (month > 2) month - 3 else month + 9
        val dayOfYear = (153 * shifted + 2) / 5 + day - 1
        val dayOfEra = yearOfEra * 365 + yearOfEra / 4 - yearOfEra / 100 + dayOfYear
        return era * 146097 + dayOfEra - 719468
    }

    private fun civilFromDays(epochDays: Long): Triple<Long, Int, Int> {
        val z = epochDays + 719468
        val era = (if (z >= 0) z else z - 146096) / 146097
        val dayOfEra = z - era * 146097
        val yearOfEra = (dayOfEra - dayOfEra / 1460 + dayOfEra / 36524 - dayOfEra / 146096) / 365
        val dayOfYear = dayOfEra - (365 * yearOfEra + yearOfEra / 4 - yearOfEra / 100)
        val monthIndex = (5 * dayOfYear + 2) / 153
        val day = (dayOfYear - (153 * monthIndex + 2) / 5 + 1).toInt()
        val month = (if (monthIndex < 10) monthIndex + 3 else monthIndex - 9).toInt()
        val year = yearOfEra + era * 400 + if (month <= 2) 1 else 0
        return Triple(year, month, day)
    }
}
