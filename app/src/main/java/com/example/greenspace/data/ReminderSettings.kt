package com.example.greenspace.data

import android.content.Context

// Saves the reminder choices in SharedPreferences, a small key and value store built into Android.
// The values stay after the app is closed. The defaults are: reminder on, at 09:00.
class ReminderSettings(context: Context) {

    private val preferences =
        context.getSharedPreferences("greenspace_settings", Context.MODE_PRIVATE)

    fun isReminderOn(): Boolean = preferences.getBoolean("reminderOn", true)

    fun reminderHour(): Int = preferences.getInt("reminderHour", 9)

    fun reminderMinute(): Int = preferences.getInt("reminderMinute", 0)

    // Saves all three values together.
    fun save(isOn: Boolean, hour: Int, minute: Int) {
        preferences.edit()
            .putBoolean("reminderOn", isOn)
            .putInt("reminderHour", hour)
            .putInt("reminderMinute", minute)
            .apply()
    }
}
