package com.antilag.boost

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val keys = arrayOf(
        "window_animation_scale",
        "transition_animation_scale",
        "animator_duration_scale"
    )
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (resources.displayMetrics.density * 20).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(pad, pad * 2, pad, pad)
        }

        root.addView(TextView(this).apply {
            text = "Anti-Lag"
            textSize = 28f
        })

        status = TextView(this).apply {
            textSize = 15f
            setPadding(0, pad, 0, pad)
            setTextIsSelectable(true)
            text = "One-time setup: open LADB and run\n\n" +
                "pm grant com.antilag.boost android.permission.WRITE_SECURE_SETTINGS\n\n" +
                "Then tap Boost."
        }
        root.addView(status)

        addButton(root, "Boost (animations 0.5x)") { apply(0.5f) }
        addButton(root, "Undo (animations 1x)") { apply(1f) }
        addButton(root, "Open Game Turbo") {
            open(packageManager.getLaunchIntentForPackage("com.miui.securitycenter"))
        }
        addButton(root, "Battery settings") {
            open(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))
        }
        setContentView(root)
    }

    private fun addButton(parent: LinearLayout, label: String, onTap: () -> Unit) {
        parent.addView(Button(this).apply {
            text = label
            setOnClickListener { onTap() }
        }, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))
    }

    private fun apply(value: Float) {
        try {
            keys.forEach { Settings.Global.putFloat(contentResolver, it, value) }
            status.text = "Done. Animations set to ${value}x."
        } catch (e: SecurityException) {
            status.text = "Permission missing. Run this in LADB, then tap again:\n\n" +
                "pm grant com.antilag.boost android.permission.WRITE_SECURE_SETTINGS"
        }
    }

    private fun open(intent: Intent?) {
        try {
            if (intent == null) throw IllegalStateException()
            startActivity(intent)
        } catch (e: Exception) {
            status.text = "Couldn't open that screen on this phone."
        }
    }
}
