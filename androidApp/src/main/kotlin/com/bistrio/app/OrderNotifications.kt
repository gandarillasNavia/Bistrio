package com.bistrio.app

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

const val ORDERS_CHANNEL_ID = "orders"
const val EXTRA_ORDER_ID = "orderId"
const val EXTRA_TYPE = "type"

fun createOrdersChannel(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val channel = NotificationChannel(
        ORDERS_CHANNEL_ID,
        context.getString(R.string.notification_channel_orders),
        NotificationManager.IMPORTANCE_HIGH
    )
    context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
}

fun showOrderNotification(context: Context, title: String?, body: String?, data: Map<String, String>) {
    val permitted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    if (!permitted || (title == null && body == null)) return
    val open = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        data[EXTRA_ORDER_ID]?.let { putExtra(EXTRA_ORDER_ID, it) }
        data[EXTRA_TYPE]?.let { putExtra(EXTRA_TYPE, it) }
    }
    val pending = PendingIntent.getActivity(
        context,
        data[EXTRA_ORDER_ID].hashCode(),
        open,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val notification = NotificationCompat.Builder(context, ORDERS_CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification)
        .setContentTitle(title)
        .setContentText(body)
        .setAutoCancel(true)
        .setContentIntent(pending)
        .build()
    val id = (data[EXTRA_ORDER_ID].orEmpty() + data[EXTRA_TYPE].orEmpty()).hashCode()
    NotificationManagerCompat.from(context).notify(id, notification)
}
