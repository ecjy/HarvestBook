package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.time.Clock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class GetTodaySummaryTest {

    private val zone = ZoneId.of("UTC")
    private val nowInstant = Instant.parse("2026-05-17T10:00:00Z")
    private val clock = Clock { nowInstant.toEpochMilli() }

    @Test fun groupsTodayByBook_withTotals() = runTest {
        val sessions = FakeSessionRepo()
        val books = FakeBookRepo().apply {
            put(Book(id = 1, title = "Dune", author = "Frank", createdAt = 0))
            put(Book(id = 2, title = "Hail Mary", author = "Andy", createdAt = 0))
        }
        val todayStart = Instant.parse("2026-05-17T07:00:00Z").toEpochMilli()
        sessions.insert(ReadingSession(0, 1, "k", todayStart, todayStart + 60_000, true))
        sessions.insert(ReadingSession(0, 1, "k", todayStart + 70_000, todayStart + 130_000, true))
        sessions.insert(ReadingSession(0, 2, "k", todayStart + 200_000, todayStart + 260_000, true))
        sessions.insert(ReadingSession(0, null, "k", todayStart + 300_000, todayStart + 360_000, false))

        val sut = GetTodaySummary(sessions, books, clock, zone)
        val out = sut().first()

        assertEquals(240_000L, out.totalDurationMs)
        assertEquals(1, out.unattributedCount)
        assertEquals(2, out.byBook.size)
    }
}
