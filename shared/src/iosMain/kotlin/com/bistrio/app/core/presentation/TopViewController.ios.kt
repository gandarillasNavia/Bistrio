package com.bistrio.app.core.presentation

import platform.UIKit.UIApplication
import platform.UIKit.UIViewController

@Suppress("DEPRECATION")
internal fun topViewController(): UIViewController? {
    var top = UIApplication.sharedApplication.keyWindow?.rootViewController
    while (top?.presentedViewController != null) {
        top = top.presentedViewController
    }
    return top
}
