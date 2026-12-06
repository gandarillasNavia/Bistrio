package com.bistrio.app.push.domain.service

actual fun createPushService(): PushService = NoPushService()

private class NoPushService : PushService {
    override suspend fun getToken(): String? = null

    override suspend fun subscribe(topic: String) = Unit

    override suspend fun unsubscribe(topic: String) = Unit

    override suspend fun deleteToken() = Unit
}
