package com.example.harvestbook.core.tracking.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.content.getSystemService

object NotificationChannels {
    const val ATTRIBUTION = "harvestbook_attribution"

    fun ensureCreated(context: Context) {
        val nm = context.getSystemService<NotificationManager>() ?: return
        if (nm.getNotificationChannel(ATTRIBUTION) == null) {
            nm.createNotificationChannel(
                NotificationChannel(
                    ATTRIBUTION,
                    "Attribution prompts",
                    NotificationManager.IMPORTANCE_LOW,
                ).apply {
                    description = "Asks you to confirm which book a finished reading session belongs to"
                    setShowBadge(true)
                }
            )
        }
    }
}
