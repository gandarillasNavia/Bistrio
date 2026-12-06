package com.bistrio.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.bistrio.app.navigation.PendingOrderLink
import org.koin.mp.KoinPlatform

private const val TYPE_ORDER_READY = "ORDER_READY"

class MainActivity : ComponentActivity() {
    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        askForNotificationPermission()
        if (savedInstanceState == null) openOrderFromNotice(intent)
        setContent {
            App()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        openOrderFromNotice(intent)
    }

    private fun openOrderFromNotice(intent: Intent?) {
        if (intent?.getStringExtra(EXTRA_TYPE) != TYPE_ORDER_READY) return
        val orderId = intent.getStringExtra(EXTRA_ORDER_ID) ?: return
        intent.removeExtra(EXTRA_TYPE)
        KoinPlatform.getKoin().get<PendingOrderLink>().open(orderId)
    }

    private fun askForNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        if (!granted) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}
