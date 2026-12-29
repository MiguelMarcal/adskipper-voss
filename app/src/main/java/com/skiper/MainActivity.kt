package com.skiper

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/** Shows whether the service is on, with a shortcut to the setting that turns it on. */
class MainActivity : Activity() {

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        status = TextView(this).apply {
            textSize = 20f
            gravity = Gravity.CENTER
        }
        val open = Button(this).apply {
            text = "Open accessibility settings"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        // Android blocks accessibility for downloaded apps until this is allowed on the app info page.
        val unblock = Button(this).apply {
            text = "Blocked? Open app info, then \u22EE > Allow restricted settings"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
            }
        }
        val padding = (24 * resources.displayMetrics.density).toInt()
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(padding, padding, padding, padding)
            addView(status)
            addView(open)
            addView(unblock)
        })
    }

    override fun onResume() {
        super.onResume()
        status.text = if (isServiceOn()) {
            "AdSkipper is ON.\nJust open YouTube."
        } else {
            "AdSkipper is OFF.\nTap below, then Installed apps > AdSkipper VOSS > On."
        }
    }

    private fun isServiceOn(): Boolean {
        val me = ComponentName(this, SkipAdService::class.java)
        return Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            .orEmpty()
            .split(':')
            .any { ComponentName.unflattenFromString(it) == me }
    }
}
