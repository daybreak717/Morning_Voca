package com.morningvoca.app.alarm

import com.morningvoca.app.data.Word
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class RingFeedback(val correct: Boolean, val meaning: String)

/** A single alarm question: the word to name, plus 3 shuffled meaning choices (one correct). */
data class RingQuestion(val word: Word, val choices: List<String>)

data class RingSession(
    val alarmId: Long,
    val queue: List<RingQuestion>,
    val index: Int = 0,
    val feedback: RingFeedback? = null,
)

/** Builds one multiple-choice question per word in [pool], drawing 2 distractor meanings per
 * question from [allWords] so the wrong choices are real (different) meanings from the deck. */
fun buildRingQuestions(pool: List<Word>, allWords: List<Word>): List<RingQuestion> {
    return pool.map { word ->
        val distractorPool = allWords.filter { it.id != word.id && it.meaning != word.meaning }
        val distractors = distractorPool.shuffled().take(2).map { it.meaning }
        val choices = (distractors + word.meaning).shuffled()
        RingQuestion(word, choices)
    }
}

/**
 * In-memory hand-off between AlarmReceiver (which builds the question queue)
 * and AlarmRingActivity (which renders it). Both run in the same process, so
 * a StateFlow singleton is simpler than round-tripping through an Intent.
 */
object AlarmRingState {
    private val _session = MutableStateFlow<RingSession?>(null)
    val session: StateFlow<RingSession?> = _session

    fun start(alarmId: Long, queue: List<RingQuestion>) {
        _session.value = RingSession(alarmId, queue)
    }

    fun update(transform: (RingSession) -> RingSession) {
        _session.value = _session.value?.let(transform)
    }

    fun clear() {
        _session.value = null
    }
}
