package com.example.greenspace.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.greenspace.MainActivity
import com.example.greenspace.R

// The id of the notification channel for watering reminders.
const val WATERING_CHANNEL_ID = "watering_reminders"

// Makes the notification channel once. Android needs a channel before any notification can show.
fun createWateringChannel(context: Context) {
    val channel = NotificationChannel(
        WATERING_CHANNEL_ID,
        "Watering reminders",
        NotificationManager.IMPORTANCE_DEFAULT
    ).apply {
        description = "A daily message when plants need water"
    }
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    manager.createNotificationChannel(channel)
}

// Builds the message from the thirsty plants' names.
fun reminderMessage(thirstyPlantNames: List<String>): String {
    return when (thirstyPlantNames.size) {
        0 -> "No plants need water today."
        1 -> "${thirstyPlantNames[0]} needs water today."
        else -> "${thirstyPlantNames.size} plants need water today: ${thirstyPlantNames.joinToString(", ")}."
    }
}

// Shows the reminder. Tapping it opens the app on the Home screen.
fun showWateringNotification(context: Context, title: String, message: String) {
    // Without the notification permission the message cannot show, so stop here.
    val permission = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
    if (permission != PackageManager.PERMISSION_GRANTED) return

    val openAppIntent = Intent(context, MainActivity::class.java)
    val pendingIntent = PendingIntent.getActivity(
        context,
        0,
        openAppIntent,
        PendingIntent.FLAG_IMMUTABLE
    )
    val notification = NotificationCompat.Builder(context, WATERING_CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification_leaf)
        // Leaf green circle behind the icon, instead of the default system colour.
        .setColor(ContextCompat.getColor(context, R.color.leaf_green))
        .setContentTitle(title)
        .setContentText(message)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .build()
    NotificationManagerCompat.from(context).notify(1, notification)
}
