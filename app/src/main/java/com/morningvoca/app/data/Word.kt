package com.morningvoca.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class Word(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val english: String,
    val meaning: String,
    val pos: String,
    val starred: Boolean = false,
    val synonyms: List<String> = emptyList(),
    /** Lower sortOrder shows first; new words get a value below the current minimum. */
    val sortOrder: Long = 0,
)
