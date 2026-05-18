package com.example.harvestbook.core.tracking.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.content.getSystemService

object NotificationChannels {
    // v2: bumped importance from LOW to DEFAULT so Samsung shows the prompt on
    // the lock screen + brief heads-up banner (still silent, no sound).
    // Channel IDs are immutable once created, so we use a new id and delete the
    // old one to migrate.
    const val ATTRIBUTION = "harvestbook_attribution_v2"
    private const val ATTRIBUTION_LEGACY = "harvestbook_attribution"

    fun ensureCreated(context: Context) {
        val nm = context.getSystemService<NotificationManager>() ?: return
        // Drop the LOW-importance legacy channel.
        runCatching { nm.deleteNotificationChannel(ATTRIBUTION_LEGACY) }
        if (nm.getNotificationChannel(ATTRIBUTION) == null) {
            nm.createNotificationChannel(
                NotificationChannel(
                    ATTRIBUTION,
                    "Attribution prompts",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = "Asks you to confirm which book a finished reading session belongs to"
                    setShowBadge(true)
                    setSound(null, null) // visible but silent
                    enableVibration(false)
                }
            )
        }
    }
}
