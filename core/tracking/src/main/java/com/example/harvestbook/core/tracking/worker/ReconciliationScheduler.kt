package com.example.harvestbook.core.tracking.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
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

    companion object {
        const val WORK_NAME = "harvestbook.reconciliation"
    }
}
