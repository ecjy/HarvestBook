package com.example.harvestbook.core.tracking.usage

import com.example.harvestbook.core.domain.usecase.DetectedSession
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionDetectorTest {

    private val tracked = setOf("com.amazon.kindle", "com.overdrive.mobile.android.libby")
    private val sut = SessionDetector(trackedPackages = tracked, minDurationMs = 30_000)

    private fun fg(pkg: String, t: Long) = UsageEvent(pkg, EventKind.FOREGROUND, t)
    private fun bg(pkg: String, t: Long) = UsageEvent(pkg, EventKind.BACKGROUND, t)
    private fun screenOn(t: Long) = UsageEvent("android", EventKind.SCREEN_ON, t)
    private fun screenOff(t: Long) = UsageEvent("android", EventKind.SCREEN_OFF, t)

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

    @Test fun mergesShortGapSameApp() {
        val merger = SessionDetector(trackedPackages = tracked, minDurationMs = 0, mergeGapMs = 60_000)
        val out = merger.detect(listOf(
            fg("com.amazon.kindle", 1_000),
            bg("com.amazon.kindle", 10_000),
            fg("com.amazon.kindle", 30_000), // 20s gap < 60s
            bg("com.amazon.kindle", 40_000),
        ))
        assertEquals(listOf(DetectedSession("com.amazon.kindle", 1_000, 40_000)), out)
    }

    @Test fun doesNotMergeLongGap() {
        val merger = SessionDetector(trackedPackages = tracked, minDurationMs = 0, mergeGapMs = 10_000)
        val out = merger.detect(listOf(
            fg("com.amazon.kindle", 1_000),
            bg("com.amazon.kindle", 5_000),
            fg("com.amazon.kindle", 100_000), // 95s gap > 10s
            bg("com.amazon.kindle", 110_000),
        ))
        assertEquals(
            listOf(
                DetectedSession("com.amazon.kindle", 1_000, 5_000),
                DetectedSession("com.amazon.kindle", 100_000, 110_000),
            ),
            out,
        )
    }

    @Test fun trimsTimeWhenScreenGoesOffMidSession() {
        val merger = SessionDetector(
            trackedPackages = tracked,
            minDurationMs = 0,
            mergeGapMs = 0,
            requireScreenOn = true,
        )
        val out = merger.detect(listOf(
            fg("com.amazon.kindle", 1_000),
            screenOff(10_000),
            screenOn(50_000),
            bg("com.amazon.kindle", 70_000),
        ))
        // Two interactive sub-spans: [1000, 10000] and [50000, 70000]
        // mergeGap=0 keeps them separate
        assertEquals(
            listOf(
                DetectedSession("com.amazon.kindle", 1_000, 10_000),
                DetectedSession("com.amazon.kindle", 50_000, 70_000),
            ),
            out,
        )
    }

    @Test fun discardsSessionEntirelyWhenScreenOff() {
        val merger = SessionDetector(
            trackedPackages = tracked,
            minDurationMs = 0,
            requireScreenOn = true,
        )
        val out = merger.detect(listOf(
            screenOff(500),
            fg("com.amazon.kindle", 1_000),
            bg("com.amazon.kindle", 60_000),
            screenOn(70_000),
        ))
        // Screen was off for the entire session
        assertEquals(emptyList<DetectedSession>(), out)
    }

    @Test fun keepsSessionWhenScreenAlwaysOn() {
        val merger = SessionDetector(
            trackedPackages = tracked,
            minDurationMs = 0,
            requireScreenOn = true,
        )
        val out = merger.detect(listOf(
            screenOn(500),
            fg("com.amazon.kindle", 1_000),
            bg("com.amazon.kindle", 60_000),
        ))
        assertEquals(
            listOf(DetectedSession("com.amazon.kindle", 1_000, 60_000)),
            out,
        )
    }

    @Test fun doesNotMergeAcrossDifferentApps() {
        val merger = SessionDetector(trackedPackages = tracked, minDurationMs = 0, mergeGapMs = 60_000)
        val out = merger.detect(listOf(
            fg("com.amazon.kindle", 1_000),
            bg("com.amazon.kindle", 10_000),
            fg("com.overdrive.mobile.android.libby", 15_000),
            bg("com.overdrive.mobile.android.libby", 25_000),
        ))
        assertEquals(
            listOf(
                DetectedSession("com.amazon.kindle", 1_000, 10_000),
                DetectedSession("com.overdrive.mobile.android.libby", 15_000, 25_000),
            ),
            out,
        )
    }
}
