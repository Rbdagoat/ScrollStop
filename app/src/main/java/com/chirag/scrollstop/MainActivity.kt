package com.chirag.scrollstop

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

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
            text = "Your personal anti-doomscroll system."
            textSize = 18f
        }

        val button = Button(this).apply {
            text = "Accessibility settings"
            setOnClickListener {
                startActivity(
                    android.content.Intent(
                        android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS
                    )
                )
            }
        }

        layout.addView(title)
        layout.addView(description)
        layout.addView(button)

        setContentView(layout)
    }
}
