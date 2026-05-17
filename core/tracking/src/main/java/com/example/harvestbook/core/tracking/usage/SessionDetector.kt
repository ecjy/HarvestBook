package com.example.harvestbook.core.tracking.usage

import com.example.harvestbook.core.domain.usecase.DetectedSession

enum class EventKind { FOREGROUND, BACKGROUND }

data class UsageEvent(val packageName: String, val kind: EventKind, val timestampMs: Long)

class SessionDetector(
    private val trackedPackages: Set<String>,
    private val minDurationMs: Long = 30_000,
) {
    fun detect(events: List<UsageEvent>): List<DetectedSession> {
        val openStart = HashMap<String, Long>()
        val out = mutableListOf<DetectedSession>()
        for (e in events.sortedBy { it.timestampMs }) {
            if (e.packageName !in trackedPackages) continue
            when (e.kind) {
                EventKind.FOREGROUND -> openStart[e.packageName] = e.timestampMs
                EventKind.BACKGROUND -> {
                    val start = openStart.remove(e.packageName) ?: continue
                    val duration = e.timestampMs - start
                    if (duration >= minDurationMs) {
                        out += DetectedSession(e.packageName, start, e.timestampMs)
                    }
                }
            }
        }
        return out
    }
}
