package com.bistrio.app

import com.bistrio.app.push.domain.usecase.RegisterPushUseCase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.mp.KoinPlatform

class AppMessagingService : FirebaseMessagingService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        scope.launch { KoinPlatform.getKoin().get<RegisterPushUseCase>()(token) }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val notification = message.notification
        showOrderNotification(this, notification?.title, notification?.body, message.data)
    }
}
