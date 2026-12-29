package com.skiper

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Taps YouTube's "Skip" button when it shows up.
 *
 * Android wakes this service when YouTube's screen changes. While YouTube is visible it also
 * checks once a second, in case a change was not reported.
 */
class SkipAdService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private val check = Runnable { checkScreen() }
    private var attempts = 0
    private var lastAttemptAt = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent) = checkScreen()

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        handler.removeCallbacks(check)
        super.onDestroy()
    }

    private fun checkScreen() {
        handler.removeCallbacks(check)

        val youtube = windows.mapNotNull { it.root }.filter { it.packageName == YOUTUBE }
        if (youtube.isEmpty()) {
            attempts = 0
            return // YouTube is closed: sleep until its next event.
        }
        handler.postDelayed(check, CHECK_EVERY_MS)

        val button = youtube.firstNotNullOfOrNull { findSkipButton(it) }
        if (button == null) {
            attempts = 0
            return
        }
        press(button)
    }

    private fun findSkipButton(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        for (id in BUTTON_IDS) {
            root.findAccessibilityNodeInfosByViewId("$YOUTUBE:id/$id")
                .firstOrNull { it.isVisibleToUser }
                ?.let { return it }
        }
        // Fallback for when YouTube renames its IDs. The whole label has to match, so that
        // "Skip forward 10 seconds" or a video title is never pressed.
        for (word in LABEL_WORDS) {
            root.findAccessibilityNodeInfosByText(word)
                .firstOrNull { it.isVisibleToUser && (isSkipLabel(it.text) || isSkipLabel(it.contentDescription)) }
                ?.let { return it }
        }
        return null
    }

    private fun isSkipLabel(label: CharSequence?) =
        label != null && SKIP_LABEL.matches(label.trim())

    private fun press(button: AccessibilityNodeInfo) {
        val now = SystemClock.uptimeMillis()
        if (attempts >= MAX_ATTEMPTS || now - lastAttemptAt < RETRY_AFTER_MS) return
        lastAttemptAt = now
        attempts++

        // Try a normal click first. If the button is still there after that, tap the screen on it,
        // but only if the user turned that on.
        val mayTap = screenTapAllowed
        val clicked = (attempts <= CLICKS_BEFORE_TAP || !mayTap) && click(button)
        if (!clicked && mayTap) tap(button)
        val result = if (clicked) "click" else if (mayTap) "tap" else "nothing (not clickable, screen tap is off)"
        Log.i(TAG, "Attempt $attempts by $result on ${button.viewIdResourceName}")
    }

    private fun click(button: AccessibilityNodeInfo): Boolean {
        var node: AccessibilityNodeInfo? = button
        repeat(3) { // The label itself is often not clickable, but the box around it is.
            val current = node ?: return false
            if (current.isClickable) return current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            node = current.parent
        }
        return false
    }

    private fun tap(button: AccessibilityNodeInfo) {
        val bounds = Rect().also { button.getBoundsInScreen(it) }
        if (bounds.isEmpty || bounds.left < 0 || bounds.top < 0) return
        val point = Path().apply { moveTo(bounds.exactCenterX(), bounds.exactCenterY()) }
        val stroke = GestureDescription.StrokeDescription(point, 0, 50)
        dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(), null, null)
    }

    private companion object {
        const val TAG = "Skiper"
        const val YOUTUBE = "com.google.android.youtube"

        const val CHECK_EVERY_MS = 1000L
        const val RETRY_AFTER_MS = 600L
        const val CLICKS_BEFORE_TAP = 2
        const val MAX_ATTEMPTS = 6

        val BUTTON_IDS = listOf("skip_ad_button", "skip_ad_button_text")

        // English, Spanish, Portuguese, French, German, Italian.
        val LABEL_WORDS = listOf("skip", "omitir", "saltar", "pular", "ignorar", "passer", "überspringen", "salta")
        val SKIP_LABEL = Regex(
            "skip( ads?)?|(omitir|saltar)( an[uú]ncios?)?|pular( an[uú]ncios?)?|ignorar an[uú]ncios?" +
                "|passer( (l['’]annonce|les annonces))?|(werbung )?überspringen|salta( (annuncio|annunci))?",
            RegexOption.IGNORE_CASE,
        )
    }
}
