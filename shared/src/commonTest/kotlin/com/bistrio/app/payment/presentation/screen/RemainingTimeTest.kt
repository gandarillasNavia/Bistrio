package com.bistrio.app.payment.presentation.screen

import kotlin.test.Test
import kotlin.test.assertEquals

class RemainingTimeTest {
    @Test
    fun formatsMinutesAndSeconds() {
        assertEquals("15:00", formatRemaining(15 * 60 * 1_000L))
        assertEquals("01:05", formatRemaining(65_000))
    }

    @Test
    fun roundsUpPartialSeconds() {
        assertEquals("00:01", formatRemaining(1))
        assertEquals("14:59", formatRemaining(14 * 60 * 1_000L + 59 * 1_000L))
    }

    @Test
    fun aTimeAlreadyOverShowsZero() {
        assertEquals("00:00", formatRemaining(0))
        assertEquals("00:00", formatRemaining(-5_000))
    }
}
