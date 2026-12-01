package com.bistrio.app.core.domain.time

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BoliviaDateTest {
    private val dayMillis = 86_400_000L
    private val offsetMillis = 4 * 3_600_000L

    private fun startOf(days: Long) = days * dayMillis + offsetMillis

    @Test
    fun epochStart_isFourHoursAfterUtcMidnight() {
        assertEquals(offsetMillis, BoliviaDate.startOfDay("01/01/1970"))
    }

    @Test
    fun knownDates_matchTheirDayCount() {
        assertEquals(startOf(20_818), BoliviaDate.startOfDay("31/12/2026"))
        assertEquals(startOf(20_788), BoliviaDate.startOfDay("01/12/2026"))
        assertEquals(startOf(10_665), BoliviaDate.startOfDay("15/03/1999"))
        assertEquals(startOf(21_243), BoliviaDate.startOfDay("29/02/2028"))
    }

    @Test
    fun singleDigitDayAndMonth_areAccepted() {
        assertEquals(BoliviaDate.startOfDay("05/03/2027"), BoliviaDate.startOfDay("5/3/2027"))
    }

    @Test
    fun invalidDates_returnNull() {
        assertNull(BoliviaDate.startOfDay("31/02/2026"))
        assertNull(BoliviaDate.startOfDay("29/02/2027"))
        assertNull(BoliviaDate.startOfDay("00/05/2026"))
        assertNull(BoliviaDate.startOfDay("10/13/2026"))
        assertNull(BoliviaDate.startOfDay("2026-03-15"))
        assertNull(BoliviaDate.startOfDay(""))
    }

    @Test
    fun endOfDay_isLastMillisecondOfTheSameDay() {
        val start = BoliviaDate.startOfDay("15/03/2027")
        assertEquals(start?.plus(dayMillis - 1), BoliviaDate.endOfDay("15/03/2027"))
    }

    @Test
    fun format_roundTripsAndPadsWithZeros() {
        val millis = BoliviaDate.startOfDay("05/03/2027") ?: error("invalid")
        assertEquals("05/03/2027", BoliviaDate.format(millis))
        assertEquals("29/02/2028", BoliviaDate.format(BoliviaDate.endOfDay("29/02/2028") ?: error("invalid")))
    }
}
