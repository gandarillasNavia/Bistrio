package com.bistrio.app.config.data.datasource.remote

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.remoteconfig.remoteConfig
import kotlin.time.Duration.Companion.seconds

class RemoteConfigDataSource {
    suspend fun refresh() {
        val config = Firebase.remoteConfig
        config.fetch(FETCH_INTERVAL)
        config.activate()
    }

    fun string(key: String): String = Firebase.remoteConfig.getValue(key).asString()

    private companion object {
        val FETCH_INTERVAL = 60.seconds
    }
}
