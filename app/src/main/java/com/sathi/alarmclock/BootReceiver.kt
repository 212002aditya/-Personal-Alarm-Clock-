package com.sathi.alarmclock

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {

        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return

        val prefs = context.getSharedPreferences(
            "alarm",
            Context.MODE_PRIVATE
        )

        if (!prefs.getBoolean("enabled", false)) return

        val alarmTime = prefs.getLong("time", 0L)

        if (alarmTime <= System.currentTimeMillis()) return

        val manager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        if (Build.VERSION.SDK_INT >= 31 &&
            !manager.canScheduleExactAlarms()
        ) return

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            1001,
            Intent(context, AlarmReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
        )

        manager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            alarmTime,
            pendingIntent
        )
    }
}
