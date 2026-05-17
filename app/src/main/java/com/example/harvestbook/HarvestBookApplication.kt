package com.example.harvestbook

import android.app.Application
import androidx.work.Configuration
import com.example.harvestbook.di.AppContainer

class HarvestBookApplication : Application(), Configuration.Provider {
    lateinit var container: AppContainer
        private set

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(container.workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
