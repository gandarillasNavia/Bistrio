package com.bistrio.app.menu.domain.usecase

import com.bistrio.app.menu.domain.model.ProductError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ValidateProductUseCaseTest {
    private val validate = ValidateProductUseCase()

    @Test fun validInput_hasNoErrors() = assertTrue(validate("Café", "Caliente", "10").isEmpty())

    @Test fun nameOver60_isTooLong() =
        assertEquals(setOf(ProductError.NAME_TOO_LONG), validate("a".repeat(61), "", "10"))

    @Test fun descriptionOver300_isTooLong() =
        assertEquals(setOf(ProductError.DESCRIPTION_TOO_LONG), validate("Café", "a".repeat(301), "10"))

    @Test fun descriptionIsOptional() = assertTrue(validate("Café", "", "10").isEmpty())
}
