package com.morningvoca.app.domain

import java.time.DayOfWeek
import java.time.LocalDate

/** Ported from the alarm day-matching logic in the HTML prototype. */
object DayMatcher {
    val allDays = listOf("월", "화", "수", "목", "금", "토", "일")
    val weekdayChars = setOf("월", "화", "수", "목", "금")

    private val dayChars = mapOf(
        DayOfWeek.MONDAY to "월",
        DayOfWeek.TUESDAY to "화",
        DayOfWeek.WEDNESDAY to "수",
        DayOfWeek.THURSDAY to "목",
        DayOfWeek.FRIDAY to "금",
        DayOfWeek.SATURDAY to "토",
        DayOfWeek.SUNDAY to "일",
    )

    fun todayChar(date: LocalDate = LocalDate.now()): String = dayChars.getValue(date.dayOfWeek)

    fun matches(label: String, todayChar: String = todayChar()): Boolean = when (label) {
        "매일" -> true
        "평일만" -> todayChar in weekdayChars
        else -> label.split(",").contains(todayChar)
    }

    fun labelFor(selectedDays: Set<String>): String = when {
        selectedDays.size == allDays.size && selectedDays.containsAll(allDays) -> "매일"
        selectedDays == weekdayChars -> "평일만"
        else -> allDays.filter { it in selectedDays }.joinToString(",")
    }

    fun daysFor(label: String): Set<String> = when (label) {
        "매일" -> allDays.toSet()
        "평일만" -> weekdayChars
        else -> label.split(",").filter { it.isNotBlank() }.toSet()
    }
}
