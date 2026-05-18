package com.example.harvestbook.sync

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.getSystemService
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.harvestbook.HarvestBookApplication
import kotlinx.coroutines.flow.first

/**
 * Fires once a day at the user's reminder hour (default 6pm). If today's
 * reading is under the daily goal, posts a motivational notification.
 */
class GoalReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as HarvestBookApplication).container
        // Run a quick reconcile so today's numbers are fresh.
        runCatching { container.reconciler.runOnce(notifyNew = false) }

        val goal = container.goalPrefs.current()
        val stats = container.getReadingStats(goal.minutes).first()
        if (stats.todayHitGoal) return Result.success()

        ensureChannel(applicationContext)
        post(applicationContext, stats.todayMinutes, goal.minutes)
        return Result.success()
    }

    private fun ensureChannel(ctx: Context) {
        val nm = ctx.getSystemService<NotificationManager>() ?: return
        if (nm.getNotificationChannel(CHANNEL) == null) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL, "Daily goal reminders", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "Nudges you when you're behind on your daily reading goal"
                    setSound(null, null)
                    enableVibration(false)
                }
            )
        }
    }

    private fun post(ctx: Context, todayMin: Int, goalMin: Int) {
        val remaining = (goalMin - todayMin).coerceAtLeast(1)
        val title = if (todayMin == 0) "📖 No reading yet today" else "📖 ${todayMin} of ${goalMin} min"
        val body = MOTIVATIONS.random().replace("\$min", "$remaining")

        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("harvestbook://today")
            setPackage(ctx.packageName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val pi = PendingIntent.getActivity(
            ctx, 9001, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notif = NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_menu_agenda)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(ctx).apply {
            if (areNotificationsEnabled()) {
                try { notify(9001, notif) } catch (_: SecurityException) {}
            }
        }
    }

    companion object {
        const val CHANNEL = "harvestbook_goal"
        const val WORK_NAME = "harvestbook.goal_reminder"

        private val MOTIVATIONS = listOf(
            "\$min more minutes to hit your goal. The commute home is perfect reading time.",
            "Only \$min min left today — that's two subway stops.",
            "You're \$min min away. Read while waiting for dinner / coffee / the lift.",
            "\$min minutes to go. Beat yesterday's you.",
            "Just \$min minutes — open Kindle while the kettle boils.",
            "\$min min stands between you and another streak day.",
        )
    }
}
