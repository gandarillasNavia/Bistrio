package com.bistrio.app.config.domain.model

data class AppVersion(val major: Int, val minor: Int, val patch: Int) : Comparable<AppVersion> {
    override fun compareTo(other: AppVersion): Int =
        compareValuesBy(this, other, AppVersion::major, AppVersion::minor, AppVersion::patch)

    override fun toString() = "$major.$minor.$patch"

    companion object {
        val ZERO = AppVersion(0, 0, 0)
        private const val MAX_PARTS = 3

        fun parse(raw: String): AppVersion? {
            val numbers = raw.trim().substringBefore('-').split('.')
            if (numbers.size > MAX_PARTS) return null
            val parts = numbers.map { it.toIntOrNull() ?: return null }
            return AppVersion(parts[0], parts.getOrElse(1) { 0 }, parts.getOrElse(2) { 0 })
        }
    }
}
