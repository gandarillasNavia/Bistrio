package com.bistrio.app.push.domain.service

const val STAFF_TOPIC = "staff"

interface PushService {
    suspend fun getToken(): String?
    suspend fun subscribe(topic: String)

    suspend fun unsubscribe(topic: String)

    suspend fun deleteToken()
}

expect fun createPushService(): PushService
