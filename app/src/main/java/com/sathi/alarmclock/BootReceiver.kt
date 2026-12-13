
package com.sathi.alarmclock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        if (
            intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_LOCKED_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            try {
                AlarmScheduler.rescheduleAllAlarms(context)
                Log.d("BootReceiver", "Alarms rescheduled successfully")
            } catch (e: Exception) {
                Log.e("BootReceiver", "Alarm rescheduling failed", e)
            }
        }
    }
}
