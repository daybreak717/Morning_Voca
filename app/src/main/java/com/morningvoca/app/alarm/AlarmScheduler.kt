package com.morningvoca.app.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.morningvoca.app.data.AlarmEntity
import com.morningvoca.app.domain.DayMatcher
import java.time.LocalDateTime
import java.time.ZoneId

class AlarmScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    /** Returns true if the alarm was actually scheduled. */
    fun schedule(alarm: AlarmEntity): Boolean {
        if (!alarm.enabled) {
            cancel(alarm.id)
            return false
        }
        if (Build.VERSION.SDK_INT >= 31 && !alarmManager.canScheduleExactAlarms()) {
            return false
        }
        val triggerAtMillis = nextTriggerMillis(alarm) ?: return false
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntentFor(alarm.id),
        )
        return true
    }

    fun cancel(alarmId: Long) {
        alarmManager.cancel(pendingIntentFor(alarmId))
    }

    fun canScheduleExactAlarms(): Boolean =
        Build.VERSION.SDK_INT < 31 || alarmManager.canScheduleExactAlarms()

    private fun pendingIntentFor(alarmId: Long): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(EXTRA_ALARM_ID, alarmId)
        }
        return PendingIntent.getBroadcast(
            context,
            alarmId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun nextTriggerMillis(alarm: AlarmEntity): Long? {
        val parts = alarm.time.split(":")
        val hour = parts[0].toInt()
        val minute = parts[1].toInt()
        val now = LocalDateTime.now()
        for (dayOffset in 0..7) {
            val candidateDate = now.toLocalDate().plusDays(dayOffset.toLong())
            val candidateDateTime = candidateDate.atTime(hour, minute)
            if (!candidateDateTime.isAfter(now)) continue
            val dayChar = DayMatcher.todayChar(candidateDate)
            if (DayMatcher.matches(alarm.day, dayChar)) {
                return candidateDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            }
        }
        return null
    }

    companion object {
        const val EXTRA_ALARM_ID = "alarm_id"
    }
}
