package com.bistrio.app.config.data.repository

import com.bistrio.app.config.data.datasource.remote.RemoteConfigDataSource
import com.bistrio.app.config.data.installedVersionName
import com.bistrio.app.config.domain.model.AppVersion
import com.bistrio.app.config.domain.model.VersionPolicy
import com.bistrio.app.config.domain.repository.AppConfigRepository
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.seconds

class AppConfigRepositoryImpl(private val remote: RemoteConfigDataSource) : AppConfigRepository {
    override suspend fun versionPolicy(): VersionPolicy {
        withTimeoutOrNull(FETCH_TIMEOUT) {
            runCatching { remote.refresh() }
                .onFailure { if (it is CancellationException) throw it }
        }
        return runCatching {
            VersionPolicy(
                minimum = AppVersion.parse(remote.string(KEY_MIN_VERSION)) ?: AppVersion.ZERO,
                recommended = AppVersion.parse(remote.string(KEY_RECOMMENDED_VERSION)) ?: AppVersion.ZERO,
                updateUrl = remote.string(KEY_UPDATE_URL)
            )
        }.getOrDefault(VersionPolicy.DEFAULT)
    }

    override fun installedVersion(): AppVersion = AppVersion.parse(installedVersionName()) ?: AppVersion.ZERO

    private companion object {
        val FETCH_TIMEOUT = 3.seconds
        const val KEY_MIN_VERSION = "min_version"
        const val KEY_RECOMMENDED_VERSION = "recommended_version"
        const val KEY_UPDATE_URL = "update_url"
    }
}
