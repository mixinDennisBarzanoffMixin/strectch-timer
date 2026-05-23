package com.snoozetimer.stretch

import android.app.Application
import com.snoozetimer.stretch.alarm.NotificationHelper
import com.snoozetimer.stretch.data.TimerRepository

class StretchSnoozeApp : Application() {
    lateinit var timerRepository: TimerRepository
        private set

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
        timerRepository = TimerRepository(applicationContext)
    }
}
