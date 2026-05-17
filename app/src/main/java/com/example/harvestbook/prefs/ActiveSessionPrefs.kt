package com.example.harvestbook.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.activeStore: DataStore<Preferences> by preferencesDataStore("active_session_prefs")

data class ActiveSession(val bookId: Long, val startEpochMs: Long)

class ActiveSessionPrefs(private val context: Context) {
    private val keyBookId = longPreferencesKey("book_id")
    private val keyStartMs = longPreferencesKey("start_ms")

    fun observe(): Flow<ActiveSession?> = context.activeStore.data.map { prefs ->
        val b = prefs[keyBookId]
        val s = prefs[keyStartMs]
        if (b != null && s != null) ActiveSession(b, s) else null
    }

    suspend fun start(bookId: Long, startMs: Long) {
        context.activeStore.edit { prefs ->
            prefs[keyBookId] = bookId
            prefs[keyStartMs] = startMs
        }
    }

    suspend fun clear() {
        context.activeStore.edit { prefs ->
            prefs.remove(keyBookId)
            prefs.remove(keyStartMs)
        }
    }
}
