package com.example.harvestbook.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.harvestbook.core.domain.model.TrackedApp
import com.example.harvestbook.core.domain.repository.TrackedAppRepository
import com.example.harvestbook.sync.Reconciler
import com.example.harvestbook.util.BatteryOptimizationHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val trackedApps: TrackedAppRepository,
    private val reconciler: Reconciler,
    private val batteryHelper: BatteryOptimizationHelper,
    val isUsageGranted: () -> Boolean,
) : ViewModel() {
    val apps: Flow<List<TrackedApp>> = trackedApps.observeAll()

    private val _syncStatus = MutableStateFlow<String?>(null)
    val syncStatus: StateFlow<String?> = _syncStatus.asStateFlow()

    fun setEnabled(packageName: String, enabled: Boolean) {
        viewModelScope.launch { trackedApps.setEnabled(packageName, enabled) }
    }

    fun syncNow() {
        viewModelScope.launch {
            _syncStatus.value = "Syncing…"
            val inserted = runCatching { reconciler.runOnce(notifyNew = true) }
                .getOrElse { -2 }
            _syncStatus.value = when (inserted) {
                -2 -> "Sync failed"
                -1 -> "Usage permission missing"
                0 -> "Up to date"
                else -> "$inserted new sessions"
            }
        }
    }

    fun isBatteryOptimized(): Boolean = !batteryHelper.isIgnoringOptimizations()

    fun openBatterySettings() = batteryHelper.openAppBatterySettings()
}
