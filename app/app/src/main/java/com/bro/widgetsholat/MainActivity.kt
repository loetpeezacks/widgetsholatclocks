package com.bro.widgetsholat

import android.Manifest
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val PERM_REQ_CODE = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
        val tvStatus = findViewById<TextView>(R.id.tv_status)
        val tvLocStatus = findViewById<TextView>(R.id.tv_loc_status)
        val tvNotifStatus = findViewById<TextView>(R.id.tv_notif_status)
        val swImsak = findViewById<Switch>(R.id.sw_imsak)
        val swTahajud = findViewById<Switch>(R.id.sw_tahajud)

        fun updateThemeLabel(theme: String) {
            val label = when (theme) {
                "liquid_light" -> "Liquid Glass Light"
                "clear" -> "Clear"
                else -> "Liquid Glass Dark"
            }
            tvStatus.text = "Tema aktif: $label"
        }

        fun updateLocationLabel() {
            val hasPerm = checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val city = prefs.getString("last_city", null)
            tvLocStatus.text = when {
                !hasPerm -> "Izin lokasi belum aktif"
                city != null -> "Lokasi saat ini: $city"
                else -> "Izin lokasi aktif • Memperbarui..."
            }
        }

        fun updateNotifLabel() {
            val hasNotif = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else true
            tvNotifStatus.text = if (hasNotif) {
                "Notifikasi pengingat: Aktif"
            } else {
                "Notifikasi pengingat: Izin belum aktif"
            }
        }

        fun triggerWidgetUpdate() {
            val manager = AppWidgetManager.getInstance(this)
            val ids = manager.getAppWidgetIds(ComponentName(this, PrayerWidget::class.java))
            if (ids.isNotEmpty()) {
                val intent = Intent(this, PrayerWidget::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                sendBroadcast(intent)
            }
        }

        fun requestNeededPermissions() {
            val needed = mutableListOf<String>()
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                needed.add(Manifest.permission.ACCESS_FINE_LOCATION)
                needed.add(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                needed.add(Manifest.permission.POST_NOTIFICATIONS)
            }
            if (needed.isNotEmpty()) {
                requestPermissions(needed.toTypedArray(), PERM_REQ_CODE)
            } else {
                triggerWidgetUpdate()
                PrayerScheduler.scheduleFromPrefs(this, prefs)
            }
        }

        fun applyTheme(theme: String) {
            prefs.edit().putString("theme", theme).apply()
            updateThemeLabel(theme)
            triggerWidgetUpdate()
        }

        // Inisialisasi status awal
        val savedTheme = prefs.getString("theme", "liquid_dark") ?: "liquid_dark"
        updateThemeLabel(savedTheme)
        updateLocationLabel()
        updateNotifLabel()

        swImsak.isChecked = prefs.getBoolean("show_imsak", false)
        swTahajud.isChecked = prefs.getBoolean("show_tahajud", false)

        swImsak.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("show_imsak", isChecked).apply()
            PrayerScheduler.scheduleFromPrefs(this, prefs)
            triggerWidgetUpdate()
        }

        swTahajud.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("show_tahajud", isChecked).apply()
            PrayerScheduler.scheduleFromPrefs(this, prefs)
            triggerWidgetUpdate()
        }

        requestNeededPermissions()

        findViewById<Button>(R.id.btn_refresh_loc).setOnClickListener {
            requestNeededPermissions()
            triggerWidgetUpdate()
            Toast.makeText(this, "Memperbarui lokasi, jadwal & pengingat...", Toast.LENGTH_SHORT).show()
            updateLocationLabel()
            updateNotifLabel()
        }
        findViewById<Button>(R.id.btn_liquid_light).setOnClickListener { applyTheme("liquid_light") }
        findViewById<Button>(R.id.btn_liquid_dark).setOnClickListener { applyTheme("liquid_dark") }
        findViewById<Button>(R.id.btn_clear).setOnClickListener { applyTheme("clear") }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERM_REQ_CODE) {
            val prefs = getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
            val tvNotifStatus = findViewById<TextView>(R.id.tv_notif_status)
            val hasNotif = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else true
            tvNotifStatus.text = if (hasNotif) {
                "Notifikasi pengingat: Aktif"
            } else {
                "Notifikasi pengingat: Izin belum aktif"
            }

            PrayerScheduler.scheduleFromPrefs(this, prefs)
            val manager = AppWidgetManager.getInstance(this)
            val ids = manager.getAppWidgetIds(ComponentName(this, PrayerWidget::class.java))
            if (ids.isNotEmpty()) {
                val intent = Intent(this, PrayerWidget::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                sendBroadcast(intent)
            }
        }
    }
}
