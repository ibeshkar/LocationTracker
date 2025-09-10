package com.sap.codelab.utils.location

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.sap.codelab.R
import com.sap.codelab.model.Memo
import com.sap.codelab.view.detail.BUNDLE_MEMO_ID
import com.sap.codelab.view.detail.ViewMemo
import com.sap.codelab.view.home.Home

object NotificationHelper {

    const val REMINDER_CHANNEL_ID = "memo_reminders"
    const val SERVICE_CHANNEL_ID  = "tracking_service"

    /** Create channels once (safe to call repeatedly). */
    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val reminder = NotificationChannel(
                REMINDER_CHANNEL_ID,
                context.getString(R.string.nc_reminder_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.nc_reminder_desc)
            }

            val service = NotificationChannel(
                SERVICE_CHANNEL_ID,
                context.getString(R.string.nc_service_name),
                NotificationManager.IMPORTANCE_MIN // silent, no heads-up
            ).apply {
                description = context.getString(R.string.nc_service_desc)
            }

            nm.createNotificationChannels(listOf(reminder, service))
        }
    }

    /** Foreground service notification */
    fun serviceNotification(context: Context): Notification {
        ensureChannels(context)

        val pi = PendingIntent.getActivity(
            context,
            0,
            Intent(context, Home::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(context, SERVICE_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_location)
            .setContentTitle(context.getString(R.string.notif_service_title))
            .setContentText(context.getString(R.string.notif_service_text))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setContentIntent(pi)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .build()
    }

    /** Show a reminder notification when within 200m. */
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    fun showReminder(context: Context, memo: Memo) {
        ensureChannels(context)

        val pi = PendingIntent.getActivity(
            context,
            memo.id.toInt(),
            Intent(context, ViewMemo::class.java)
                .putExtra(BUNDLE_MEMO_ID, memo.id)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val preview = memo.description.take(140)

        val notif = NotificationCompat.Builder(context, REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_location)
            .setContentTitle(memo.title.ifBlank { context.getString(R.string.app_name) })
            .setContentText(preview)
            .setStyle(NotificationCompat.BigTextStyle().bigText(memo.description))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        NotificationManagerCompat.from(context).notify(memo.id.toInt(), notif)
    }
}