package com.morningvoca.app

import android.content.Context
import com.morningvoca.app.alarm.AlarmScheduler
import com.morningvoca.app.data.AlarmEntity
import com.morningvoca.app.data.AppSettingsEntity
import com.morningvoca.app.data.MorningVocaRepository
import com.morningvoca.app.data.Word
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Plain state holder shared across screens (no androidx ViewModel dependency
 * needed for an app this size). Owns the repository and exposes reactive
 * Room-backed state plus the actions screens can trigger.
 */
class AppViewModel(context: Context) {
    private val appContext = context.applicationContext
    private val repository = MorningVocaRepository(appContext)
    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    val words: StateFlow<List<Word>> =
        repository.observeWords().stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyList())
    val alarms: StateFlow<List<AlarmEntity>> =
        repository.observeAlarms().stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyList())
    val settings: StateFlow<AppSettingsEntity?> =
        repository.observeSettings().stateIn(scope, SharingStarted.WhileSubscribed(5000), null)

    init {
        scope.launch {
            repository.ensureSeeded()
            repository.recordTodayVisit()
        }
    }

    fun addWord(english: String, meaning: String, pos: String) {
        scope.launch { repository.addWord(english, meaning, pos) }
    }

    fun toggleStar(word: Word) {
        scope.launch { repository.toggleStar(word) }
    }

    fun updateWord(word: Word) {
        scope.launch { repository.updateWord(word) }
    }

    fun deleteWord(id: Long) {
        scope.launch { repository.deleteWord(id) }
    }

    fun resetAll() {
        scope.launch {
            repository.resetWords()
            repository.resetStats()
        }
    }

    fun setExamDate(date: String?) {
        scope.launch { repository.setExamDate(date) }
    }

    fun recordAnswer(correct: Boolean, word: Word? = null) {
        scope.launch { repository.recordAnswer(correct, word) }
    }

    fun addAlarm(time: String, day: String, count: Int) {
        val scheduler = AlarmScheduler(appContext)
        scope.launch {
            val id = repository.addAlarm(time, day, count)
            repository.getAlarm(id)?.let { scheduler.schedule(it) }
        }
    }

    fun updateAlarm(alarm: AlarmEntity) {
        val scheduler = AlarmScheduler(appContext)
        scope.launch {
            repository.updateAlarm(alarm)
            scheduler.schedule(alarm)
        }
    }

    fun deleteAlarm(id: Long) {
        val scheduler = AlarmScheduler(appContext)
        scope.launch {
            repository.deleteAlarm(id)
            scheduler.cancel(id)
        }
    }

    fun toggleAlarmEnabled(alarm: AlarmEntity) {
        val scheduler = AlarmScheduler(appContext)
        val updated = alarm.copy(enabled = !alarm.enabled)
        scope.launch {
            repository.setAlarmEnabled(alarm.id, updated.enabled)
            if (updated.enabled) scheduler.schedule(updated) else scheduler.cancel(updated.id)
        }
    }

    suspend fun wordsSnapshot(): List<Word> = repository.getAllWordsOnce()
}
