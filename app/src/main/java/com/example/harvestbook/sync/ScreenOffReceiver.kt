package com.example.harvestbook.sync

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Fires the moment the device screen turns off. Most reading sessions end with
 * the user locking the phone, so this is the cheapest way to catch session-end
 * in near-real-time without a foreground service.
 *
 * Registered dynamically by [com.example.harvestbook.HarvestBookApplication]
 * since Android 8+ blocks manifest-declared SCREEN_OFF receivers. Only fires
 * while the app process is alive — once the OS reaps the process, the
 * fallbacks (WorkManager + reconcile-on-resume) take over.
 */
class ScreenOffReceiver(
    private val scope: CoroutineScope,
    private val reconciler: Reconciler,
) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_SCREEN_OFF) return
        scope.launch {
            runCatching { reconciler.runOnce(notifyNew = true) }
                .onFailure { Log.w("HarvestBook", "ScreenOffReceiver reconcile failed", it) }
        }
    }
}
