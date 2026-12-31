package com.morningvoca.app

import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.os.Build

/**
 * Exact alarms and full-screen intents are "special access" permissions on modern Android —
 * there is no system runtime-permission popup for either, so the app must guide the user to
 * the right Settings screen itself, or the alarm silently degrades to a normal notification.
 */
object PermissionUtils {
    fun hasExactAlarmPermission(context: Context): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return Build.VERSION.SDK_INT < 31 || alarmManager.canScheduleExactAlarms()
    }

    fun hasFullScreenIntentPermission(context: Context): Boolean {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        return Build.VERSION.SDK_INT < 34 || notificationManager.canUseFullScreenIntent()
    }

    fun needsOnboarding(context: Context): Boolean =
        !hasExactAlarmPermission(context) || !hasFullScreenIntentPermission(context)
}
