package com.bro.widgetsholat

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.app.Notification

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra("prayer_name") ?: "Sholat"
        val channelId = "prayer_reminder_channel"
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Pengingat Waktu Sholat",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi otomatis saat masuk waktu sholat"
                enableVibration(true)
            }
            nm.createNotificationChannel(channel)
        }

        val openIntent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val message = "sudah waktunya sholat $prayerName nihh, sholat sebentar yuk 😄🙏"

        val notif = Notification.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_mosque_fg)
            .setContentTitle("Waktu Sholat $prayerName")
            .setContentText(message)
            .setStyle(Notification.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        nm.notify(prayerName.hashCode(), notif)

        // Jadwalkan ulang alarm untuk keesokan harinya dari data tersimpan
        val prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
        PrayerScheduler.scheduleFromPrefs(context, prefs)
    }
}
