package com.example.harvestbook.core.tracking.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.harvestbook.core.domain.repository.TrackedAppRepository
import com.example.harvestbook.core.domain.time.Clock
import com.example.harvestbook.core.domain.usecase.ReconcileSessions
import com.example.harvestbook.core.tracking.usage.SessionDetector
import com.example.harvestbook.core.tracking.usage.UsageStatsReader
import kotlinx.coroutines.flow.first

class ReconciliationWorker(
    appContext: Context,
    params: WorkerParameters,
    private val reader: UsageStatsReader,
    private val trackedApps: TrackedAppRepository,
    private val reconcile: ReconcileSessions,
    private val clock: Clock,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val now = clock.nowMs()
        val from = now - 24L * 60 * 60 * 1000
        val tracked = trackedApps.observeEnabled().first().map { it.packageName }.toSet()
        if (tracked.isEmpty()) return Result.success()

        val detector = SessionDetector(trackedPackages = tracked)
        val events = reader.readEventsBetween(from, now)
        val detected = detector.detect(events)
        reconcile(detected)
        return Result.success()
    }
}
