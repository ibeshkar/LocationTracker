package com.sap.codelab.utils.location

import android.content.Context
import android.location.LocationManager
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sap.codelab.repository.Repository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LocationFallbackWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val lm = applicationContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val last = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: return@withContext Result.success()

            val memos = Repository.getAll()
            for (m in memos) {
                if (!m.isDone && !Prefs.hasNotified(applicationContext, m.id)) {
                    val d = GeoUtils.distanceMeters(
                        last.latitude, last.longitude,
                        m.reminderLatitude, m.reminderLongitude
                    )
                    if (d <= 200f) {
                        NotificationHelper.showReminder(applicationContext, m)
                        Prefs.addNotified(applicationContext, m.id)
                    }
                }
            }
            Result.success()
        } catch (_: SecurityException) {
            Result.retry()
        } catch (_: Throwable) {
            Result.retry()
        }
    }
}