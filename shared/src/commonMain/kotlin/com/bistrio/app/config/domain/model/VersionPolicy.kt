package com.bistrio.app.config.domain.model

data class VersionPolicy(
    val minimum: AppVersion,
    val recommended: AppVersion,
    val updateUrl: String
) {
    companion object {
        val DEFAULT = VersionPolicy(AppVersion.ZERO, AppVersion.ZERO, "")
    }
}
