package com.morningvoca.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {
    @Query("SELECT * FROM words ORDER BY sortOrder DESC, id DESC")
    fun observeAll(): Flow<List<Word>>

    @Query("SELECT * FROM words ORDER BY sortOrder DESC, id DESC")
    suspend fun getAll(): List<Word>

    @Query("SELECT COALESCE(MAX(sortOrder), 0) FROM words")
    suspend fun maxSortOrder(): Long

    @Query("SELECT COUNT(*) FROM words")
    suspend fun count(): Int

    @Insert
    suspend fun insertAll(words: List<Word>)

    @Insert
    suspend fun insert(word: Word): Long

    @Update
    suspend fun update(word: Word)

    @Query("UPDATE words SET starred = :starred WHERE id = :id")
    suspend fun setStarred(id: Long, starred: Boolean)

    @Query("DELETE FROM words")
    suspend fun deleteAll()

    @Query("DELETE FROM words WHERE id = :id")
    suspend fun delete(id: Long)
}
