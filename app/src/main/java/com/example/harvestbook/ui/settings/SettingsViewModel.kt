package com.example.harvestbook.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.harvestbook.core.domain.model.TrackedApp
import com.example.harvestbook.core.domain.repository.TrackedAppRepository
import com.example.harvestbook.core.tracking.worker.ReconciliationScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val trackedApps: TrackedAppRepository,
    private val scheduler: ReconciliationScheduler,
    val isUsageGranted: () -> Boolean,
) : ViewModel() {
    val apps: Flow<List<TrackedApp>> = trackedApps.observeAll()

    fun setEnabled(packageName: String, enabled: Boolean) {
        viewModelScope.launch { trackedApps.setEnabled(packageName, enabled) }
    }

    fun syncNow() {
        scheduler.runOnce()
    }
}
