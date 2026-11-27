package com.bistrio.app.config.data

import android.content.Context
import org.koin.mp.KoinPlatform

actual fun installedVersionName(): String {
    val context = KoinPlatform.getKoin().get<Context>()
    return context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0.0.0"
}
