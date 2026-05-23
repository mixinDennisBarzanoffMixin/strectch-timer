package com.snoozetimer.stretch.data

import android.content.Context
import com.snoozetimer.stretch.alarm.AlarmScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class TimerRepository(context: Context) {
    private val preferences = TimerPreferences(context)
    private val scheduler = AlarmScheduler(context)

    val state: Flow<TimerState> = preferences.state

    suspend fun currentState(): TimerState = preferences.state.first()

    suspend fun setIntervalMinutes(minutes: Int) {
        preferences.setIntervalMinutes(minutes)
    }

    suspend fun start() {
        val state = currentState()
        val triggerAt = System.currentTimeMillis() + state.intervalMinutes * 60_000L
        scheduler.schedule(triggerAt)
        preferences.setRunning(isRunning = true, nextTriggerAtMillis = triggerAt)
    }

    suspend fun stop() {
        scheduler.cancel()
        preferences.setRunning(isRunning = false, nextTriggerAtMillis = 0L)
    }

    /** Snooze for the given number of minutes. */
    suspend fun snooze(minutes: Int) {
        val triggerAt = System.currentTimeMillis() + minutes * 60_000L
        scheduler.schedule(triggerAt)
        preferences.setRunning(isRunning = true, nextTriggerAtMillis = triggerAt)
    }

    /** User completed stretching — reset to the full interval from now. */
    suspend fun doneNow() {
        val state = currentState()
        val triggerAt = System.currentTimeMillis() + state.intervalMinutes * 60_000L
        scheduler.schedule(triggerAt)
        preferences.setRunning(isRunning = true, nextTriggerAtMillis = triggerAt)
    }

    suspend fun restoreAfterBoot() {
        val state = currentState()
        if (!state.isRunning || state.nextTriggerAtMillis <= 0L) return
        if (state.nextTriggerAtMillis <= System.currentTimeMillis()) {
            scheduler.schedule(System.currentTimeMillis() + 2_000L)
        } else {
            scheduler.schedule(state.nextTriggerAtMillis)
        }
    }
}
