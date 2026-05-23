package com.snoozetimer.stretch

import android.app.Application
import android.app.AlarmManager
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.snoozetimer.stretch.data.TimerRepository
import com.snoozetimer.stretch.data.TimerState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class MainUiState(
    val timerState: TimerState = TimerState(),
    val remainingMillis: Long = 0L,
    val nextAlarmLabel: String = "",
    val canScheduleExactAlarms: Boolean = true,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TimerRepository =
        (application as StretchSnoozeApp).timerRepository

    private val tick = kotlinx.coroutines.flow.flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1_000L)
        }
    }

    val uiState: StateFlow<MainUiState> = combine(repository.state, tick) { state, now ->
        val remaining = if (state.isRunning && state.nextTriggerAtMillis > now) {
            state.nextTriggerAtMillis - now
        } else {
            0L
        }
        val label = if (state.isRunning && state.nextTriggerAtMillis > 0L) {
            val formatter = DateTimeFormatter.ofPattern("h:mm a")
            val time = Instant.ofEpochMilli(state.nextTriggerAtMillis)
                .atZone(ZoneId.systemDefault())
                .format(formatter)
            "Next reminder at $time"
        } else {
            "Timer stopped"
        }
        MainUiState(
            timerState = state,
            remainingMillis = remaining,
            nextAlarmLabel = label,
            canScheduleExactAlarms = canScheduleExactAlarms(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    fun setInterval(minutes: Int) {
        viewModelScope.launch { repository.setIntervalMinutes(minutes) }
    }

    fun start() {
        viewModelScope.launch { repository.start() }
    }

    fun stop() {
        viewModelScope.launch { repository.stop() }
    }

    fun exactAlarmSettingsIntent(): Intent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
        return Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
            data = android.net.Uri.parse("package:${getApplication<Application>().packageName}")
        }
    }

    private fun canScheduleExactAlarms(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val manager = ContextCompat.getSystemService(
            getApplication(),
            AlarmManager::class.java,
        ) ?: return true
        return manager.canScheduleExactAlarms()
    }
}
