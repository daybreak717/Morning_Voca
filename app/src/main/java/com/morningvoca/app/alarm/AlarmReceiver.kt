package com.morningvoca.app.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import com.morningvoca.app.data.MorningVocaRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private const val CHANNEL_ID = "alarm_channel"

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "onReceive called")
        val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
        Log.d(TAG, "alarmId=$alarmId")
        if (alarmId < 0) return

        val pendingResult = goAsync()
        val wakeLock = (context.applicationContext.getSystemService(Context.POWER_SERVICE) as PowerManager)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MorningVoca:AlarmWakeLock")
        wakeLock.acquire(10_000)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = MorningVocaRepository(context.applicationContext)
                val alarm = repo.getAlarm(alarmId)
                Log.d(TAG, "loaded alarm=$alarm")
                if (alarm != null && alarm.enabled) {
                    val words = repo.getAllWordsOnce()
                    val starred = words.filter { it.starred }
                    val pool = if (starred.size >= alarm.questionCount) starred else words
                    Log.d(TAG, "wordCount=${words.size} starredCount=${starred.size} poolSize=${pool.size}")
                    if (pool.isNotEmpty()) {
                        val selected = pool.shuffled().take(alarm.questionCount.coerceAtMost(pool.size))
                        val queue = buildRingQuestions(selected, words)
                        AlarmRingState.start(alarm.id, queue)
                        Log.d(TAG, "calling showFullScreenNotification")
                        showFullScreenNotification(context.applicationContext, alarm.id)
                        Log.d(TAG, "showFullScreenNotification returned")
                    }
                    // Recurring alarm: schedule its next occurrence now that this one fired.
                    AlarmScheduler(context.applicationContext).schedule(alarm)
                }
            } catch (e: Throwable) {
                Log.e(TAG, "error in alarm coroutine", e)
            } finally {
                wakeLock.release()
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val TAG = "AlarmReceiver"
    }

    private fun showFullScreenNotification(context: Context, alarmId: Long) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "알람", NotificationManager.IMPORTANCE_HIGH).apply {
                setSound(null, null) // AlarmRingActivity plays its own looping alarm sound
                enableVibration(false)
            }
            nm.createNotificationChannel(channel)
        }

        val fullScreenIntent = Intent(context, AlarmRingActivity::class.java).apply {
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            alarmId.toInt(),
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("모닝보카 알람")
            .setContentText("단어를 맞추고 알람을 꺼주세요")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setContentIntent(fullScreenPendingIntent)
            .setAutoCancel(true)
            .build()
        nm.notify(alarmId.toInt(), notification)
    }
}
