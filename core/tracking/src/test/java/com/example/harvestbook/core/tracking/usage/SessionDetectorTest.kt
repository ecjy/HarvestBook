package com.example.harvestbook.core.tracking.usage

import com.example.harvestbook.core.domain.usecase.DetectedSession
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionDetectorTest {

    private val tracked = setOf("com.amazon.kindle", "com.overdrive.mobile.android.libby")
    private val sut = SessionDetector(trackedPackages = tracked, minDurationMs = 30_000)

    private fun fg(pkg: String, t: Long) = UsageEvent(pkg, EventKind.FOREGROUND, t)
    private fun bg(pkg: String, t: Long) = UsageEvent(pkg, EventKind.BACKGROUND, t)

    @Test fun pairsForegroundWithBackground() {
        val out = sut.detect(listOf(
            fg("com.amazon.kindle", 1_000),
            bg("com.amazon.kindle", 61_000),
        ))
        assertEquals(listOf(DetectedSession("com.amazon.kindle", 1_000, 61_000)), out)
    }

    @Test fun ignoresUntrackedPackages() {
        val out = sut.detect(listOf(
            fg("com.spotify.music", 1_000),
            bg("com.spotify.music", 61_000),
        ))
        assertEquals(emptyList<DetectedSession>(), out)
    }

    @Test fun discardsShortSessions() {
        val out = sut.detect(listOf(
            fg("com.amazon.kindle", 1_000),
            bg("com.amazon.kindle", 5_000),
        ))
        assertEquals(emptyList<DetectedSession>(), out)
    }

    @Test fun discardsUnpairedForeground() {
        val out = sut.detect(listOf(
            fg("com.amazon.kindle", 1_000),
        ))
        assertEquals(emptyList<DetectedSession>(), out)
    }

    @Test fun handlesInterleavedApps() {
        val out = sut.detect(listOf(
            fg("com.amazon.kindle", 1_000),
            fg("com.overdrive.mobile.android.libby", 2_000),
            bg("com.amazon.kindle", 2_000),
            bg("com.overdrive.mobile.android.libby", 65_000),
        ))
        assertEquals(
            listOf(DetectedSession("com.overdrive.mobile.android.libby", 2_000, 65_000)),
            out,
        )
    }
}
