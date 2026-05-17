package com.example.harvestbook.core.tracking.usage

import com.example.harvestbook.core.domain.usecase.DetectedSession

enum class EventKind { FOREGROUND, BACKGROUND }

data class UsageEvent(val packageName: String, val kind: EventKind, val timestampMs: Long)

class SessionDetector(
    private val trackedPackages: Set<String>,
    private val minDurationMs: Long = 0,
    private val mergeGapMs: Long = 5 * 60 * 1000L,
) {
    fun detect(events: List<UsageEvent>): List<DetectedSession> {
        val raw = rawSessions(events)
        return merge(raw)
    }

    private fun rawSessions(events: List<UsageEvent>): List<DetectedSession> {
        val openStart = HashMap<String, Long>()
        val out = mutableListOf<DetectedSession>()
        for (e in events.sortedBy { it.timestampMs }) {
            if (e.packageName !in trackedPackages) continue
            when (e.kind) {
                EventKind.FOREGROUND -> {
                    if (openStart[e.packageName] == null) openStart[e.packageName] = e.timestampMs
                }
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

    private fun merge(raw: List<DetectedSession>): List<DetectedSession> {
        if (raw.isEmpty()) return raw
        val sorted = raw.sortedBy { it.startEpochMs }
        val out = mutableListOf<DetectedSession>()
        var current = sorted[0]
        for (i in 1 until sorted.size) {
            val next = sorted[i]
            val sameApp = next.packageName == current.packageName
            val gap = next.startEpochMs - current.endEpochMs
            if (sameApp && gap in 0..mergeGapMs) {
                current = current.copy(endEpochMs = maxOf(current.endEpochMs, next.endEpochMs))
            } else {
                out += current
                current = next
            }
        }
        out += current
        return out
    }
}
