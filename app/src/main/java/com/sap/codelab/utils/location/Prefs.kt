package com.sap.codelab.utils.location

import android.content.Context
import androidx.core.content.edit

object Prefs {
    private const val FILE = "memo_prefs"
    private const val KEY_TRACKING = "tracking_enabled"
    private const val KEY_NOTIFIED_SET = "notified_ids"

    private fun sp(ctx: Context) =
        ctx.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun setTrackingEnabled(ctx: Context, enabled: Boolean) {
        sp(ctx).edit { putBoolean(KEY_TRACKING, enabled) }
    }
    fun isTrackingEnabled(ctx: Context): Boolean =
        sp(ctx).getBoolean(KEY_TRACKING, false)

    fun hasNotified(ctx: Context, id: Long): Boolean =
        sp(ctx).getStringSet(KEY_NOTIFIED_SET, emptySet())!!.contains(id.toString())

    fun addNotified(ctx: Context, id: Long) {
        val set = sp(ctx).getStringSet(KEY_NOTIFIED_SET, emptySet())!!.toMutableSet()
        set.add(id.toString())
        sp(ctx).edit { putStringSet(KEY_NOTIFIED_SET, set) }
    }
}