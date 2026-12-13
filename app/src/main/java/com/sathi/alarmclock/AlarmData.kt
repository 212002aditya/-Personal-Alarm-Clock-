
package com.sathi.alarmclock

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class AlarmItem(
    val id: Int,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true,
    val repeatDays: List<Int> = emptyList(),
    val vibrate: Boolean = true
)

object AlarmStore {

    private const val PREFS_NAME = "personal_alarm_clock"
    private const val KEY_ALARMS = "alarms"
    private const val KEY_NEXT_ID = "next_alarm_id"

    fun get(context: Context): MutableList<AlarmItem> {
        val prefs = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        val json = prefs.getString(KEY_ALARMS, "[]") ?: "[]"
        val alarms = mutableListOf<AlarmItem>()

        try {
            val array = JSONArray(json)

            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)

                val daysJson = item.optJSONArray("repeatDays")
                val days = mutableListOf<Int>()

                if (daysJson != null) {
                    for (j in 0 until daysJson.length()) {
                        days.add(daysJson.getInt(j))
                    }
                }

                alarms.add(
                    AlarmItem(
                        id = item.getInt("id"),
                        hour = item.getInt("hour"),
                        minute = item.getInt("minute"),
                        enabled = item.optBoolean("enabled", true),
                        repeatDays = days,
                        vibrate = item.optBoolean("vibrate", true)
                    )
                )
            }
        } catch (_: Exception) {
            return mutableListOf()
        }

        return alarms
    }

    fun save(context: Context, alarms: List<AlarmItem>) {
        val array = JSONArray()

        alarms.forEach { alarm ->
            val item = JSONObject().apply {
                put("id", alarm.id)
                put("hour", alarm.hour)
                put("minute", alarm.minute)
                put("enabled", alarm.enabled)
                put("vibrate", alarm.vibrate)

                val days = JSONArray()
                alarm.repeatDays.forEach { days.put(it) }
                put("repeatDays", days)
            }

            array.put(item)
        }

        context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        ).edit()
            .putString(KEY_ALARMS, array.toString())
            .apply()
    }

    fun nextId(context: Context): Int {
        val prefs = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        val nextId = prefs.getInt(KEY_NEXT_ID, 1)
        prefs.edit().putInt(KEY_NEXT_ID, nextId + 1).apply()

        return nextId
    }

    fun update(context: Context, item: AlarmItem) {
        val alarms = get(context)
        val index = alarms.indexOfFirst { it.id == item.id }

        if (index >= 0) {
            alarms[index] = item
        } else {
            alarms.add(item)
        }

        save(context, alarms)
    }

    fun remove(context: Context, id: Int) {
        val alarms = get(context)
        alarms.removeAll { it.id == id }
        save(context, alarms)
    }

    fun find(context: Context, id: Int): AlarmItem? {
        return get(context).firstOrNull { it.id == id }
    }
}
