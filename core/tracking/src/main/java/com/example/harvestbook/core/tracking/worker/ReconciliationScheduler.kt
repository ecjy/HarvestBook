package com.example.harvestbook.core.tracking.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class ReconciliationScheduler(private val context: Context) {
    fun schedule() {
        val req = PeriodicWorkRequestBuilder<ReconciliationWorker>(15, TimeUnit.MINUTES)
            .setConstraints(Constraints.NONE)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            req,
        )
    }

    fun runOnce() {
        val req = OneTimeWorkRequestBuilder<ReconciliationWorker>()
            .setConstraints(Constraints.NONE)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            ONE_SHOT_NAME,
            ExistingWorkPolicy.REPLACE,
            req,
        )
    }

    companion object {
        const val WORK_NAME = "harvestbook.reconciliation"
        const val ONE_SHOT_NAME = "harvestbook.reconciliation.oneshot"
    }
}
