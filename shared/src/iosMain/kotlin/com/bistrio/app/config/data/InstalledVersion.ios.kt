package com.bistrio.app.config.data

import platform.Foundation.NSBundle

actual fun installedVersionName(): String =
    NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: "0.0.0"
