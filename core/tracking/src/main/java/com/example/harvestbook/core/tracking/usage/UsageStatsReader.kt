package com.example.harvestbook.core.tracking.usage

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context

class UsageStatsReader(private val context: Context) {
    fun readEventsBetween(startMs: Long, endMs: Long): List<UsageEvent> {
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val raw = usm.queryEvents(startMs, endMs)
        val out = mutableListOf<UsageEvent>()
        val cursor = UsageEvents.Event()
        while (raw.hasNextEvent()) {
            raw.getNextEvent(cursor)
            val kind = when (cursor.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND -> EventKind.FOREGROUND
                UsageEvents.Event.MOVE_TO_BACKGROUND -> EventKind.BACKGROUND
                else -> continue
            }
            out += UsageEvent(cursor.packageName, kind, cursor.timeStamp)
        }
        return out
    }
}
