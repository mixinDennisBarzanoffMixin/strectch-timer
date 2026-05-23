package com.snoozetimer.stretch.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.snoozetimer.stretch.StretchSnoozeApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val pendingResult = goAsync()
        val repository = (context.applicationContext as StretchSnoozeApp).timerRepository

        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (action) {
                    ACTION_SNOOZE_5 -> repository.snooze(5)
                    ACTION_SNOOZE_15 -> repository.snooze(15)
                    ACTION_DONE_NOW -> repository.doneNow()
                }
                AlarmDismissal.dismiss(context)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_SNOOZE_5 = "com.snoozetimer.stretch.SNOOZE_5"
        const val ACTION_SNOOZE_15 = "com.snoozetimer.stretch.SNOOZE_15"
        const val ACTION_DONE_NOW = "com.snoozetimer.stretch.DONE_NOW"
    }
}
