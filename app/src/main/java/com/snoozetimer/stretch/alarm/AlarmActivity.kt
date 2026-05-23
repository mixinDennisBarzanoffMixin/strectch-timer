package com.snoozetimer.stretch.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.snoozetimer.stretch.StretchSnoozeApp
import com.snoozetimer.stretch.ui.theme.StretchSnoozeTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class AlarmActivity : ComponentActivity() {
    private val repository by lazy {
        (application as StretchSnoozeApp).timerRepository
    }

    private val dismissReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            closeAlarmScreen()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        showOnLockScreen()

        observeRescheduledAlarm()
        registerDismissReceiver()

        setContent {
            StretchSnoozeTheme {
                AlarmScreen(
                    onSnooze5 = { dismissAlarm { repository.snooze(5) } },
                    onSnooze15 = { dismissAlarm { repository.snooze(15) } },
                    onDoneNow = { dismissAlarm { repository.doneNow() } },
                )
            }
        }
    }

    override fun onDestroy() {
        unregisterDismissReceiver()
        super.onDestroy()
    }

    /** Close when snooze/done was handled from the notification (or another path). */
    private fun observeRescheduledAlarm() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                repository.state
                    .distinctUntilChanged { old, new ->
                        old.nextTriggerAtMillis == new.nextTriggerAtMillis
                    }
                    .collect { state ->
                        val snoozedOrReset =
                            state.isRunning &&
                                state.nextTriggerAtMillis > System.currentTimeMillis() + 2_000L
                        if (snoozedOrReset) {
                            closeAlarmScreen()
                        }
                    }
            }
        }
    }

    private fun registerDismissReceiver() {
        val filter = IntentFilter(AlarmDismissal.ACTION_DISMISSED)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(dismissReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(dismissReceiver, filter)
        }
    }

    private fun unregisterDismissReceiver() {
        try {
            unregisterReceiver(dismissReceiver)
        } catch (_: IllegalArgumentException) {
            // Already unregistered.
        }
    }

    private fun closeAlarmScreen() {
        if (isFinishing) return
        AlarmRingingService.stop(this)
        NotificationHelper.cancelAlarmNotification(this)
        finish()
    }

    private fun showOnLockScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON,
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun dismissAlarm(action: suspend () -> Unit) {
        lifecycleScope.launch {
            action()
            AlarmDismissal.dismiss(this@AlarmActivity)
            finish()
        }
    }
}

@Composable
private fun AlarmScreen(
    onSnooze5: () -> Unit,
    onSnooze15: () -> Unit,
    onDoneNow: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Alarm,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.height(72.dp),
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Time to stretch",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Stand up, move around, and loosen up for a minute or two.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = onDoneNow,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                ),
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.padding(4.dp))
                Text("Done — reset to next interval")
            }

            Spacer(modifier = Modifier.height(12.dp))

            FilledTonalButton(
                onClick = onSnooze5,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Snooze 5 minutes")
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onSnooze15,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Snooze 15 minutes")
            }
        }
    }
}
