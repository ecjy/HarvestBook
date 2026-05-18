package com.example.harvestbook.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.harvestbook.core.domain.usecase.GetReadingStats
import com.example.harvestbook.core.domain.usecase.ReadingStats
import com.example.harvestbook.prefs.GoalPrefs
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest

class StatsViewModel(
    private val getStats: GetReadingStats,
    private val goalPrefs: GoalPrefs,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val stats: Flow<ReadingStats> = goalPrefs.observe().flatMapLatest { goal ->
        getStats(goal.minutes)
    }
}
