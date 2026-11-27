package com.bistrio.app.config.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AppVersionTest {
    @Test
    fun parsesPartialAndFullVersions() {
        assertEquals(AppVersion(1, 0, 0), AppVersion.parse("1"))
        assertEquals(AppVersion(1, 2, 0), AppVersion.parse("1.2"))
        assertEquals(AppVersion(1, 2, 3), AppVersion.parse(" 1.2.3 "))
        assertEquals(AppVersion(1, 2, 3), AppVersion.parse("1.2.3-debug"))
    }

    @Test
    fun rejectsInvalidVersions() {
        assertNull(AppVersion.parse(""))
        assertNull(AppVersion.parse("abc"))
        assertNull(AppVersion.parse("1.x"))
        assertNull(AppVersion.parse("1.2.3.4"))
    }

    @Test
    fun comparesNumericallyNotAsText() {
        assertTrue(AppVersion(1, 10, 0) > AppVersion(1, 9, 0))
        assertTrue(AppVersion(2, 0, 0) > AppVersion(1, 99, 99))
        assertTrue(AppVersion(1, 0, 1) > AppVersion(1, 0, 0))
    }
}
