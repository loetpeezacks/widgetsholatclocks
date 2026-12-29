package com.bro.widgetsholat

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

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

        val message = when (prayerName) {
            "Imsak" -> "sudah masuk waktu Imsak nihh, siap-siap berhenti makan & minum ya 😄🙏"
            "Tahajud" -> "sudah waktunya sholat Tahajud nihh, sholat sebentar yuk 😄🙏"
            else -> "sudah waktunya sholat $prayerName nihh, sholat sebentar yuk 😄🙏"
        }

        val notif = Notification.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_mosque_fg)
            .setContentTitle("Waktu $prayerName")
            .setContentText(message)
            .setStyle(Notification.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        nm.notify(prayerName.hashCode(), notif)

        val prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
        PrayerScheduler.scheduleFromPrefs(context, prefs)
    }
}
