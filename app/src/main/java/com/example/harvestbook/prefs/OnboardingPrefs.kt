package com.example.harvestbook.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("onboarding_prefs")

class OnboardingPrefs(private val context: Context) {
    private val keyComplete = booleanPreferencesKey("complete")

    fun observeComplete(): Flow<Boolean> =
        context.dataStore.data.map { it[keyComplete] ?: false }

    suspend fun markComplete() {
        context.dataStore.edit { it[keyComplete] = true }
    }
}
