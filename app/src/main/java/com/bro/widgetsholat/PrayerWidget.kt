package com.bro.widgetsholat

import android.Manifest
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.widget.RemoteViews
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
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

            val savedCity = prefs.getString("last_city", "Kajen, Kab. Pekalongan") ?: "Kajen, Kab. Pekalongan"
            views.setTextViewText(R.id.tv_location, savedCity.uppercase(Locale.getDefault()))
            manager.updateAppWidget(id, views)

            thread {
                try {
                    val loc = getLastKnownLocation(context)
                    var lat = -7.02
                    var lon = 109.59
                    var displayLocation = savedCity
                    var searchCityName = "Pekalongan"

                    if (loc != null) {
                        lat = loc.latitude
                        lon = loc.longitude
                        val resolved = resolveCityName(context, lat, lon)
                        if (resolved != null) {
                            displayLocation = resolved.first
                            searchCityName = resolved.second
                            prefs.edit().putString("last_city", displayLocation).apply()
                        }
                    }

                    // 1. Cari ID Kota otomatis di API Kemenag RI (MyQuran)
                    val cityId = findMyQuranCityId(searchCityName) ?: "1419"
                    val sdf = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
                    val today = sdf.format(Date())
                    val pJson = JSONObject(fetch("https://api.myquran.com/v2/sholat/jadwal/$cityId/$today"))
                        .getJSONObject("data").getJSONObject("jadwal")

                    val subuh = pJson.getString("subuh")
                    val dzuhur = pJson.getString("dzuhur")
                    val ashar = pJson.getString("ashar")
                    val maghrib = pJson.getString("maghrib")
                    val isya = pJson.getString("isya")

                    views.setTextViewText(R.id.tv_location, displayLocation.uppercase(Locale.getDefault()))
                    views.setTextViewText(R.id.t_subuh, subuh)
                    views.setTextViewText(R.id.t_dzuhur, dzuhur)
                    views.setTextViewText(R.id.t_ashar, ashar)
                    views.setTextViewText(R.id.t_maghrib, maghrib)
                    views.setTextViewText(R.id.t_isya, isya)

                    // Simpan & jadwalkan notifikasi pengingat otomatis setiap masuk waktu sholat
                    PrayerScheduler.saveAndSchedule(context, prefs, subuh, dzuhur, ashar, maghrib, isya)

                    // 2. Cuaca realtime sesuai koordinat GPS saat ini
                    val wJson = JSONObject(fetch("https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current_weather=true"))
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

    private fun getLastKnownLocation(context: Context): Location? {
        val hasFine = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!hasFine && !hasCoarse) return null

        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
        var best: Location? = null
        for (p in providers) {
            try {
                val l = lm.getLastKnownLocation(p) ?: continue
                if (best == null || l.accuracy < best.accuracy) {
                    best = l
                }
            } catch (_: Exception) {}
        }
        return best
    }

    @Suppress("DEPRECATION")
    private fun resolveCityName(context: Context, lat: Double, lon: Double): Pair<String, String>? {
        return try {
            val geocoder = Geocoder(context, Locale("id", "ID"))
            val addresses = geocoder.getFromLocation(lat, lon, 1)
            if (!addresses.isNullOrEmpty()) {
                val addr = addresses[0]
                val subLocality = addr.locality ?: addr.subLocality ?: ""
                val regency = addr.subAdminArea ?: addr.adminArea ?: ""
                val cleanRegency = regency.replace("Kabupaten ", "", ignoreCase = true)
                    .replace("Kota ", "", ignoreCase = true)
                    .trim()
                val display = when {
                    subLocality.isNotEmpty() && regency.isNotEmpty() && !regency.contains(subLocality, true) -> "$subLocality, $regency"
                    regency.isNotEmpty() -> regency
                    subLocality.isNotEmpty() -> subLocality
                    else -> "Lokasi Anda"
                }
                val search = if (cleanRegency.isNotEmpty()) cleanRegency else subLocality
                display to search
            } else null
        } catch (_: Exception) {
            null
        }
    }

    private fun findMyQuranCityId(cityQuery: String): String? {
        return try {
            val encoded = URLEncoder.encode(cityQuery, "UTF-8")
            val json = JSONObject(fetch("https://api.myquran.com/v2/sholat/kota/cari/$encoded"))
            val data = json.optJSONArray("data")
            if (data != null && data.length() > 0) {
                data.getJSONObject(0).getString("id")
            } else null
        } catch (_: Exception) {
            null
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
