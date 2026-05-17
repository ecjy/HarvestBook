package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.repository.BookRepository
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class LibraryEntry(
    val book: Book,
    val totalMs: Long,
    val sessionsCount: Int,
    val lastReadEpochMs: Long?,
)

class GetLibrary(
    private val books: BookRepository,
    private val sessions: ReadingSessionRepository,
) {
    operator fun invoke(): Flow<List<LibraryEntry>> =
        combine(
            books.observeAll(),
            sessions.observeForRange(Long.MIN_VALUE / 2, Long.MAX_VALUE / 2),
        ) { allBooks, allSessions ->
            val byBook = allSessions.filter { it.bookId != null }.groupBy { it.bookId!! }
            allBooks.map { book ->
                val list = byBook[book.id].orEmpty()
                LibraryEntry(
                    book = book,
                    totalMs = list.sumOf { it.endEpochMs - it.startEpochMs },
                    sessionsCount = list.size,
                    lastReadEpochMs = list.maxOfOrNull { it.endEpochMs },
                )
            }.sortedByDescending { it.totalMs }
        }
}
