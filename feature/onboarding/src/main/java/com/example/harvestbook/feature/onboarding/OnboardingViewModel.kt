package com.example.harvestbook.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.harvestbook.core.domain.model.AppPreset
import com.example.harvestbook.core.domain.model.AppPresets
import com.example.harvestbook.core.domain.model.TrackedApp
import com.example.harvestbook.core.domain.repository.TrackedAppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppRow(
    val preset: AppPreset,
    val installed: Boolean,
    val selected: Boolean,
)

class OnboardingViewModel(
    private val trackedApps: TrackedAppRepository,
    private val installedPackages: Set<String>,
) : ViewModel() {
    private val _rows = MutableStateFlow(
        AppPresets.ALL
            .distinctBy { it.packageName }
            .filter { it.packageName in installedPackages }
            .map { preset ->
                AppRow(
                    preset = preset,
                    installed = true,
                    selected = true,
                )
            }
    )
    val rows: StateFlow<List<AppRow>> = _rows.asStateFlow()

    fun toggle(packageName: String) {
        _rows.update { list ->
            list.map { row ->
                if (row.preset.packageName == packageName) {
                    row.copy(selected = !row.selected)
                } else row
            }
        }
    }

    fun commitSelections(onDone: () -> Unit) {
        viewModelScope.launch {
            _rows.value.forEach { row ->
                trackedApps.upsert(
                    TrackedApp(
                        packageName = row.preset.packageName,
                        displayName = row.preset.displayName,
                        enabled = row.selected && row.installed,
                    )
                )
            }
            onDone()
        }
    }
}
