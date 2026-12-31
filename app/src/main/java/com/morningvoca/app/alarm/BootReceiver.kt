package com.morningvoca.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.morningvoca.app.data.MorningVocaRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** AlarmManager alarms are cleared on reboot, so re-arm every enabled alarm. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = MorningVocaRepository(context.applicationContext)
                val scheduler = AlarmScheduler(context.applicationContext)
                repo.getEnabledAlarms().forEach { scheduler.schedule(it) }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
