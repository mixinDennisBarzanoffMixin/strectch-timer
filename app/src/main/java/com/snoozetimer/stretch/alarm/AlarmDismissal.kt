package com.snoozetimer.stretch.alarm

import android.content.Context
import android.content.Intent

/** Stops ringing and tells any open [AlarmActivity] to close. */
object AlarmDismissal {
    const val ACTION_DISMISSED = "com.snoozetimer.stretch.ALARM_DISMISSED"

    fun dismiss(context: Context) {
        AlarmRingingService.stop(context)
        NotificationHelper.cancelAlarmNotification(context)
        context.sendBroadcast(
            Intent(ACTION_DISMISSED).setPackage(context.packageName),
        )
    }
}
