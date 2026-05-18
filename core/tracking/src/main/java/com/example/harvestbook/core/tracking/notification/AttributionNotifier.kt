package com.example.harvestbook.core.tracking.notification

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.harvestbook.core.domain.model.AppPresets

class AttributionNotifier(private val context: Context) {
    fun notify(
        sessionId: Long,
        packageName: String,
        durationMs: Long,
        bookTitle: String? = null,
    ) {
        NotificationChannels.ensureCreated(context)

        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("harvestbook://attribution/$sessionId")
            setPackage(context.packageName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context, sessionId.toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val mins = durationMs / 60_000
        val appName = displayName(packageName)
        val title: String
        val body: String
        if (bookTitle != null) {
            title = "📖 $mins min · $bookTitle"
            body = "Tap to confirm or switch book"
        } else {
            title = "📖 $mins min in $appName"
            body = "Tap to confirm which book"
        }

        val notif = NotificationCompat.Builder(context, NotificationChannels.ATTRIBUTION)
            .setSmallIcon(android.R.drawable.ic_menu_agenda)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .build()

        NotificationManagerCompat.from(context).apply {
            if (areNotificationsEnabled()) {
                try {
                    notify(sessionId.toInt(), notif)
                } catch (_: SecurityException) {
                    // POST_NOTIFICATIONS denied on Android 13+
                }
            }
        }
    }

    private fun displayName(pkg: String): String =
        AppPresets.ALL.firstOrNull { it.packageName == pkg }?.displayName ?: pkg
}
