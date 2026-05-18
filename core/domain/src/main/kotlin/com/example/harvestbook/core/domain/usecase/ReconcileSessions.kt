package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.repository.AppStateRepository
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import kotlinx.coroutines.flow.first

data class DetectedSession(
    val packageName: String,
    val startEpochMs: Long,
    val endEpochMs: Long,
)

class ReconcileSessions(
    private val sessions: ReadingSessionRepository,
    private val appState: AppStateRepository,
) {
    /** Returns count of newly-inserted sessions. */
    suspend operator fun invoke(detected: List<DetectedSession>): Int {
        if (detected.isEmpty()) return 0
        val windowStart = detected.minOf { it.startEpochMs }
        val windowEnd = detected.maxOf { it.endEpochMs }
        val existing = sessions
            .observeForRange(windowStart - 1, windowEnd + 1)
            .first()
        val byStart: Map<Pair<String, Long>, ReadingSession> = existing
            .associateBy { it.packageName to it.startEpochMs }

        var inserted = 0
        for (d in detected) {
            val key = d.packageName to d.startEpochMs
            val match = byStart[key]
            if (match != null) {
                // Same session re-detected; update end if extended and not yet confirmed.
                if (!match.confirmed && d.endEpochMs > match.endEpochMs) {
                    sessions.update(match.copy(endEpochMs = d.endEpochMs))
                }
                continue
            }
            // Pre-assign the last known book in this app (set when user tapped
            // "Open in [App]" or last attributed a session in that app). User still
            // confirms via the attribution sheet.
            val preAssigned = appState.getLastBookId(d.packageName)
            sessions.insert(
                ReadingSession(
                    id = 0L,
                    bookId = preAssigned,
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
