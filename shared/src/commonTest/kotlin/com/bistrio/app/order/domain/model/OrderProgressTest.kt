package com.bistrio.app.order.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OrderProgressTest {
    @Test
    fun progressFollowsTheHappyPath() {
        assertEquals(0, OrderStatus.PENDING_PAYMENT.progressIndex())
        assertEquals(ORDER_PROGRESS.lastIndex, OrderStatus.DELIVERED.progressIndex())
        assertTrue(OrderStatus.CONFIRMED.progressIndex() < OrderStatus.IN_PREPARATION.progressIndex())
        assertTrue(OrderStatus.IN_PREPARATION.progressIndex() < OrderStatus.READY.progressIndex())
    }

    @Test
    fun cancelledIsOutsideTheHappyPath() {
        assertEquals(-1, OrderStatus.CANCELLED.progressIndex())
    }

    @Test
    fun onlyDeliveredAndCancelledAreFinished() {
        assertFalse(OrderStatus.DELIVERED.isInProgress)
        assertFalse(OrderStatus.CANCELLED.isInProgress)
        assertTrue(OrderStatus.READY.isInProgress)
        assertTrue(OrderStatus.PENDING_PAYMENT.isInProgress)
    }
}
