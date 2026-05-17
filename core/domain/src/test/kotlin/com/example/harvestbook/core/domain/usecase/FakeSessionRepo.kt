package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeSessionRepo : ReadingSessionRepository {
    private val state = MutableStateFlow<List<ReadingSession>>(emptyList())
    val all: List<ReadingSession> get() = state.value
    private var nextId = 1L

    override suspend fun insert(session: ReadingSession): Long {
        val withId = session.copy(id = nextId++)
        state.value = state.value + withId
        return withId.id
    }
    override suspend fun update(session: ReadingSession) {
        state.value = state.value.map { if (it.id == session.id) session else it }
    }
    override suspend fun getById(id: Long): ReadingSession? = state.value.find { it.id == id }
    override fun observeForRange(startMs: Long, endMs: Long): Flow<List<ReadingSession>> =
        state.map { it.filter { s -> s.startEpochMs < endMs && s.endEpochMs > startMs } }
    override fun observeForBook(bookId: Long): Flow<List<ReadingSession>> =
        state.map { it.filter { s -> s.bookId == bookId } }
    override fun observeUnconfirmed(): Flow<List<ReadingSession>> =
        state.map { it.filter { s -> !s.confirmed } }
}
