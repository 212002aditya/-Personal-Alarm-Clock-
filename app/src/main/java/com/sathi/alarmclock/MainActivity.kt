package com.sathi.alarmclock

import android.app.Activity
import android.app.AlarmManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : Activity() {

    private var hour = 7
    private var minute = 0
    private lateinit var timeText: TextView
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createScreen()
    }

    private fun createScreen() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 35, 28, 35)
            setBackgroundColor(0xFF0B1117.toInt())
        }

        val title = TextView(this).apply {
            text = "PERSONAL ALARM CLOCK"
            textSize = 23f
            gravity = Gravity.CENTER
            setTextColor(0xFF55D6BE.toInt())
        }

        timeText = TextView(this).apply {
            text = formatTime()
            textSize = 55f
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 35, 0, 25)
        }

        statusText = TextView(this).apply {
            text = "अपना अलार्म समय चुनें"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(0xFFB8C7D1.toInt())
        }

        val chooseButton = Button(this).apply {
            text = "समय चुनें"
            setOnClickListener {
                TimePickerDialog(
                    this@MainActivity,
                    { _, h, m ->
                        hour = h
                        minute = m
                        timeText.text = formatTime()
                    },
                    hour,
                    minute,
                    false
                ).show()
            }
        }

        val setButton = Button(this).apply {
            text = "अलार्म लगाएँ"
            setOnClickListener { setAlarm() }
        }

        val cancelButton = Button(this).apply {
            text = "अलार्म बंद करें"
            setOnClickListener {
                cancelAlarm()
                statusText.text = "अलार्म बंद कर दिया गया"
            }
        }

        listOf(title, timeText, statusText, chooseButton, setButton, cancelButton)
            .forEach {
                layout.addView(it)
            }

        setContentView(layout)
    }

    private fun setAlarm() {
        val manager = getSystemService(Context.ALARM_SERVICE) as AlarmManager

        if (Build.VERSION.SDK_INT >= 31 &&
            !manager.canScheduleExactAlarms()
        ) {
            startActivity(
                Intent(
                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.parse("package:$packageName")
                )
            )
            statusText.text = "अलार्म अनुमति चालू करें"
            return
        }

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(this, AlarmReceiver::class.java)

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
        )

        manager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )

        getSharedPreferences("alarm", MODE_PRIVATE)
            .edit()
            .putBoolean("enabled", true)
            .putLong("time", calendar.timeInMillis)
            .apply()

        val label = SimpleDateFormat(
            "dd MMM, hh:mm a",
            Locale.getDefault()
        ).format(calendar.time)

        statusText.text = "अलार्म सेट है: $label"
        Toast.makeText(this, "अलार्म सेट हो गया", Toast.LENGTH_SHORT).show()
    }

    private fun cancelAlarm() {
        val intent = Intent(this, AlarmReceiver::class.java)

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
        )

        val manager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        manager.cancel(pendingIntent)

        getSharedPreferences("alarm", MODE_PRIVATE)
            .edit()
            .putBoolean("enabled", false)
            .apply()
    }

    private fun formatTime(): String {
        return String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
    }
}
