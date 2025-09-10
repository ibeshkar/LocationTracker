package com.sap.codelab.utils.location

import android.app.Service
import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.sap.codelab.repository.Repository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class LocationForegroundService : Service(), LocationListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var lm: LocationManager


    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)

        // Start as a foreground service with a notification
        startForeground(1, NotificationHelper.serviceNotification(this))

        lm = getSystemService(LOCATION_SERVICE) as LocationManager

        // Request updates from both GPS & Network where available.
        try {
            lm.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                5_000L,
                5f,
                this,
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            Log.e(TAG, "Permission missing: ${e.message}")
        }

        try {
            lm.requestLocationUpdates(
                LocationManager.NETWORK_PROVIDER,
                10_000L,
                20f,
                this,
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            Log.e(TAG, "Permission missing: ${e.message}")
        }

        Prefs.setTrackingEnabled(this, true)
        cancelFallback(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    @androidx.annotation.RequiresPermission(android.Manifest.permission.POST_NOTIFICATIONS)
    override fun onLocationChanged(location: Location) {
        scope.launch {
            val memos = Repository.getAll()
            for (m in memos) {
                val memoId = m.id
                if (!m.isDone && !Prefs.hasNotified(this@LocationForegroundService, memoId)) {
                    val within = GeoUtils.withinRadius(
                        location.latitude, location.longitude,
                        m.reminderLatitude, m.reminderLongitude,
                        200f
                    )

                    if (within) {
                        NotificationHelper.showReminder(this@LocationForegroundService, m)
                        Prefs.addNotified(this@LocationForegroundService, memoId)
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            lm.removeUpdates(this)
        } catch (_: Exception) {
        }

        Prefs.setTrackingEnabled(this, false)

        // Fallback periodic checks if service stops
        scheduleFallback(this)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {

        private const val TAG = "LocationForegroundService"
        private const val WORK_NAME = "memo_periodic_fallback"

        /** Runs every 15 minutes to do a coarse check when service is OFF. */
        fun scheduleFallback(ctx: Context) {
            val request = PeriodicWorkRequestBuilder<LocationFallbackWorker>(
                15,
                java.util.concurrent.TimeUnit.MINUTES
            ).build()

            WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(
                WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request
            )
        }

        fun cancelFallback(ctx: Context) {
            WorkManager.getInstance(ctx).cancelUniqueWork(WORK_NAME)
        }
    }
}
