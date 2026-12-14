package com.example.greenspace.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.greenspace.ui.theme.greenSpaceTopBarColors
import com.example.greenspace.navigation.Routes
import com.example.greenspace.viewmodel.ReminderState

// Shows a time like 9:05 as 09:05.
fun formatTime(hour: Int, minute: Int): String = "%02d:%02d".format(hour, minute)

// Settings screen: turn the daily watering reminder on or off and pick its time.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    reminderState: ReminderState,
    onReminderOnChange: (isOn: Boolean) -> Unit,
    onReminderTimeChange: (hour: Int, minute: Int) -> Unit,
    onTestReminderClick: () -> Unit,
    onTabClick: (route: String) -> Unit
) {
    // True while the time picker box is open.
    var isPickingTime by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                colors = greenSpaceTopBarColors()
            )
        },
        bottomBar = { MainBottomBar(currentRoute = Routes.SETTINGS, onTabClick = onTabClick) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Daily watering reminder",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (reminderState.isOn) "On" else "Off",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        // The description tells screen readers what this switch turns on.
                        Switch(
                            checked = reminderState.isOn,
                            onCheckedChange = onReminderOnChange,
                            modifier = Modifier.semantics {
                                contentDescription = "Daily watering reminder"
                            }
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Reminder time",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        // Shows the time. Tapping it opens the time picker.
                        val reminderTime = formatTime(reminderState.hour, reminderState.minute)
                        TextButton(
                            onClick = { isPickingTime = true },
                            enabled = reminderState.isOn,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                // Screen readers say "Change reminder time, 09:00" instead of only "09:00".
                                .semantics { contentDescription = "Change reminder time" }
                        ) {
                            Text(
                                text = reminderTime,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }

                    Text(
                        text = "Once a day at this time, GreenSpace checks your plants " +
                            "and sends a message if any need water.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            OutlinedButton(
                onClick = onTestReminderClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text("Send a test reminder now")
            }
        }
    }

    if (isPickingTime) {
        ReminderTimeDialog(
            startHour = reminderState.hour,
            startMinute = reminderState.minute,
            onConfirm = { hour, minute ->
                onReminderTimeChange(hour, minute)
                isPickingTime = false
            },
            onDismiss = { isPickingTime = false }
        )
    }
}

// A box with a clock to pick the reminder time.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderTimeDialog(
    startHour: Int,
    startMinute: Int,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = startHour,
        initialMinute = startMinute,
        is24Hour = true
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reminder time") },
        text = { TimePicker(state = timePickerState) },
        confirmButton = {
            TextButton(onClick = { onConfirm(timePickerState.hour, timePickerState.minute) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
