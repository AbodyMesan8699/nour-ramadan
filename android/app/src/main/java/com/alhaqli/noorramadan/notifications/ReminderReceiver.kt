package com.alhaqli.noorramadan.notifications

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.alhaqli.noorramadan.MainActivity
import com.alhaqli.noorramadan.R

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(NotificationScheduler.EXTRA_TITLE) ?: context.getString(R.string.app_name)
        val body = intent.getStringExtra(NotificationScheduler.EXTRA_BODY) ?: ""
        val channel = intent.getStringExtra(NotificationScheduler.EXTRA_CHANNEL) ?: NotificationScheduler.CHANNEL_PRAYERS
        val id = intent.getIntExtra(NotificationScheduler.EXTRA_ID, 100)

        NotificationScheduler.createNotificationChannels(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context,
            id,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPi)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(id, notification)

        // Reschedule for the next day
        NotificationScheduler.scheduleAll(context)
    }
}
