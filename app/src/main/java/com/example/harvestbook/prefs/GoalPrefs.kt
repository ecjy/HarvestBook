package com.example.harvestbook.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.goalStore: DataStore<Preferences> by preferencesDataStore("goal_prefs")

data class DailyGoal(val minutes: Int, val reminderHour: Int)

class GoalPrefs(private val context: Context) {
    private val keyMinutes = intPreferencesKey("daily_minutes")
    private val keyHour = intPreferencesKey("reminder_hour")

    fun observe(): Flow<DailyGoal> = context.goalStore.data.map { prefs ->
        DailyGoal(
            minutes = prefs[keyMinutes] ?: DEFAULT_MINUTES,
            reminderHour = prefs[keyHour] ?: DEFAULT_HOUR,
        )
    }

    suspend fun current(): DailyGoal = observe().first()

    suspend fun setMinutes(min: Int) {
        context.goalStore.edit { it[keyMinutes] = min.coerceAtLeast(0) }
    }

    suspend fun setReminderHour(hour: Int) {
        context.goalStore.edit { it[keyHour] = hour.coerceIn(0, 23) }
    }

    companion object {
        const val DEFAULT_MINUTES = 30
        const val DEFAULT_HOUR = 18  // 6pm
    }
}
