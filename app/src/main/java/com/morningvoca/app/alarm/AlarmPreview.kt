package com.morningvoca.app.alarm

import android.content.Context
import android.content.Intent
import com.morningvoca.app.data.AlarmEntity
import com.morningvoca.app.data.Word

/** Launches the ring screen immediately for the "🔔 미리듣기" preview button. */
fun previewAlarm(context: Context, alarm: AlarmEntity, allWords: List<Word>) {
    val starred = allWords.filter { it.starred }
    val pool = if (starred.size >= alarm.questionCount) starred else allWords
    if (pool.isEmpty()) return
    val selected = pool.shuffled().take(alarm.questionCount.coerceAtMost(pool.size))
    val queue = buildRingQuestions(selected, allWords)
    AlarmRingState.start(alarm.id, queue)
    val intent = Intent(context, AlarmRingActivity::class.java).apply {
        putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarm.id)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
    }
    context.startActivity(intent)
}
