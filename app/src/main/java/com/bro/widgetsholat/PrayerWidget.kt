package com.bro.widgetsholat

import android.Manifest
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.view.View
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
        val theme = prefs.getString("theme", "liquid_dark") ?: "liquid_dark"
        val showImsak = prefs.getBoolean("show_imsak", false)
        val showTahajud = prefs.getBoolean("show_tahajud", false)

        val isLight = theme == "liquid_light"
        val bgRes = when (theme) {
            "liquid_light" -> R.drawable.bg_liquid_glass_light
            "clear" -> R.drawable.bg_clear
            else -> R.drawable.bg_liquid_glass_dark
        }
        val itemBgRes = when (theme) {
            "liquid_light" -> R.drawable.bg_item_light
            "clear" -> R.drawable.bg_item_clear
            else -> R.drawable.bg_item_dark
        }

        val primaryText = if (isLight) Color.parseColor("#0F172A") else Color.parseColor("#FFFFFF")
        val secondaryText = if (isLight) Color.parseColor("#CC1E293B") else Color.parseColor("#CCFFFFFF")
        val dividerColor = if (isLight) Color.parseColor("#330F172A") else Color.parseColor("#33FFFFFF")

        val openAppIntent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val itemIds = listOf(
            R.id.item_tahajud, R.id.item_imsak, R.id.item_subuh,
            R.id.item_dzuhur, R.id.item_ashar, R.id.item_maghrib, R.id.item_isya
        )
        val lblIds = listOf(
            R.id.lbl_tahajud, R.id.lbl_imsak, R.id.lbl_subuh,
            R.id.lbl_dzuhur, R.id.lbl_ashar, R.id.lbl_maghrib, R.id.lbl_isya
        )
        val timeIds = listOf(
            R.id.t_tahajud, R.id.t_imsak, R.id.t_subuh,
            R.id.t_dzuhur, R.id.t_ashar, R.id.t_maghrib, R.id.t_isya
        )

        for (id in ids) {
            val views = RemoteViews(context.packageName, R.layout.widget_prayer)
            views.setInt(R.id.widget_root, "setBackgroundResource", bgRes)
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            // Warna teks menyesuaikan Liquid Glass Light / Dark / Clear
            views.setTextColor(R.id.tv_date, primaryText)
            views.setTextColor(R.id.tv_dot, secondaryText)
            views.setTextColor(R.id.tv_weather, primaryText)
            views.setTextColor(R.id.tv_clock, primaryText)
            views.setTextColor(R.id.tv_location, secondaryText)
            views.setInt(R.id.divider_line, "setBackgroundColor", dividerColor)

            itemIds.forEach { views.setInt(it, "setBackgroundResource", itemBgRes) }
            lblIds.forEach { views.setTextColor(it, secondaryText) }
            timeIds.forEach { views.setTextColor(it, primaryText) }

            // Tampilkan / Sembunyikan Tahajud & Imsak sesuai pilihan di aplikasi
            views.setViewVisibility(R.id.item_tahajud, if (showTahajud) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.item_imsak, if (showImsak) View.VISIBLE else View.GONE)

            val savedCity = prefs.getString("last_city", "Kajen, Kab. Pekalongan") ?: "Kajen, Kab. Pekalongan"
            views.setTextViewText(R.id.tv_location, savedCity.uppercase(Locale.getDefault()))

            // Tampilkan data tersimpan terlebih dahulu agar cepat
            prefs.getString("t_tahajud", null)?.let { views.setTextViewText(R.id.t_tahajud, it) }
            prefs.getString("t_imsak", null)?.let { views.setTextViewText(R.id.t_imsak, it) }
            prefs.getString("t_subuh", null)?.let { views.setTextViewText(R.id.t_subuh, it) }
            prefs.getString("t_dzuhur", null)?.let { views.setTextViewText(R.id.t_dzuhur, it) }
            prefs.getString("t_ashar", null)?.let { views.setTextViewText(R.id.t_ashar, it) }
            prefs.getString("t_maghrib", null)?.let { views.setTextViewText(R.id.t_maghrib, it) }
            prefs.getString("t_isya", null)?.let { views.setTextViewText(R.id.t_isya, it) }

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

                    val imsak = pJson.optString("imsak", "03:48")
                    val subuh = pJson.getString("subuh")
                    val dzuhur = pJson.getString("dzuhur")
                    val ashar = pJson.getString("ashar")
                    val maghrib = pJson.getString("maghrib")
                    val isya = pJson.getString("isya")
                    val tahajud = calculateTahajudTime(maghrib, subuh)

                    views.setTextViewText(R.id.tv_location, displayLocation.uppercase(Locale.getDefault()))
                    views.setTextViewText(R.id.t_tahajud, tahajud)
                    views.setTextViewText(R.id.t_imsak, imsak)
                    views.setTextViewText(R.id.t_subuh, subuh)
                    views.setTextViewText(R.id.t_dzuhur, dzuhur)
                    views.setTextViewText(R.id.t_ashar, ashar)
                    views.setTextViewText(R.id.t_maghrib, maghrib)
                    views.setTextViewText(R.id.t_isya, isya)

                    PrayerScheduler.saveAndSchedule(
                        context, prefs, tahajud, imsak, subuh, dzuhur, ashar, maghrib, isya
                    )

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

    /**
     * Menghitung awal sepertiga malam terakhir untuk waktu Sholat Tahajud
     * berdasarkan durasi malam dari Maghrib sampai Subuh.
     */
    private fun calculateTahajudTime(maghrib: String, subuh: String): String {
        return try {
            val mp = maghrib.split(":")
            val sp = subuh.split(":")
            val maghribMin = mp[0].toInt() * 60 + mp[1].toInt()
            val subuhMin = sp[0].toInt() * 60 + sp[1].toInt()
            val nightDuration = (24 * 60 - maghribMin) + subuhMin
            val tahajudMin = (maghribMin + (nightDuration * 2) / 3) % (24 * 60)
            String.format(Locale.getDefault(), "%02d:%02d", tahajudMin / 60, tahajudMin % 60)
        } catch (_: Exception) {
            "01:30"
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
