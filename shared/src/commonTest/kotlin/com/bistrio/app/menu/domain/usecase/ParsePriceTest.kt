package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.core.domain.valueobject.Money
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ParsePriceTest {
    @Test fun wholeNumber() = assertEquals(1200L, ParsePrice.parse("12")?.cents)
    @Test fun dotDecimal() = assertEquals(1250L, ParsePrice.parse("12.5")?.cents)
    @Test fun commaDecimal() = assertEquals(1250L, ParsePrice.parse("12,50")?.cents)
    @Test fun noLeadingDigit() = assertEquals(50L, ParsePrice.parse(".5")?.cents)
    @Test fun surroundingSpacesAreIgnored() = assertEquals(800L, ParsePrice.parse(" 8 ")?.cents)
    @Test fun zeroIsInvalid() = assertNull(ParsePrice.parse("0"))
    @Test fun negativeIsInvalid() = assertNull(ParsePrice.parse("-3"))
    @Test fun threeDecimalsIsInvalid() = assertNull(ParsePrice.parse("1.234"))
    @Test fun lettersAreInvalid() = assertNull(ParsePrice.parse("abc"))
    @Test fun blankIsInvalid() = assertNull(ParsePrice.parse("  "))
    @Test fun tooLargeIsInvalid() = assertNull(ParsePrice.parse("99999999"))
    @Test fun formatPadsDecimals() = assertEquals("12.05", ParsePrice.format(Money(1205)))
    @Test fun formatRoundTrips() = assertEquals(1250L, ParsePrice.parse(ParsePrice.format(Money(1250)))?.cents)
}
