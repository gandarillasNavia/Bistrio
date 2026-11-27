package com.bistrio.app.config.domain.repository

import com.bistrio.app.config.domain.model.AppVersion
import com.bistrio.app.config.domain.model.VersionPolicy

interface AppConfigRepository {
    suspend fun versionPolicy(): VersionPolicy

    fun installedVersion(): AppVersion
}
