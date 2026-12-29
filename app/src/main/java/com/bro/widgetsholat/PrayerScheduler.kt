package com.bro.widgetsholat

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import java.util.*

object PrayerScheduler {
    private val prayerKeys = listOf(
        "Tahajud" to "t_tahajud",
        "Imsak" to "t_imsak",
        "Subuh" to "t_subuh",
        "Dzuhur" to "t_dzuhur",
        "Ashar" to "t_ashar",
        "Maghrib" to "t_maghrib",
        "Isya" to "t_isya"
    )

    fun saveAndSchedule(
        context: Context,
        prefs: SharedPreferences,
        tahajud: String,
        imsak: String,
        subuh: String,
        dzuhur: String,
        ashar: String,
        maghrib: String,
        isya: String
    ) {
        prefs.edit()
            .putString("t_tahajud", tahajud)
            .putString("t_imsak", imsak)
            .putString("t_subuh", subuh)
            .putString("t_dzuhur", dzuhur)
            .putString("t_ashar", ashar)
            .putString("t_maghrib", maghrib)
            .putString("t_isya", isya)
            .apply()

        scheduleFromPrefs(context, prefs)
    }

    fun scheduleFromPrefs(context: Context, prefs: SharedPreferences) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val showImsak = prefs.getBoolean("show_imsak", false)
        val showTahajud = prefs.getBoolean("show_tahajud", false)
        val now = Calendar.getInstance()

        prayerKeys.forEachIndexed { index, (name, key) ->
            val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                putExtra("prayer_name", name)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                2000 + index,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Batalkan alarm Imsak/Tahajud jika opsinya dimatikan
            if ((name == "Imsak" && !showImsak) || (name == "Tahajud" && !showTahajud)) {
                alarmManager.cancel(pi)
                return@forEachIndexed
            }

            val timeStr = prefs.getString(key, null) ?: return@forEachIndexed
            val parts = timeStr.split(":")
            if (parts.size != 2) return@forEachIndexed
            val hour = parts[0].toIntOrNull() ?: return@forEachIndexed
            val minute = parts[1].toIntOrNull() ?: return@forEachIndexed

            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= now.timeInMillis) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
                    } else {
                        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
                    }
                } else {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
                }
            } catch (_: SecurityException) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
            }
        }
    }
}
