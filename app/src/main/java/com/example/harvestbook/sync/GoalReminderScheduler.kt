package com.example.harvestbook.sync

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

class GoalReminderScheduler(private val context: Context) {
    /**
     * Schedule the daily reminder for the given hour (0-23) every 24h.
     * Initial delay aligns with the next occurrence of that hour.
     */
    fun schedule(hourOfDay: Int) {
        val now = LocalDateTime.now()
        var firstFire = now.withHour(hourOfDay).withMinute(0).withSecond(0).withNano(0)
        if (!firstFire.isAfter(now)) firstFire = firstFire.plusDays(1)
        val initialDelayMs = java.time.Duration.between(now, firstFire).toMillis()

        val req = PeriodicWorkRequestBuilder<GoalReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            GoalReminderWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            req,
        )
    }

    fun cancel() {
        WorkManager.getInstance(context).cancelUniqueWork(GoalReminderWorker.WORK_NAME)
    }
}
