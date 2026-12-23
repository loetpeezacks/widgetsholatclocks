package com.bro.widgetsholat

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
        val tvStatus = findViewById<TextView>(R.id.tv_status)

        fun updateStatus(theme: String) {
            val label = when (theme) {
                "blur_transparan" -> "Blur Transparan"
                "clear" -> "Clear"
                else -> "Blur Dark"
            }
            tvStatus.text = "Tema aktif: $label"
        }

        fun applyTheme(theme: String) {
            prefs.edit().putString("theme", theme).apply()
            updateStatus(theme)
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

        updateStatus(prefs.getString("theme", "blur_dark") ?: "blur_dark")

        findViewById<Button>(R.id.btn_blur_transparan).setOnClickListener { applyTheme("blur_transparan") }
        findViewById<Button>(R.id.btn_blur_dark).setOnClickListener { applyTheme("blur_dark") }
        findViewById<Button>(R.id.btn_clear).setOnClickListener { applyTheme("clear") }
    }
}
