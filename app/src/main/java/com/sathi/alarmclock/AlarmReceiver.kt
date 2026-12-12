package com.sathi.alarmclock

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {

        val openApp = PendingIntent.getActivity(
            context,
            2001,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
        )

        val notification = Notification.Builder(
            context,
            CHANNEL_ID
        )
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("अलार्म बज रहा है")
            .setContentText("आपका Personal Alarm Clock")
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_ALARM)
            .setPriority(Notification.PRIORITY_MAX)
            .build()

        val manager = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        manager.notify(3001, notification)

        context.getSharedPreferences(
            "alarm",
            Context.MODE_PRIVATE
        ).edit()
            .putBoolean("enabled", false)
            .apply()
    }

    companion object {
        const val CHANNEL_ID = "personal_alarm_channel"
    }
}
