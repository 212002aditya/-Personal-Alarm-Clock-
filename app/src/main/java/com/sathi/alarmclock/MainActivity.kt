
package com.sathi.alarmclock

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : Activity() {

    private val teal = Color.rgb(65, 210, 185)
    private val bg = Color.rgb(8, 13, 18)
    private val card = Color.rgb(17, 27, 35)
    private val white = Color.rgb(244, 247, 250)
    private val muted = Color.rgb(151, 168, 180)

    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private lateinit var clockText: TextView

    private val handler = Handler(Looper.getMainLooper())

    private val clockUpdater = object : Runnable {
        override fun run() {
            if (::clockText.isInitialized) {
                val format = if (is24Hour()) "HH:mm:ss" else "hh:mm:ss a"
                clockText.text = SimpleDateFormat(
                    format, Locale.getDefault()
                ).format(Calendar.getInstance().time)
            }
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestNotificationPermission()
        buildMainScreen()
        showAlarms()
        handler.post(clockUpdater)
    }

    override fun onResume() {
        super.onResume()
        if (::content.isInitialized) showAlarms()
    }

    override fun onDestroy() {
        handler.removeCallbacks(clockUpdater)
        super.onDestroy()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int = 18): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), Color.rgb(37, 59, 66))
        }
    }

    private fun text(
        value: String,
        size: Float,
        color: Int = white,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    }

    private fun button(
        value: String,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = value
            textSize = 13f
            isAllCaps = false
            setTextColor(bg)
            setBackgroundColor(teal)
            setOnClickListener { action() }
        }
    }

    private fun buildMainScreen() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(20), dp(20), dp(20), dp(10))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val heading = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        heading.addView(text("PERSONAL", 13f, muted, true))
        heading.addView(text("ALARM CLOCK", 23f, teal, true))

        header.addView(
            heading,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val settings = TextView(this).apply {
            text = "⚙"
            textSize = 28f
            setTextColor(teal)
            setPadding(dp(10), 0, dp(5), 0)
            setOnClickListener { showSettings() }
        }

        header.addView(settings)
        root.addView(header)

        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(15), 0, dp(15))
        }

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val navigation = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(8))
            background = rounded(card, 18)
        }

        val tabs = listOf(
            "⏰\nAlarms",
            "◷\nClock",
            "▤\nHistory",
            "⚙\nSettings"
        )

        tabs.forEachIndexed { index, label ->
            val item = TextView(this).apply {
                text = label
                textSize = 12f
                gravity = Gravity.CENTER
                setTextColor(if (index == 0) teal else muted)
                setPadding(dp(5), dp(8), dp(5), dp(8))
                setOnClickListener {
                    when (index) {
                        0 -> showAlarms()
                        1 -> showClock()
                        2 -> showHistory()
                        3 -> showSettings()
                    }
                }
            }

            navigation.addView(
                item,
                LinearLayout.LayoutParams(0, -2, 1f)
            )
        }

        root.addView(
            navigation,
            LinearLayout.LayoutParams(-1, -2)
        )

        setContentView(root)
    }

    private fun showAlarms() {
        content.removeAllViews()

        val greeting = text("Good day!", 16f, muted)
        content.addView(greeting)

        clockText = text("07:00:00", 47f, white, true)
        content.addView(clockText)

        content.addView(
            text(
                SimpleDateFormat(
                    "EEEE, dd MMMM yyyy",
                    Locale.getDefault()
                ).format(Calendar.getInstance().time),
                14f,
                muted
            )
        )

        val next = AlarmStore.get(this)
            .filter { it.enabled }
            .minByOrNull { AlarmScheduler.nextTime(it) }

        val nextCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(17), dp(16), dp(17), dp(16))
            background = rounded(card)
        }

        nextCard.addView(text("NEXT ALARM", 12f, teal, true))

        nextCard.addView(
            text(
                if (next != null) formatAlarmTime(next.hour, next.minute)
                else "No upcoming alarm",
                27f,
                white,
                true
            )
        )

        nextCard.addView(
            text(
                if (next != null) {
                    SimpleDateFormat(
                        "EEEE, dd MMM",
                        Locale.getDefault()
                    ).format(AlarmScheduler.nextTime(next))
                } else {
                    "Add an alarm to get started"
                },
                13f,
                muted
            )
        )

        content.addView(
            nextCard,
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(20)
                bottomMargin = dp(20)
            }
        )

        content.addView(
            button("+  ADD NEW ALARM") {
                chooseTime(null)
            },
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(20)
            }
        )

        val alarms = AlarmStore.get(this)
            .sortedWith(
                compareBy<AlarmItem> { it.hour }
                    .thenBy { it.minute }
            )

        content.addView(
            text("ALL ALARMS  (${alarms.size})", 18f, white, true)
        )

        if (alarms.isEmpty()) {
            val empty = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(15), dp(35), dp(15), dp(35))
                background = rounded(card)
            }

            empty.addView(text("◷", 42f, teal))
            empty.addView(
                text("No alarms yet", 19f, white, true)
            )
            empty.addView(
                text("Tap + to create your first alarm", 13f, muted)
            )

            content.addView(
                empty,
                LinearLayout.LayoutParams(-1, -2).apply {
                    topMargin = dp(15)
                }
            )
        }

        alarms.forEach { alarm ->
            addAlarmCard(alarm)
        }
    }

    private fun addAlarmCard(alarm: AlarmItem) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(12))
            background = rounded(card)
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val info = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        info.addView(
            text(
                formatAlarmTime(alarm.hour, alarm.minute),
                29f,
                white,
                true
            )
        )

        info.addView(
            text(
                repeatLabel(alarm.repeatDays),
                12f,
                muted
            )
        )

        row.addView(
            info,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val toggle = Switch(this).apply {
            isChecked = alarm.enabled

            setOnCheckedChangeListener { _, checked ->
                val changed = alarm.copy(enabled = checked)

                AlarmStore.update(this@MainActivity, changed)

                if (checked) {
                    if (ensureExactAlarmPermission()) {
                        AlarmScheduler.schedule(
                            this@MainActivity,
                            changed
                        )
                    }
                } else {
                    AlarmScheduler.cancel(this@MainActivity, alarm.id)
                }

                showAlarms()
            }
        }

        row.addView(toggle)
        box.addView(row)

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
        }

        actions.addView(
            smallButton("✎  Edit") {
                chooseTime(alarm)
            }
        )

        actions.addView(
            smallButton("Delete") {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Delete alarm?")
                    .setMessage("Do you want to delete this alarm?")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Delete") { _, _ ->
                        AlarmScheduler.cancel(
                            this@MainActivity,
                            alarm.id
                        )
                        AlarmStore.remove(
                            this@MainActivity,
                            alarm.id
                        )
                        showAlarms()
                    }
                    .show()
            }
        )

        box.addView(actions)

        content.addView(
            box,
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(12)
            }
        )
    }

    private fun smallButton(
        label: String,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = label
            textSize = 11f
            isAllCaps = false
            setTextColor(teal)
            setBackgroundColor(card)
            setOnClickListener { action() }
        }
    }

    private fun chooseTime(existing: AlarmItem?) {
        val now = Calendar.getInstance()

        TimePickerDialog(
            this,
            { _, hour, minute ->
                chooseDays(existing, hour, minute)
            },
            existing?.hour ?: now.get(Calendar.HOUR_OF_DAY),
            existing?.minute ?: now.get(Calendar.MINUTE),
            is24Hour()
        ).show()
    }

    private fun chooseDays(
        existing: AlarmItem?,
        hour: Int,
        minute: Int
    ) {
        val labels = arrayOf(
            "Sunday",
            "Monday",
            "Tuesday",
            "Wednesday",
            "Thursday",
            "Friday",
            "Saturday"
        )

        val values = intArrayOf(
            Calendar.SUNDAY,
            Calendar.MONDAY,
            Calendar.TUESDAY,
            Calendar.WEDNESDAY,
            Calendar.THURSDAY,
            Calendar.FRIDAY,
            Calendar.SATURDAY
        )

        val checked = BooleanArray(7) { index ->
            existing?.repeatDays?.contains(values[index]) == true
        }

        AlertDialog.Builder(this)
            .setTitle("Repeat alarm")
            .setMultiChoiceItems(
                labels,
                checked
            ) { _, which, isChecked ->
                checked[which] = isChecked
            }
            .setPositiveButton("SAVE") { _, _ ->

                if (!ensureExactAlarmPermission()) return@setPositiveButton

                val days = values.filterIndexed { index, _ ->
                    checked[index]
                }

                val item = AlarmItem(
                    id = existing?.id ?: AlarmStore.nextId(this),
                    hour = hour,
                    minute = minute,
                    enabled = true,
                    repeatDays = days,
                    vibrate = existing?.vibrate ?: true
                )

                AlarmStore.update(this, item)

                AlarmScheduler.schedule(this, item)

                Toast.makeText(
                    this,
                    "Alarm saved successfully",
                    Toast.LENGTH_SHORT
                ).show()

                showAlarms()
            }
            .setNegativeButton("CANCEL", null)
            .show()
    }

    private fun repeatLabel(days: List<Int>): String {
        if (days.isEmpty()) return "Once • One-time alarm"

        val names = mapOf(
            Calendar.SUNDAY to "Sun",
            Calendar.MONDAY to "Mon",
            Calendar.TUESDAY to "Tue",
            Calendar.WEDNESDAY to "Wed",
            Calendar.THURSDAY to "Thu",
            Calendar.FRIDAY to "Fri",
            Calendar.SATURDAY to "Sat"
        )

        return days.sorted()
            .mapNotNull { names[it] }
            .joinToString("  ") + " • Repeat"
    }

    private fun showClock() {
        content.removeAllViews()

        content.addView(text("CLOCK", 14f, teal, true))

        clockText = text("00:00:00", 48f, white, true)
        content.addView(clockText)

        content.addView(
            text(
                SimpleDateFormat(
                    "EEEE, dd MMMM yyyy",
                    Locale.getDefault()
                ).format(Calendar.getInstance().time),
                15f,
                muted
            )
        )

        content.addView(
            text(
                "Your current device time",
                13f,
                muted
            )
        )
    }

    private fun showHistory() {
        content.removeAllViews()

        content.addView(
            text("ALARM HISTORY", 20f, teal, true)
        )

        content.addView(
            text(
                "Your saved alarms",
                14f,
                muted
            )
        )

        val alarms = AlarmStore.get(this)

        alarms.forEach { alarm ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(15), dp(14), dp(15), dp(14))
                background = rounded(card)
            }

            item.addView(
                text(
                    formatAlarmTime(alarm.hour, alarm.minute),
                    24f,
                    white,
                    true
                )
            )

            item.addView(
                text(repeatLabel(alarm.repeatDays), 13f, muted)
            )

            item.addView(
                text(
                    if (alarm.enabled) "Enabled" else "Disabled",
                    12f,
                    if (alarm.enabled) teal else muted
                )
            )

            content.addView(
                item,
                LinearLayout.LayoutParams(-1, -2).apply {
                    topMargin = dp(12)
                }
            )
        }

        if (alarms.isEmpty()) {
            content.addView(
                text("No saved alarms.", 15f, muted)
            )
        }
    }

    private fun showSettings() {
        val prefs = getSharedPreferences("clock_settings", MODE_PRIVATE)

        val options = arrayOf(
            "12-hour format",
            "24-hour format"
        )

        AlertDialog.Builder(this)
            .setTitle("Clock Settings")
            .setSingleChoiceItems(
                options,
                if (is24Hour()) 1 else 0
            ) { dialog, which ->
                prefs.edit()
                    .putBoolean("24hour", which == 1)
                    .apply()

                dialog.dismiss()
                showAlarms()
            }
            .setNeutralButton("More information") { _, _ ->
                AlertDialog.Builder(this)
                    .setTitle("Personal Alarm Clock")
                    .setMessage(
                        "Version 2.0\n\n" +
                        "Dark interface with neon teal design.\n" +
                        "Multiple alarms, repeat days and alarm recovery."
                    )
                    .setPositiveButton("OK", null)
                    .show()
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun is24Hour(): Boolean {
        return getSharedPreferences(
            "clock_settings",
            MODE_PRIVATE
        ).getBoolean("24hour", false)
    }

    private fun formatAlarmTime(hour: Int, minute: Int): String {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
        }

        val format = if (is24Hour()) "HH:mm" else "hh:mm a"

        return SimpleDateFormat(
            format,
            Locale.getDefault()
        ).format(calendar.time)
    }

    private fun ensureExactAlarmPermission(): Boolean {
        val manager = getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        if (
            Build.VERSION.SDK_INT >= 31 &&
            !manager.canScheduleExactAlarms()
        ) {
            startActivity(
                Intent(
                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.parse("package:$packageName")
                )
            )

            Toast.makeText(
                this,
                "Please allow exact alarms",
                Toast.LENGTH_LONG
            ).show()

            return false
        }

        return true
    }

    private fun requestNotificationPermission() {
        if (
            Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                501
            )
        }
    }
}
