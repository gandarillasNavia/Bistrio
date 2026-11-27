package com.bistrio.app.config.data.datasource.remote

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.remoteconfig.remoteConfig
import kotlin.time.Duration.Companion.seconds

class RemoteConfigDataSource {
    suspend fun refresh() {
        Firebase.remoteConfig.fetch(FETCH_INTERVAL_SECONDS.seconds)
        Firebase.remoteConfig.activate()
    }

    fun string(key: String): String = Firebase.remoteConfig.getValue(key).asString()

    private companion object {
        const val FETCH_INTERVAL_SECONDS = 60L
    }
}
