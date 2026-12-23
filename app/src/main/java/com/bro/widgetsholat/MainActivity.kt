package com.bro.widgetsholat

import android.Manifest
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val LOCATION_REQ_CODE = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
        val tvStatus = findViewById<TextView>(R.id.tv_status)
        val tvLocStatus = findViewById<TextView>(R.id.tv_loc_status)

        fun updateThemeLabel(theme: String) {
            val label = when (theme) {
                "blur_transparan" -> "Blur Transparan"
                "clear" -> "Clear"
                else -> "Blur Dark"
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

        fun requestLocationPermissionIfNeeded() {
            val fine = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
            val coarse = checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
            if (fine != PackageManager.PERMISSION_GRANTED && coarse != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ),
                    LOCATION_REQ_CODE
                )
            } else {
                triggerWidgetUpdate()
            }
        }

        fun applyTheme(theme: String) {
            prefs.edit().putString("theme", theme).apply()
            updateThemeLabel(theme)
            triggerWidgetUpdate()
        }

        updateThemeLabel(prefs.getString("theme", "blur_dark") ?: "blur_dark")
        updateLocationLabel()
        requestLocationPermissionIfNeeded()

        findViewById<Button>(R.id.btn_refresh_loc).setOnClickListener {
            requestLocationPermissionIfNeeded()
            triggerWidgetUpdate()
            Toast.makeText(this, "Memperbarui lokasi & jadwal sholat...", Toast.LENGTH_SHORT).show()
            updateLocationLabel()
        }
        findViewById<Button>(R.id.btn_blur_transparan).setOnClickListener { applyTheme("blur_transparan") }
        findViewById<Button>(R.id.btn_blur_dark).setOnClickListener { applyTheme("blur_dark") }
        findViewById<Button>(R.id.btn_clear).setOnClickListener { applyTheme("clear") }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_REQ_CODE) {
            val granted = grantResults.any { it == PackageManager.PERMISSION_GRANTED }
            if (granted) {
                Toast.makeText(this, "Izin lokasi diaktifkan!", Toast.LENGTH_SHORT).show()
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
}
