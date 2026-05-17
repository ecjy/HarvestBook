package com.example.harvestbook.core.database.repository

import com.example.harvestbook.core.database.dao.ReadingSessionDao
import com.example.harvestbook.core.database.mapper.toDomain
import com.example.harvestbook.core.database.mapper.toEntity
import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomReadingSessionRepository(private val dao: ReadingSessionDao) : ReadingSessionRepository {
    override suspend fun insert(session: ReadingSession): Long = dao.insert(session.toEntity())

    override suspend fun update(session: ReadingSession) = dao.update(session.toEntity())

    override suspend fun getById(id: Long): ReadingSession? = dao.getById(id)?.toDomain()

    override fun observeForRange(startMs: Long, endMs: Long): Flow<List<ReadingSession>> =
        dao.observeForRange(startMs, endMs).map { list -> list.map { it.toDomain() } }

    override fun observeForBook(bookId: Long): Flow<List<ReadingSession>> =
        dao.observeForBook(bookId).map { list -> list.map { it.toDomain() } }

    override fun observeUnconfirmed(): Flow<List<ReadingSession>> =
        dao.observeUnconfirmed().map { list -> list.map { it.toDomain() } }
}
