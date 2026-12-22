package com.chirag.scrollstop

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var loggingButton: Button
    private lateinit var statusText: TextView

    private val prefs by lazy {
        getSharedPreferences("diagnostics", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 60, 40, 40)
        }

        val title = TextView(this).apply {
            text = "ScrollStop"
            textSize = 32f
        }

        val description = TextView(this).apply {
            text = "Instagram diagnostic logger"
            textSize = 18f
        }

        val settingsButton = Button(this).apply {
            text = "Accessibility settings"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        loggingButton = Button(this).apply {
            setOnClickListener {
                val enabled = !prefs.getBoolean("logging", false)
                prefs.edit().putBoolean("logging", enabled).apply()
                refreshStatus()
            }
        }

        statusText = TextView(this).apply {
            textSize = 14f
        }

        layout.addView(title)
        layout.addView(description)
        layout.addView(settingsButton)
        layout.addView(loggingButton)
        layout.addView(statusText)

        setContentView(layout)
        refreshStatus()
    }

    private fun refreshStatus() {
        val enabled = prefs.getBoolean("logging", false)

        loggingButton.text =
            if (enabled) "Stop Logging" else "Start Logging"

        statusText.text = if (enabled) {
            "Logger active. Instagram events are being recorded locally."
        } else {
            "Logger stopped."
        }
    }

    override fun onResume() {
        super.onResume()

        if (::loggingButton.isInitialized) {
            refreshStatus()
        }
    }
}
