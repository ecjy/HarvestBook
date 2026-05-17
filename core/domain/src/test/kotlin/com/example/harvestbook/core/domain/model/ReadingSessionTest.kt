package com.example.harvestbook.core.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ReadingSessionTest {
    @Test fun durationMs_isEndMinusStart() {
        val s = ReadingSession(
            id = 1L, bookId = null, packageName = "com.amazon.kindle",
            startEpochMs = 1_000L, endEpochMs = 1_500L, confirmed = false
        )
        assertEquals(500L, s.durationMs)
    }
}
