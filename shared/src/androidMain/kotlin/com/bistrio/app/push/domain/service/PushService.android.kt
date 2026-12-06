package com.bistrio.app.push.domain.service

import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

actual fun createPushService(): PushService = AndroidPushService()

private class AndroidPushService : PushService {
    private val messaging get() = FirebaseMessaging.getInstance()

    override suspend fun getToken(): String? = runCatching { messaging.token.await() }.getOrNull()

    override suspend fun subscribe(topic: String) {
        messaging.subscribeToTopic(topic).await()
    }

    override suspend fun unsubscribe(topic: String) {
        messaging.unsubscribeFromTopic(topic).await()
    }

    override suspend fun deleteToken() {
        messaging.deleteToken().await()
    }
}
