package com.morningvoca.app.domain

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/** Ported from the streak/D-day calculation in the HTML prototype. */
object DateUtils {
    private val formatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun todayString(): String = LocalDate.now().format(formatter)

    fun computeStreak(visitDatesCsv: String): Int {
        val dates = visitDatesCsv.split(",").filter { it.isNotBlank() }.toSet()
        var streak = 0
        var cursor = LocalDate.now()
        while (dates.contains(cursor.format(formatter))) {
            streak += 1
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    fun examDDay(examDate: String?): Long? {
        if (examDate.isNullOrEmpty()) return null
        val target = LocalDate.parse(examDate, formatter)
        return ChronoUnit.DAYS.between(LocalDate.now(), target)
    }

    fun examDDayLabel(examDate: String?): String {
        val d = examDDay(examDate) ?: return "미설정"
        return when {
            d > 0 -> "D-$d"
            d == 0L -> "D-DAY"
            else -> "D+${-d}"
        }
    }
}
