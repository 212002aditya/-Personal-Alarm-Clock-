
package com.sathi.alarmclock

import android.app.Activity
import android.content.Context
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Bundle
import android.os.Vibrator
import android.os.VibrationEffect
import android.os.Build
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AlarmRingingActivity : Activity() {

    private var ringtone: Ringtone? = null
    private var vibrator: Vibrator? = null
    private var alarmId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        alarmId = intent.getIntExtra("alarm_id", -1)
        val vibrate = intent.getBooleanExtra("vibrate", true)

        window.addFlags(
            android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )

        startAlarmSound()
        if (vibrate) startVibration()

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 40, 32, 40)
            setBackgroundColor(android.graphics.Color.rgb(8, 13, 18))
        }

        val title = TextView(this).apply {
            text = "WAKE UP!"
            textSize = 32f
            setTextColor(android.graphics.Color.WHITE)
            gravity = Gravity.CENTER
        }

        val time = TextView(this).apply {
            text = SimpleDateFormat("hh:mm", Locale.getDefault()).format(Date())
            textSize = 64f
            setTextColor(android.graphics.Color.rgb(65, 190, 165))
            gravity = Gravity.CENTER
            setPadding(0, 30, 0, 30)
        }

        val snoozeButton = Button(this).apply {
            text = "SNOOZE · 5 MIN"
            setOnClickListener {
                stopAlarm()
                AlarmScheduler.scheduleSnooze(this@AlarmRingingActivity, alarmId, 5)
                finish()
            }
        }

        val dismissButton = Button(this).apply {
            text = "DISMISS"
            setOnClickListener {
                stopAlarm()
                finish()
            }
        }

        layout.addView(title)
        layout.addView(time)
        layout.addView(snoozeButton)
        layout.addView(dismissButton)

        setContentView(layout)
    }

    private fun startAlarmSound() {
        try {
            val uri = RingtoneManager.getDefaultUri(
                RingtoneManager.TYPE_ALARM
            ) ?: RingtoneManager.getDefaultUri(
                RingtoneManager.TYPE_NOTIFICATION
            )

            ringtone = RingtoneManager.getRingtone(this, uri)
            ringtone?.play()
        } catch (_: Exception) {
        }
    }

    private fun startVibration() {
        try {
            vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

            if (Build.VERSION.SDK_INT >= 26) {
                vibrator?.vibrate(
                    VibrationEffect.createWaveform(
                        longArrayOf(0, 500, 500),
                        0
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(longArrayOf(0, 500, 500), 0)
            }
        } catch (_: Exception) {
        }
    }

    private fun stopAlarm() {
        try {
            ringtone?.stop()
            vibrator?.cancel()
        } catch (_: Exception) {
        }
    }

    override fun onDestroy() {
        stopAlarm()
        super.onDestroy()
    }
}
