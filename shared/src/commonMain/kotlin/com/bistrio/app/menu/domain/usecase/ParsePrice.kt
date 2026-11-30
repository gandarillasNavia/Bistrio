package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.core.domain.valueobject.Money

object ParsePrice {
    private val pattern = Regex("""^(\d{0,7})(?:[.,](\d{1,2}))?$""")
    private const val DECIMALS = 2
    private const val MAX_CENTS = 10_000_000L

    fun parse(raw: String): Money? {
        val match = pattern.matchEntire(raw.trim()) ?: return null
        val whole = match.groupValues[1].ifEmpty { "0" }
        val decimals = match.groupValues[2].padEnd(DECIMALS, '0')
        val cents = whole.toLong() * 100 + decimals.toLong()
        return if (cents in 1..MAX_CENTS) Money(cents) else null
    }

    fun format(money: Money): String =
        "${money.cents / 100}.${(money.cents % 100).toString().padStart(DECIMALS, '0')}"
}
