package com.example.harvestbook.core.tracking.worker

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import com.example.harvestbook.core.domain.repository.TrackedAppRepository
import com.example.harvestbook.core.domain.time.Clock
import com.example.harvestbook.core.domain.usecase.ReconcileSessions
import com.example.harvestbook.core.tracking.notification.AttributionNotifier
import com.example.harvestbook.core.tracking.usage.UsageStatsReader

class ReconciliationWorkerFactory(
    private val reader: UsageStatsReader,
    private val trackedApps: TrackedAppRepository,
    private val sessions: ReadingSessionRepository,
    private val reconcile: ReconcileSessions,
    private val notifier: AttributionNotifier,
    private val clock: Clock,
) : WorkerFactory() {
    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters,
    ): ListenableWorker? = when (workerClassName) {
        ReconciliationWorker::class.java.name -> ReconciliationWorker(
            appContext, workerParameters,
            reader, trackedApps, sessions, reconcile, notifier, clock,
        )
        else -> null
    }
}
