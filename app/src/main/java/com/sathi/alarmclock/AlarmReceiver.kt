
package com.sathi.alarmclock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getIntExtra("alarm_id", -1)
        if (alarmId == -1) return

        val snooze = intent.getBooleanExtra("snooze", false)
        val alarm = AlarmStore.find(context, alarmId)

        val vibrate = alarm?.vibrate
            ?: intent.getBooleanExtra("vibrate", true)

        val activityIntent = Intent(
            context,
            AlarmRingingActivity::class.java
        ).apply {
            putExtra("alarm_id", alarmId)
            putExtra("vibrate", vibrate)
            putExtra("snooze", snooze)

            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
            )
        }

        context.startActivity(activityIntent)

        if (!snooze && alarm != null &&
            alarm.repeatDays.isNotEmpty()
        ) {
            AlarmScheduler.schedule(context, alarm)
        }
    }
}
