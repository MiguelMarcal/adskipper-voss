package com.skiper

import android.content.Context

private val Context.options get() = getSharedPreferences("options", Context.MODE_PRIVATE)

/**
 * Whether AdSkipper may tap the screen when clicking the button does not work.
 *
 * Off by default: the tap lands wherever the button claims to be, so an app posing as YouTube
 * could aim it at something else, such as "Allow" on a permission prompt.
 */
var Context.screenTapAllowed: Boolean
    get() = options.getBoolean("screen_tap", false)
    set(value) = options.edit().putBoolean("screen_tap", value).apply()
