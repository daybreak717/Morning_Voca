package com.morningvoca.app.data

import android.content.Context
import com.morningvoca.app.domain.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MorningVocaRepository(context: Context) {
    private val db = AppDatabase.get(context)
    private val wordDao = db.wordDao()
    private val alarmDao = db.alarmDao()
    private val settingsDao = db.settingsDao()

    fun observeWords(): Flow<List<Word>> = wordDao.observeAll()
    fun observeAlarms(): Flow<List<AlarmEntity>> = alarmDao.observeAll()
    fun observeSettings(): Flow<AppSettingsEntity?> = settingsDao.observe()

    suspend fun ensureSeeded() {
        if (wordDao.count() == 0) {
            wordDao.insertAll(SeedWords.build())
        }
        if (settingsDao.get() == null) {
            settingsDao.upsert(AppSettingsEntity())
        }
    }

    suspend fun recordTodayVisit() {
        val settings = settingsDao.get() ?: AppSettingsEntity()
        val today = DateUtils.todayString()
        val dates = settings.visitDates.split(",").filter { it.isNotBlank() }
        if (today !in dates) {
            settingsDao.upsert(settings.copy(visitDates = (dates + today).joinToString(",")))
        }
    }

    suspend fun addWord(english: String, meaning: String, pos: String) {
        val nextOrder = wordDao.maxSortOrder() + 1
        wordDao.insert(Word(english = english, meaning = meaning, pos = pos, sortOrder = nextOrder))
    }

    suspend fun toggleStar(word: Word) = wordDao.setStarred(word.id, !word.starred)

    suspend fun updateWord(word: Word) = wordDao.update(word)

    suspend fun deleteWord(id: Long) = wordDao.delete(id)

    suspend fun resetWords() = wordDao.deleteAll()

    suspend fun recordAnswer(correct: Boolean, word: Word? = null) {
        val settings = settingsDao.get() ?: AppSettingsEntity()
        settingsDao.upsert(
            settings.copy(
                testTotal = settings.testTotal + 1,
                testCorrect = settings.testCorrect + if (correct) 1 else 0,
                lastWrongWordId = if (!correct && word != null) word.id else settings.lastWrongWordId,
            )
        )
    }

    suspend fun setExamDate(examDate: String?) {
        val settings = settingsDao.get() ?: AppSettingsEntity()
        settingsDao.upsert(settings.copy(examDate = examDate))
    }

    suspend fun resetStats() {
        val settings = settingsDao.get() ?: AppSettingsEntity()
        settingsDao.upsert(settings.copy(testTotal = 0, testCorrect = 0, examDate = null, lastWrongWordId = null))
    }

    suspend fun getAlarm(id: Long): AlarmEntity? = alarmDao.getById(id)
    suspend fun getEnabledAlarms(): List<AlarmEntity> = alarmDao.getEnabled()
    suspend fun getAllWordsOnce(): List<Word> = wordDao.getAll()

    suspend fun addAlarm(time: String, day: String, questionCount: Int): Long =
        alarmDao.insert(AlarmEntity(time = time, day = day, questionCount = questionCount))

    suspend fun updateAlarm(alarm: AlarmEntity) = alarmDao.update(alarm)
    suspend fun deleteAlarm(id: Long) = alarmDao.delete(id)
    suspend fun setAlarmEnabled(id: Long, enabled: Boolean) = alarmDao.setEnabled(id, enabled)
}
