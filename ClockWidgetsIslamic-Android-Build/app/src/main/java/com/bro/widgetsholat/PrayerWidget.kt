package com.bro.widgetsholat

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*
import kotlin.concurrent.thread

class PrayerWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        for (id in ids) {
            val views = RemoteViews(context.packageName, R.layout.widget_prayer)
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

                    // API Cuaca Open-Meteo (Kajen)
                    val wJson = JSONObject(fetch("https://api.open-meteo.com/v1/forecast?latitude=-7.02&longitude=109.59&current_weather=true"))
                        .getJSONObject("current_weather")
                    val temp = wJson.getDouble("temperature").toInt()
                    views.setTextViewText(R.id.tv_weather, "🌤️ ${temp}°C")

                    manager.updateAppWidget(id, views)
                } catch (_: Exception) {}
            }
        }
    }

    private fun fetch(urlStr: String): String {
        val conn = URL(urlStr).openConnection() as HttpURLConnection
        conn.connectTimeout = 5000
        conn.readTimeout = 5000
        return conn.inputStream.bufferedReader().readText()
    }
}
