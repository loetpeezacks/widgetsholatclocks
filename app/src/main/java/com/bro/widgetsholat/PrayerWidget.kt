package com.bro.widgetsholat

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*
import kotlin.concurrent.thread

class PrayerWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
        val theme = prefs.getString("theme", "blur_dark") ?: "blur_dark"

        val bgRes = when (theme) {
            "blur_transparan" -> R.drawable.bg_blur_transparan
            "clear" -> R.drawable.bg_clear
            else -> R.drawable.bg_blur_dark
        }

        val openAppIntent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        for (id in ids) {
            val views = RemoteViews(context.packageName, R.layout.widget_prayer)
            views.setInt(R.id.widget_root, "setBackgroundResource", bgRes)
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            manager.updateAppWidget(id, views)

            thread {
                try {
                    val sdf = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
                    val today = sdf.format(Date())
                    // API Kemenag RI (MyQuran) - 1419 = Kab. Pekalongan
                    val pJson = JSONObject(fetch("https://api.myquran.com/v2/sholat/jadwal/1419/$today"))
                        .getJSONObject("data").getJSONObject("jadwal")

                    views.setTextViewText(R.id.t_subuh, pJson.getString("subuh"))
                    views.setTextViewText(R.id.t_dzuhur, pJson.getString("dzuhur"))
                    views.setTextViewText(R.id.t_ashar, pJson.getString("ashar"))
                    views.setTextViewText(R.id.t_maghrib, pJson.getString("maghrib"))
                    views.setTextViewText(R.id.t_isya, pJson.getString("isya"))

                    // API Cuaca Open-Meteo (Kajen) + Keterangan Kondisi Cuaca
                    val wJson = JSONObject(fetch("https://api.open-meteo.com/v1/forecast?latitude=-7.02&longitude=109.59&current_weather=true"))
                        .getJSONObject("current_weather")
                    val temp = wJson.getDouble("temperature").toInt()
                    val code = wJson.getInt("weathercode")
                    val (icon, desc) = weatherCodeToInfo(code)
                    views.setTextViewText(R.id.tv_weather, "$icon ${temp}°C • $desc")

                    manager.updateAppWidget(id, views)
                } catch (_: Exception) {}
            }
        }
    }

    private fun weatherCodeToInfo(code: Int): Pair<String, String> {
        return when (code) {
            0 -> "☀️" to "Cerah"
            1, 2 -> "🌤️" to "Cerah Berawan"
            3 -> "☁️" to "Berawan"
            45, 48 -> "🌫️" to "Berkabut"
            51, 53, 55, 56, 57 -> "🌦️" to "Gerimis"
            61, 63, 65, 66, 67, 80, 81, 82 -> "🌧️" to "Hujan"
            95, 96, 99 -> "⛈️" to "Hujan Petir"
            else -> "🌤️" to "Berawan"
        }
    }

    private fun fetch(urlStr: String): String {
        val conn = URL(urlStr).openConnection() as HttpURLConnection
        conn.connectTimeout = 5000
        conn.readTimeout = 5000
        return conn.inputStream.bufferedReader().readText()
    }
}
