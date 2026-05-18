package com.example.harvestbook.sync

import android.util.Log
import com.example.harvestbook.core.domain.repository.BookRepository
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import com.example.harvestbook.core.domain.repository.TrackedAppRepository
import com.example.harvestbook.core.domain.time.Clock
import com.example.harvestbook.core.domain.usecase.ReconcileSessions
import com.example.harvestbook.core.tracking.notification.AttributionNotifier
import com.example.harvestbook.core.tracking.permission.UsagePermissionChecker
import com.example.harvestbook.core.tracking.usage.SessionDetector
import com.example.harvestbook.core.tracking.usage.UsageStatsReader
import kotlinx.coroutines.flow.first

/**
 * Foreground reconciliation runner. Called from MainActivity.onResume and from
 * the screen-off receiver so the attribution notification surfaces close to
 * real-time even when Samsung freezes WorkManager in the background.
 */
class Reconciler(
    private val usageReader: UsageStatsReader,
    private val trackedApps: TrackedAppRepository,
    private val sessionRepo: ReadingSessionRepository,
    private val bookRepo: BookRepository,
    private val reconcile: ReconcileSessions,
    private val notifier: AttributionNotifier,
    private val permission: UsagePermissionChecker,
    private val clock: Clock,
) {
    /** Returns the number of newly-inserted sessions; -1 if permission missing. */
    suspend fun runOnce(notifyNew: Boolean = false): Int {
        if (!permission.isGranted()) return -1
        val now = clock.nowMs()
        val from = now - 24L * 60 * 60 * 1000
        val tracked = trackedApps.observeEnabled().first().map { it.packageName }.toSet()
        if (tracked.isEmpty()) return 0
        val detector = SessionDetector(trackedPackages = tracked)
        val events = usageReader.readEventsBetween(from, now)
        val detected = detector.detect(events)
        val inserted = reconcile(detected)
        Log.i("HarvestBook", "Reconciler: ${events.size} events, ${detected.size} sessions, $inserted new")

        if (notifyNew) {
            // Re-notify every currently-unattributed session so the shade always
            // reflects what's outstanding. Using sessionId as the notification ID
            // means existing notifications get updated in-place rather than spammed.
            val unattributed = sessionRepo.observeUnconfirmed().first()
            unattributed.forEach { s ->
                val bookTitle = s.bookId?.let { bookRepo.getById(it)?.title }
                notifier.notify(
                    sessionId = s.id,
                    packageName = s.packageName,
                    durationMs = s.endEpochMs - s.startEpochMs,
                    bookTitle = bookTitle,
                )
            }
        }
        return inserted
    }
}
