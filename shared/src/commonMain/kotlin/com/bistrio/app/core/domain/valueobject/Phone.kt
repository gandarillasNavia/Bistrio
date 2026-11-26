package com.bistrio.app.core.domain.valueobject

import kotlin.jvm.JvmInline

@JvmInline
value class Phone private constructor(val value: String) {
    companion object {
        fun parse(raw: String): Phone? {
            val digits = raw.filter { it.isDigit() }
            val national = when {
                digits.length == 8 -> digits
                digits.length == 11 && digits.startsWith("591") -> digits.drop(3)
                digits.length == 13 && digits.startsWith("00591") -> digits.drop(5)
                else -> return null
            }
            if (national.first() !in "67") return null
            return Phone("+591$national")
        }
    }
}