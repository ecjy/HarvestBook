package com.example.harvestbook.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.harvestbook.core.domain.model.AppPresets
import com.example.harvestbook.core.domain.model.TrackedApp
import com.example.harvestbook.core.domain.repository.TrackedAppRepository
import com.example.harvestbook.prefs.DailyGoal
import com.example.harvestbook.prefs.GoalPrefs
import com.example.harvestbook.sync.GoalReminderScheduler
import com.example.harvestbook.sync.Reconciler
import com.example.harvestbook.util.BatteryOptimizationHelper
import com.example.harvestbook.util.InstalledAppLookup
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val trackedApps: TrackedAppRepository,
    private val reconciler: Reconciler,
    private val batteryHelper: BatteryOptimizationHelper,
    private val installedAppLookup: InstalledAppLookup,
    private val goalPrefs: GoalPrefs,
    private val goalScheduler: GoalReminderScheduler,
    val isUsageGranted: () -> Boolean,
) : ViewModel() {

    val goal: Flow<DailyGoal> = goalPrefs.observe()

    fun setGoalMinutes(min: Int) {
        viewModelScope.launch { goalPrefs.setMinutes(min) }
    }

    fun setGoalHour(hour: Int) {
        viewModelScope.launch {
            goalPrefs.setReminderHour(hour)
            goalScheduler.schedule(hour)
        }
    }

    val apps: Flow<List<TrackedApp>> = trackedApps.observeAll().map { all ->
        val installed = installedAppLookup.installedPackages()
        all.filter { it.packageName in installed }
    }

    init {
        // Detect newly-installed preset reader apps and add them as disabled rows.
        viewModelScope.launch {
            val installed = installedAppLookup.installedPackages()
            val existing = trackedApps.observeAll().first().map { it.packageName }.toSet()
            AppPresets.ALL
                .distinctBy { it.packageName }
                .filter { it.packageName in installed && it.packageName !in existing }
                .forEach { preset ->
                    trackedApps.upsert(
                        TrackedApp(
                            packageName = preset.packageName,
                            displayName = preset.displayName,
                            enabled = false,
                        )
                    )
                }
        }
    }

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
