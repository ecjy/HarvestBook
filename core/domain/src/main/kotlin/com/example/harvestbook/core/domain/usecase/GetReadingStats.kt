package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import com.example.harvestbook.core.domain.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class ReadingStats(
    val todayMinutes: Int,
    val goalMinutes: Int,
    val todayHitGoal: Boolean,
    val currentStreak: Int,
    val bestStreak: Int,
    val daysHitGoalLast30: Int,
    val weekMinutes: Int,
    val monthMinutes: Int,
    val allTimeMinutes: Int,
)

class GetReadingStats(
    private val sessions: ReadingSessionRepository,
    private val clock: Clock,
    private val zone: ZoneId = ZoneId.systemDefault(),
) {
    operator fun invoke(goalMinutes: Int): Flow<ReadingStats> {
        return sessions.observeForRange(Long.MIN_VALUE / 2, Long.MAX_VALUE / 2).map { all ->
            val today = LocalDate.ofInstant(Instant.ofEpochMilli(clock.nowMs()), zone)

            // Bucket minutes per day
            val perDay: Map<LocalDate, Int> = all.groupBy { s ->
                LocalDate.ofInstant(Instant.ofEpochMilli(s.startEpochMs), zone)
            }.mapValues { (_, list) ->
                (list.sumOf { it.endEpochMs - it.startEpochMs } / 60_000L).toInt()
            }

            val todayMin = perDay[today] ?: 0
            val weekStart = today.minusDays(6)
            val monthStart = today.minusDays(29)
            val weekMin = perDay.entries.filter { !it.key.isBefore(weekStart) && !it.key.isAfter(today) }
                .sumOf { it.value }
            val monthMin = perDay.entries.filter { !it.key.isBefore(monthStart) && !it.key.isAfter(today) }
                .sumOf { it.value }
            val allMin = perDay.values.sum()
            val hitGoalDates = perDay.filterValues { it >= goalMinutes }.keys.toSortedSet()

            // Current streak: consecutive days ending today (or yesterday if today not yet hit)
            var currentStreak = 0
            var cursor = today
            // If today hasn't hit, allow streak to count back from yesterday
            val startFrom = if (todayMin >= goalMinutes) today else today.minusDays(1)
            cursor = startFrom
            while (hitGoalDates.contains(cursor)) {
                currentStreak++
                cursor = cursor.minusDays(1)
            }

            // Best streak: longest run anywhere in history
            var bestStreak = 0
            if (hitGoalDates.isNotEmpty()) {
                var run = 1
                var prev = hitGoalDates.first()
                bestStreak = 1
                for (d in hitGoalDates.drop(1)) {
                    run = if (d == prev.plusDays(1)) run + 1 else 1
                    if (run > bestStreak) bestStreak = run
                    prev = d
                }
            }

            val thirtyStart = today.minusDays(29)
            val daysHit30 = hitGoalDates.count { !it.isBefore(thirtyStart) && !it.isAfter(today) }

            ReadingStats(
                todayMinutes = todayMin,
                goalMinutes = goalMinutes,
                todayHitGoal = todayMin >= goalMinutes,
                currentStreak = currentStreak,
                bestStreak = bestStreak,
                daysHitGoalLast30 = daysHit30,
                weekMinutes = weekMin,
                monthMinutes = monthMin,
                allTimeMinutes = allMin,
            )
        }
    }
}
