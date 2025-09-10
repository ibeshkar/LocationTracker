package com.sap.codelab.utils.location

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "android.intent.action.BOOT_COMPLETED") {
            if (Prefs.isTrackingEnabled(context)) {
                context.startForegroundService(Intent(context, LocationForegroundService::class.java))
                LocationForegroundService.cancelFallback(context)
            } else {
                LocationForegroundService.scheduleFallback(context)
            }
        }
    }
}