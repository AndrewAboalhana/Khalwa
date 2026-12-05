package com.aa.khalwa

import android.app.Application
import com.aa.khalwa.di.initKoin
import org.koin.android.ext.koin.androidContext

class KhalwaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        com.aa.khalwa.core.analytics.Telemetry.impl = com.aa.khalwa.core.analytics.FirebaseAnalyticsImpl.create(this)
        initKoin { androidContext(this@KhalwaApplication) }
    }
}
