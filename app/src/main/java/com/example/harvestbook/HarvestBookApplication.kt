package com.example.harvestbook

import android.app.Application
import android.content.Intent
import android.content.IntentFilter
import androidx.work.Configuration
import com.example.harvestbook.di.AppContainer
import com.example.harvestbook.sync.ScreenOffReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class HarvestBookApplication : Application(), Configuration.Provider {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var screenOffReceiver: ScreenOffReceiver? = null

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(container.workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)

        // Listen for screen-off so we can reconcile + notify the instant the user
        // locks the phone (most reading sessions end this way).
        val receiver = ScreenOffReceiver(appScope, container.reconciler)
        registerReceiver(receiver, IntentFilter(Intent.ACTION_SCREEN_OFF))
        screenOffReceiver = receiver

        // Schedule the daily goal reminder at the user's preferred hour.
        appScope.launch {
            val goal = container.goalPrefs.current()
            container.goalReminderScheduler.schedule(goal.reminderHour)
        }
    }
}
