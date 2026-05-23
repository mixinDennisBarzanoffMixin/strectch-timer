package com.snoozetimer.stretch.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "stretch_timer")

data class TimerState(
    val intervalMinutes: Int = 45,
    val isRunning: Boolean = false,
    val nextTriggerAtMillis: Long = 0L,
)

class TimerPreferences(private val context: Context) {
    private val intervalKey = intPreferencesKey("interval_minutes")
    private val runningKey = booleanPreferencesKey("is_running")
    private val nextTriggerKey = longPreferencesKey("next_trigger_at")

    val state: Flow<TimerState> = context.dataStore.data.map { prefs ->
        TimerState(
            intervalMinutes = prefs[intervalKey] ?: 45,
            isRunning = prefs[runningKey] ?: false,
            nextTriggerAtMillis = prefs[nextTriggerKey] ?: 0L,
        )
    }

    suspend fun setIntervalMinutes(minutes: Int) {
        context.dataStore.edit { it[intervalKey] = minutes }
    }

    suspend fun setRunning(isRunning: Boolean, nextTriggerAtMillis: Long) {
        context.dataStore.edit {
            it[runningKey] = isRunning
            it[nextTriggerKey] = nextTriggerAtMillis
        }
    }

    suspend fun updateNextTrigger(nextTriggerAtMillis: Long) {
        context.dataStore.edit { it[nextTriggerKey] = nextTriggerAtMillis }
    }
}
