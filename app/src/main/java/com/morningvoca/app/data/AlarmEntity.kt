package com.morningvoca.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** day is "매일", "평일만", or a comma-joined list of 월/화/수/목/금/토/일. */
@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val time: String,
    val day: String,
    val questionCount: Int,
    val enabled: Boolean = true,
)
