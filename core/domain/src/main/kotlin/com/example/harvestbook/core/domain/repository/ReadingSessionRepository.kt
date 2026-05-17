package com.example.harvestbook.core.domain.repository

import com.example.harvestbook.core.domain.model.ReadingSession
import kotlinx.coroutines.flow.Flow

interface ReadingSessionRepository {
    suspend fun insert(session: ReadingSession): Long
    suspend fun update(session: ReadingSession)
    suspend fun getById(id: Long): ReadingSession?
    fun observeForRange(startMs: Long, endMs: Long): Flow<List<ReadingSession>>
    fun observeForBook(bookId: Long): Flow<List<ReadingSession>>
    fun observeUnconfirmed(): Flow<List<ReadingSession>>
}
