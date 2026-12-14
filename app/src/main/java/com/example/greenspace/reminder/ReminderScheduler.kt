package com.example.greenspace.reminder

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

// Name of the daily job, so WorkManager keeps only one of it.
const val DAILY_REMINDER_WORK = "daily_watering_reminder"

// Starts, changes and stops the daily reminder job with WorkManager.
class ReminderScheduler(context: Context) {

    private val workManager = WorkManager.getInstance(context)

    // Runs the reminder every 24 hours, the first time at the next hour:minute.
    // replaceExisting = true restarts the job (used when the time changes).
    // replaceExisting = false keeps a job that is already planned (used when the app opens).
    fun scheduleDaily(hour: Int, minute: Int, replaceExisting: Boolean) {
        val now = LocalDateTime.now()
        var nextReminder = now.toLocalDate().atTime(hour, minute)
        if (!nextReminder.isAfter(now)) {
            nextReminder = nextReminder.plusDays(1)
        }
        val minutesUntilReminder = Duration.between(now, nextReminder).toMinutes()

        val request = PeriodicWorkRequestBuilder<WateringReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(minutesUntilReminder, TimeUnit.MINUTES)
            .build()
        val policy = if (replaceExisting) {
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE
        } else {
            ExistingPeriodicWorkPolicy.KEEP
        }
        workManager.enqueueUniquePeriodicWork(DAILY_REMINDER_WORK, policy, request)
    }

    // Stops the daily reminder.
    fun cancelDaily() {
        workManager.cancelUniqueWork(DAILY_REMINDER_WORK)
    }

    // Runs the reminder once, now, so it can be tested without waiting a day.
    fun sendTestReminder() {
        val request = OneTimeWorkRequestBuilder<WateringReminderWorker>()
            .setInputData(workDataOf(WateringReminderWorker.KEY_IS_TEST to true))
            .build()
        workManager.enqueue(request)
    }
}
