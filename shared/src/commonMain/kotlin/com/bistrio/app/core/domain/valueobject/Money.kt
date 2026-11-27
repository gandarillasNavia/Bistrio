package com.bistrio.app.core.domain.valueobject

import kotlin.jvm.JvmInline
import kotlin.math.abs

@JvmInline
value class Money(val cents: Long) {
    operator fun plus(otro: Money) = Money(cents + otro.cents)
    operator fun minus(otro: Money) = Money(cents - otro.cents)
    operator fun times(n: Int) = Money(cents * n)

    val esNegativo: Boolean get() = cents< 0

    fun formatear(): String {
        val signo = if (cents < 0) "-" else ""
        val a = abs(cents)
        return "${signo}Bs ${a / 100}.${(a % 100).toString().padStart(2, '0')}"
    }

    companion object {
        val CERO = Money(0)
    }
}
