package com.bistrio.app.core.presentation

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

class WindowWidthClassTest {
    @Test
    fun phonesAreCompact() {
        assertEquals(WindowWidthClass.COMPACT, windowWidthClassFor(360.dp))
        assertEquals(WindowWidthClass.COMPACT, windowWidthClassFor(599.dp))
    }

    @Test
    fun smallTabletsAndFoldablesAreMedium() {
        assertEquals(WindowWidthClass.MEDIUM, windowWidthClassFor(600.dp))
        assertEquals(WindowWidthClass.MEDIUM, windowWidthClassFor(839.dp))
    }

    @Test
    fun tabletsAreExpanded() {
        assertEquals(WindowWidthClass.EXPANDED, windowWidthClassFor(840.dp))
        assertEquals(WindowWidthClass.EXPANDED, windowWidthClassFor(1280.dp))
    }
}
