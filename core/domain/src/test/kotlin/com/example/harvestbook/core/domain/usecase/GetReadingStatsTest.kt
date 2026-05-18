package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.time.Clock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class GetReadingStatsTest {

    private val zone = ZoneId.of("UTC")
    private val today = Instant.parse("2026-05-18T12:00:00Z")
    private val clock = Clock { today.toEpochMilli() }

    private fun sessionOn(daysAgo: Int, minutes: Int, id: Long): ReadingSession {
        val start = today.minusSeconds(daysAgo * 86_400L).toEpochMilli()
        return ReadingSession(
            id = id,
            bookId = null,
            packageName = "k",
            startEpochMs = start,
            endEpochMs = start + minutes * 60_000L,
            confirmed = true,
        )
    }

    @Test fun computesTodayMinutes_andHitGoal() = runTest {
        val repo = FakeSessionRepo().apply {
            insert(sessionOn(0, 35, 1))
        }
        val stats = GetReadingStats(repo, clock, zone)(goalMinutes = 30).first()
        assertEquals(35, stats.todayMinutes)
        assertTrue(stats.todayHitGoal)
        assertEquals(1, stats.currentStreak)
    }

    @Test fun currentStreak_countsConsecutiveHitsEndingToday() = runTest {
        val repo = FakeSessionRepo()
        repo.insert(sessionOn(0, 31, 1))  // today
        repo.insert(sessionOn(1, 40, 2))  // yesterday
        repo.insert(sessionOn(2, 35, 3))  // 2 days ago
        repo.insert(sessionOn(4, 60, 4))  // 4 days ago (gap)
        val stats = GetReadingStats(repo, clock, zone)(goalMinutes = 30).first()
        assertEquals(3, stats.currentStreak)
    }

    @Test fun currentStreak_countsBackFromYesterday_whenTodayNotYetHit() = runTest {
        val repo = FakeSessionRepo()
        repo.insert(sessionOn(0, 5, 1))   // today, under goal
        repo.insert(sessionOn(1, 40, 2))  // yesterday hit
        repo.insert(sessionOn(2, 35, 3))  // 2 days ago hit
        val stats = GetReadingStats(repo, clock, zone)(goalMinutes = 30).first()
        assertEquals(2, stats.currentStreak)
        assertFalse(stats.todayHitGoal)
    }

    @Test fun daysHitGoalLast30_excludesOlder() = runTest {
        val repo = FakeSessionRepo()
        repo.insert(sessionOn(0, 31, 1))
        repo.insert(sessionOn(15, 40, 2))
        repo.insert(sessionOn(40, 60, 3))  // outside 30d window
        val stats = GetReadingStats(repo, clock, zone)(goalMinutes = 30).first()
        assertEquals(2, stats.daysHitGoalLast30)
    }

    @Test fun aggregatesWeek_month_allTime() = runTest {
        val repo = FakeSessionRepo()
        repo.insert(sessionOn(0, 30, 1))   // today
        repo.insert(sessionOn(3, 20, 2))   // this week
        repo.insert(sessionOn(15, 40, 3))  // this month
        repo.insert(sessionOn(60, 25, 4))  // older
        val stats = GetReadingStats(repo, clock, zone)(goalMinutes = 30).first()
        assertEquals(50, stats.weekMinutes)         // 30 + 20
        assertEquals(90, stats.monthMinutes)        // 30 + 20 + 40
        assertEquals(115, stats.allTimeMinutes)     // + 25
    }
}
