package com.bistrio.app.core.domain.valueobject

import kotlin.jvm.JvmInline
import kotlin.math.abs

@JvmInline
value class Money(val cents: Long) {
    operator fun plus(other: Money) = Money(cents + other.cents)
    operator fun minus(other: Money) = Money(cents - other.cents)
    operator fun times(n: Int) = Money(cents * n)

    val isNegative: Boolean get() = cents < 0

    fun format(): String {
        val sign = if (cents < 0) "-" else ""
        val absolute = abs(cents)
        return "${sign}Bs ${absolute / 100}.${(absolute % 100).toString().padStart(2, '0')}"
    }

    companion object {
        val ZERO = Money(0)
    }
}
