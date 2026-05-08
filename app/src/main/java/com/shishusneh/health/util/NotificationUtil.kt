package com.shishusneh.health.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.shishusneh.health.R

const val VACCINE_CHANNEL_ID = "vaccine_alerts"

fun ensureVaccineChannel(context: Context) {
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val channel = NotificationChannel(
        VACCINE_CHANNEL_ID,
        "Vaccination Alerts",
        NotificationManager.IMPORTANCE_HIGH
    )
    manager.createNotificationChannel(channel)
}

fun showVaccineNotification(context: Context, title: String, message: String) {
    ensureVaccineChannel(context)
    val notification = NotificationCompat.Builder(context, VACCINE_CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_stat_heart)
        .setContentTitle(title)
        .setContentText(message)
        .setStyle(NotificationCompat.BigTextStyle().bigText(message))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .build()

    NotificationManagerCompat.from(context).notify(title.hashCode(), notification)
}
