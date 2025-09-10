package com.sap.codelab.repository

import android.app.Application
import android.content.Intent
import com.sap.codelab.utils.location.LocationForegroundService
import com.sap.codelab.utils.location.NotificationHelper
import com.sap.codelab.utils.location.Prefs

/**
 * Extension of the Android Application class.
 */
internal class App : Application() {
    override fun onCreate() {
        super.onCreate()
        Repository.initialize(this)

        NotificationHelper.ensureChannels(this)
        if (Prefs.isTrackingEnabled(this)) {
            startForegroundService(Intent(this, LocationForegroundService::class.java))
            LocationForegroundService.cancelFallback(this)
        } else {
            LocationForegroundService.scheduleFallback(this)
        }
    }
}