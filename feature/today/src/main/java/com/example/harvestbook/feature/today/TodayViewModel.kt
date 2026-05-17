package com.example.harvestbook.feature.today

import androidx.lifecycle.ViewModel
import com.example.harvestbook.core.domain.model.AppPresets
import com.example.harvestbook.core.domain.usecase.GetTodaySummary
import com.example.harvestbook.core.domain.usecase.TodaySummary
import kotlinx.coroutines.flow.Flow

class TodayViewModel(
    getTodaySummary: GetTodaySummary,
    val isUsagePermissionGranted: () -> Boolean,
) : ViewModel() {
    val summary: Flow<TodaySummary> = getTodaySummary()

    fun displayNameFor(packageName: String): String =
        AppPresets.ALL.firstOrNull { it.packageName == packageName }?.displayName ?: packageName
}
