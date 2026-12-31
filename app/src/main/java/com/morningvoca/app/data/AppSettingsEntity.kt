package com.morningvoca.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Single-row table (id is always 0) holding app-wide settings and stats. */
@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 0,
    val examDate: String? = null,
    val testTotal: Int = 0,
    val testCorrect: Int = 0,
    /** Comma-joined list of "yyyy-MM-dd" dates the app was opened on. */
    val visitDates: String = "",
    /** Word id of the most recently missed test/alarm answer, for the home screen card. */
    val lastWrongWordId: Long? = null,
)
