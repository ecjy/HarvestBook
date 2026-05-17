package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import kotlinx.coroutines.flow.first

data class DetectedSession(
    val packageName: String,
    val startEpochMs: Long,
    val endEpochMs: Long,
)

class ReconcileSessions(
    private val sessions: ReadingSessionRepository,
) {
    /** Returns count of newly-inserted sessions. */
    suspend operator fun invoke(detected: List<DetectedSession>): Int {
        if (detected.isEmpty()) return 0
        val windowStart = detected.minOf { it.startEpochMs }
        val windowEnd = detected.maxOf { it.endEpochMs }
        val existing = sessions
            .observeForRange(windowStart - 1, windowEnd + 1)
            .first()
        val existingKey: Set<Triple<String, Long, Long>> = existing
            .map { Triple(it.packageName, it.startEpochMs, it.endEpochMs) }
            .toSet()

        var inserted = 0
        for (d in detected) {
            val key = Triple(d.packageName, d.startEpochMs, d.endEpochMs)
            if (key in existingKey) continue
            sessions.insert(
                ReadingSession(
                    id = 0L,
                    bookId = null,
                    packageName = d.packageName,
                    startEpochMs = d.startEpochMs,
                    endEpochMs = d.endEpochMs,
                    confirmed = false,
                )
            )
            inserted++
        }
        return inserted
    }
}
