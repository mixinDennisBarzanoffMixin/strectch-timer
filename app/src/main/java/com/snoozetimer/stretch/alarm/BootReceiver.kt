package com.snoozetimer.stretch.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.snoozetimer.stretch.StretchSnoozeApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        val repository = (context.applicationContext as StretchSnoozeApp).timerRepository
        CoroutineScope(Dispatchers.IO).launch {
            try {
                repository.restoreAfterBoot()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
