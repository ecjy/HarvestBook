package com.example.harvestbook.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.harvestbook.core.database.entity.ReadingSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingSessionDao {

    @Insert
    suspend fun insert(session: ReadingSessionEntity): Long

    @Update
    suspend fun update(session: ReadingSessionEntity)

    @Query("SELECT * FROM reading_sessions WHERE id = :id")
    suspend fun getById(id: Long): ReadingSessionEntity?

    @Query("SELECT * FROM reading_sessions WHERE bookId = :bookId ORDER BY startEpochMs DESC")
    fun observeForBook(bookId: Long): Flow<List<ReadingSessionEntity>>

    @Query(
        "SELECT * FROM reading_sessions " +
            "WHERE startEpochMs >= :startMs AND startEpochMs < :endMs " +
            "ORDER BY startEpochMs DESC"
    )
    fun observeForRange(startMs: Long, endMs: Long): Flow<List<ReadingSessionEntity>>

    @Query("SELECT * FROM reading_sessions WHERE confirmed = 0 ORDER BY startEpochMs DESC")
    fun observeUnconfirmed(): Flow<List<ReadingSessionEntity>>
}
