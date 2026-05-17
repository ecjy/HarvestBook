package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.repository.BookRepository
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import com.example.harvestbook.core.domain.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class BookSummary(val book: Book, val totalDurationMs: Long, val sessions: List<ReadingSession>)

data class TodaySummary(
    val totalDurationMs: Long,
    val byBook: List<BookSummary>,
    val unattributedCount: Int,
    val unattributedSessions: List<ReadingSession>,
    val confirmedSessions: List<ReadingSession>,
)

class GetTodaySummary(
    private val sessions: ReadingSessionRepository,
    private val books: BookRepository,
    private val clock: Clock,
    private val zone: ZoneId = ZoneId.systemDefault(),
) {
    operator fun invoke(): Flow<TodaySummary> {
        val today = LocalDate.ofInstant(Instant.ofEpochMilli(clock.nowMs()), zone)
        val startMs = today.atStartOfDay(zone).toInstant().toEpochMilli()
        val endMs = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return combine(
            sessions.observeForRange(startMs, endMs),
            books.observeAll(),
        ) { list, allBooks ->
            val byId = allBooks.associateBy { it.id }
            val total = list.sumOf { it.durationMs }
            val confirmed = list.filter { it.confirmed }
            val unattributed = list.filter { !it.confirmed }
            val byBook = confirmed
                .filter { it.bookId != null }
                .groupBy { it.bookId!! }
                .mapNotNull { (id, ss) ->
                    byId[id]?.let { b -> BookSummary(b, ss.sumOf { it.durationMs }, ss) }
                }
            TodaySummary(
                totalDurationMs = total,
                byBook = byBook,
                unattributedCount = unattributed.size,
                unattributedSessions = unattributed,
                confirmedSessions = confirmed,
            )
        }
    }
}
