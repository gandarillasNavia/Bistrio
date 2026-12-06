package com.bistrio.app

import android.app.Application
import com.bistrio.app.di.initKoinAndroid

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoinAndroid(this)
        createOrdersChannel(this)
    }
}
