package com.example.greenspace.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.greenspace.data.ReminderSettings
import com.example.greenspace.reminder.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// The reminder choices the Settings screen shows.
data class ReminderState(val isOn: Boolean, val hour: Int, val minute: Int)

// Holds the reminder settings, saves changes and updates the daily job.
class SettingsViewModel(
    private val reminderSettings: ReminderSettings,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _reminderState = MutableStateFlow(
        ReminderState(
            isOn = reminderSettings.isReminderOn(),
            hour = reminderSettings.reminderHour(),
            minute = reminderSettings.reminderMinute()
        )
    )
    val reminderState: StateFlow<ReminderState> = _reminderState.asStateFlow()

    // Turns the daily reminder on or off.
    fun setReminderOn(isOn: Boolean) {
        val newState = _reminderState.value.copy(isOn = isOn)
        saveAndSchedule(newState)
    }

    // Changes the time of the daily reminder.
    fun setReminderTime(hour: Int, minute: Int) {
        val newState = _reminderState.value.copy(hour = hour, minute = minute)
        saveAndSchedule(newState)
    }

    fun sendTestReminder() {
        reminderScheduler.sendTestReminder()
    }

    // Saves the new choices, then starts, moves or stops the daily job to match.
    private fun saveAndSchedule(newState: ReminderState) {
        _reminderState.value = newState
        reminderSettings.save(newState.isOn, newState.hour, newState.minute)
        if (newState.isOn) {
            reminderScheduler.scheduleDaily(newState.hour, newState.minute, replaceExisting = true)
        } else {
            reminderScheduler.cancelDaily()
        }
    }
}

// Builds the SettingsViewModel, because it needs the settings and the scheduler passed in.
class SettingsViewModelFactory(
    private val reminderSettings: ReminderSettings,
    private val reminderScheduler: ReminderScheduler
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return SettingsViewModel(reminderSettings, reminderScheduler) as T
    }
}
