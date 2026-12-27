package com.bro.widgetsholat

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
            PrayerScheduler.scheduleFromPrefs(context, prefs)
        }
    }
}
