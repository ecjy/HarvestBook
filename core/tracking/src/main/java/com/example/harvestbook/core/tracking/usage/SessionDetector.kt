package com.example.harvestbook.core.tracking.usage

import com.example.harvestbook.core.domain.usecase.DetectedSession

enum class EventKind { FOREGROUND, BACKGROUND, SCREEN_ON, SCREEN_OFF }

data class UsageEvent(val packageName: String, val kind: EventKind, val timestampMs: Long)

class SessionDetector(
    private val trackedPackages: Set<String>,
    private val minDurationMs: Long = 0,
    private val mergeGapMs: Long = 5 * 60 * 1000L,
    private val requireScreenOn: Boolean = true,
) {
    fun detect(events: List<UsageEvent>): List<DetectedSession> {
        val sorted = events.sortedBy { it.timestampMs }
        val raw = rawSessions(sorted)
        val intersected = if (requireScreenOn) {
            val screenSpans = screenOnSpans(sorted)
            intersect(raw, screenSpans)
        } else raw
        return merge(intersected.filter { it.endEpochMs - it.startEpochMs >= minDurationMs })
    }

    private fun rawSessions(events: List<UsageEvent>): List<DetectedSession> {
        val openStart = HashMap<String, Long>()
        val out = mutableListOf<DetectedSession>()
        for (e in events) {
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
                else -> Unit
            }
        }
        return out
    }

    /**
     * Build the list of intervals during which the screen was interactive.
     * Assumes the screen is ON at the start of the event window (we can't see
     * earlier state). Each SCREEN_OFF closes the current interval; each
     * SCREEN_ON opens a new one. Open interval at end of stream is closed at
     * the last event timestamp.
     */
    private fun screenOnSpans(events: List<UsageEvent>): List<LongRange> {
        if (events.isEmpty()) return emptyList()
        val spans = mutableListOf<LongRange>()
        var onStart: Long? = events.first().timestampMs
        for (e in events) {
            when (e.kind) {
                EventKind.SCREEN_OFF -> {
                    val s = onStart
                    if (s != null && e.timestampMs > s) {
                        spans += s..e.timestampMs
                    }
                    onStart = null
                }
                EventKind.SCREEN_ON -> {
                    if (onStart == null) onStart = e.timestampMs
                }
                else -> Unit
            }
        }
        if (onStart != null) {
            val last = events.last().timestampMs
            if (last > onStart!!) spans += onStart!!..last
        }
        return spans
    }

    private fun intersect(sessions: List<DetectedSession>, spans: List<LongRange>): List<DetectedSession> {
        if (spans.isEmpty()) return emptyList()
        val out = mutableListOf<DetectedSession>()
        for (s in sessions) {
            for (span in spans) {
                val a = maxOf(s.startEpochMs, span.first)
                val b = minOf(s.endEpochMs, span.last)
                if (b > a) out += DetectedSession(s.packageName, a, b)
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
