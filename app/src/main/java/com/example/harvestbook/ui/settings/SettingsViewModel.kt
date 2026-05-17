package com.example.harvestbook.ui.settings

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.harvestbook.core.domain.model.TrackedApp
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import com.example.harvestbook.core.domain.repository.TrackedAppRepository
import com.example.harvestbook.core.domain.time.Clock
import com.example.harvestbook.core.domain.usecase.ReconcileSessions
import com.example.harvestbook.core.tracking.notification.AttributionNotifier
import com.example.harvestbook.core.tracking.usage.SessionDetector
import com.example.harvestbook.core.tracking.usage.UsageStatsReader
import com.example.harvestbook.core.tracking.worker.ReconciliationScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val trackedApps: TrackedAppRepository,
    private val scheduler: ReconciliationScheduler,
    private val usageReader: UsageStatsReader,
    private val sessionRepo: ReadingSessionRepository,
    private val reconcile: ReconcileSessions,
    private val notifier: AttributionNotifier,
    private val clock: Clock,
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
            try {
                val now = clock.nowMs()
                val from = now - 24L * 60 * 60 * 1000
                val tracked = trackedApps.observeEnabled().first().map { it.packageName }.toSet()
                Log.i("HarvestBook", "syncNow: tracked=$tracked window=${from}..${now}")
                if (tracked.isEmpty()) {
                    _syncStatus.value = "No tracked apps enabled"
                    return@launch
                }
                val detector = SessionDetector(trackedPackages = tracked)
                val events = usageReader.readEventsBetween(from, now)
                Log.i("HarvestBook", "syncNow: ${events.size} usage events read")
                val detected = detector.detect(events)
                Log.i("HarvestBook", "syncNow: ${detected.size} sessions detected")
                val inserted = reconcile(detected)
                Log.i("HarvestBook", "syncNow: $inserted new sessions inserted")
                if (inserted > 0) {
                    val unattributed = sessionRepo.observeUnconfirmed().first()
                    unattributed.takeLast(inserted).forEach { s ->
                        notifier.notify(s.id, s.packageName, s.endEpochMs - s.startEpochMs)
                    }
                }
                _syncStatus.value = "Done — ${detected.size} sessions seen, $inserted new"
            } catch (t: Throwable) {
                Log.e("HarvestBook", "syncNow failed", t)
                _syncStatus.value = "Error: ${t.message}"
            }
        }
    }
}
