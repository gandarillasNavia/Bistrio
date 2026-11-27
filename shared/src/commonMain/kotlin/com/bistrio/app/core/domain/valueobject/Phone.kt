package com.bistrio.app.core.domain.valueobject

import kotlin.jvm.JvmInline

@JvmInline
value class Phone private constructor(val value: String) {
    companion object {
        private const val COUNTRY_CODE = "591"
        private const val INTERNATIONAL_PREFIX = "00"
        private const val NATIONAL_LENGTH = 8
        private const val MOBILE_FIRST_DIGITS = "67"

        fun parse(raw: String): Phone? {
            val digits = raw.filter { it.isDigit() }
            val international = INTERNATIONAL_PREFIX + COUNTRY_CODE
            val national = when {
                digits.length == NATIONAL_LENGTH -> digits
                digits.startsWith(COUNTRY_CODE) && digits.length == COUNTRY_CODE.length + NATIONAL_LENGTH ->
                    digits.removePrefix(COUNTRY_CODE)
                digits.startsWith(international) && digits.length == international.length + NATIONAL_LENGTH ->
                    digits.removePrefix(international)
                else -> return null
            }
            if (national.first() !in MOBILE_FIRST_DIGITS) return null
            return Phone("+$COUNTRY_CODE$national")
        }
    }
}
