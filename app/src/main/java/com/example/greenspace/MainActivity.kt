package com.example.greenspace

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.greenspace.data.PlantDatabase
import com.example.greenspace.data.PlantRepository
import com.example.greenspace.data.ReminderSettings
import com.example.greenspace.reminder.ReminderScheduler
import com.example.greenspace.reminder.createWateringChannel
import com.example.greenspace.ui.theme.GreenSpaceTheme
import com.example.greenspace.viewmodel.PlantViewModel
import com.example.greenspace.viewmodel.PlantViewModelFactory
import com.example.greenspace.viewmodel.SettingsViewModel
import com.example.greenspace.viewmodel.SettingsViewModelFactory
import com.example.greenspace.navigation.AppNavigation

// The app's only screen holder. Sets up the database, ViewModels, reminder and navigation.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The top bar is always green, so the status bar icons are always white.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))

        // Build the chain: database, then repository, then the factory.
        val database = PlantDatabase.build(applicationContext)
        val repository = PlantRepository(database.plantDao())
        val viewModelFactory = PlantViewModelFactory(repository)

        // Reminder setup: the saved settings, the WorkManager scheduler and their factory.
        val reminderSettings = ReminderSettings(applicationContext)
        val reminderScheduler = ReminderScheduler(applicationContext)
        val settingsViewModelFactory = SettingsViewModelFactory(reminderSettings, reminderScheduler)

        // The channel must exist before a notification can show (Lecture 6).
        createWateringChannel(applicationContext)
        // Ask once for permission to show notifications, if not given yet (Lecture 6).
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 0)
        }
        // Make sure the daily reminder is planned. KEEP leaves an already planned job alone.
        if (reminderSettings.isReminderOn()) {
            reminderScheduler.scheduleDaily(
                reminderSettings.reminderHour(),
                reminderSettings.reminderMinute(),
                replaceExisting = false
            )
        }

        setContent {
            val plantViewModel: PlantViewModel = viewModel(factory = viewModelFactory)
            val settingsViewModel: SettingsViewModel = viewModel(factory = settingsViewModelFactory)
            GreenSpaceTheme {
                AppNavigation(plantViewModel, settingsViewModel)
            }
        }
    }
}
