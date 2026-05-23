package com.snoozetimer.stretch.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.snoozetimer.stretch.R

object NotificationHelper {
    const val CHANNEL_ID = "stretch_reminders"
    const val ALARM_NOTIFICATION_ID = 9001

    fun createChannels(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.notification_channel_desc)
            enableVibration(true)
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    fun buildAlarmNotification(context: Context): Notification {
        val fullScreenIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, AlarmActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        fun actionPendingIntent(action: String, requestCode: Int): PendingIntent {
            val intent = Intent(context, AlarmActionReceiver::class.java).apply {
                this.action = action
            }
            return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(context.getString(R.string.alarm_notification_title))
            .setContentText(context.getString(R.string.alarm_notification_text))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(fullScreenIntent, true)
            .setContentIntent(fullScreenIntent)
            .addAction(
                R.drawable.ic_launcher_foreground,
                context.getString(R.string.action_snooze_5),
                actionPendingIntent(AlarmActionReceiver.ACTION_SNOOZE_5, 101),
            )
            .addAction(
                R.drawable.ic_launcher_foreground,
                context.getString(R.string.action_snooze_15),
                actionPendingIntent(AlarmActionReceiver.ACTION_SNOOZE_15, 102),
            )
            .addAction(
                R.drawable.ic_launcher_foreground,
                context.getString(R.string.action_done_now),
                actionPendingIntent(AlarmActionReceiver.ACTION_DONE_NOW, 103),
            )
            .build()
    }

    fun cancelAlarmNotification(context: Context) {
        context.getSystemService(NotificationManager::class.java)
            .cancel(ALARM_NOTIFICATION_ID)
    }
}
