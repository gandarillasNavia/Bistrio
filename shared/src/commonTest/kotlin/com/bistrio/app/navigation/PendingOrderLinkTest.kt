package com.bistrio.app.navigation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PendingOrderLinkTest {
    @Test
    fun startsEmpty() = assertNull(PendingOrderLink().orderId.value)

    @Test
    fun open_keepsTheOrderUntilItIsConsumed() {
        val link = PendingOrderLink()
        link.open("o1")
        assertEquals("o1", link.orderId.value)
        link.consume()
        assertNull(link.orderId.value)
    }

    @Test
    fun aNewerNoticeReplacesThePreviousOne() {
        val link = PendingOrderLink()
        link.open("o1")
        link.open("o2")
        assertEquals("o2", link.orderId.value)
    }
}
