package com.bistrio.app.core.domain.valueobject

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PhoneTest {
    @Test
    fun normalizesValidNumbers() {
        assertEquals("+59171234567", Phone.parse("71234567")?.value)
        assertEquals("+59161234567", Phone.parse("612 34567")?.value)
        assertEquals("+59171234567", Phone.parse("+591 7123-4567")?.value)
        assertEquals("+59171234567", Phone.parse("0059171234567")?.value)
    }

    @Test
    fun rejectsInvalidNumbers() {
        assertNull(Phone.parse(""))
        assertNull(Phone.parse("1234567"))
        assertNull(Phone.parse("51234567"))
        assertNull(Phone.parse("712345678"))
        assertNull(Phone.parse("abc"))
    }
}
