package com.skiper

import android.app.AlertDialog
import android.content.Context
import android.content.DialogInterface
import android.graphics.Rect
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import android.widget.Switch
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.annotation.RealObject
import org.robolectric.shadows.ShadowAccessibilityNodeInfo
import org.robolectric.shadows.ShadowAlertDialog
import org.robolectric.util.ReflectionHelpers

/** The screen tap must never happen unless the user turned it on and accepted the risk. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], shadows = [SearchableNode::class])
class ScreenTapTest {

    private val context: Context get() = RuntimeEnvironment.getApplication()

    @Test
    fun offByDefault_onlyClicks() {
        val (clicks, taps) = showStuckSkipButton()
        assertEquals(6, clicks)
        assertEquals(0, taps)
    }

    @Test
    fun offByDefault_doesNothingWhenButtonIsNotClickable() {
        assertEquals(0 to 0, showStuckSkipButton(clickable = false))
    }

    @Test
    fun turnedOn_tapsAfterTwoClicks() {
        context.screenTapAllowed = true
        assertEquals(2 to 4, showStuckSkipButton())
    }

    @Test
    fun turnedOn_tapsWhenButtonIsNotClickable() {
        context.screenTapAllowed = true
        assertEquals(0 to 6, showStuckSkipButton(clickable = false))
    }

    @Test
    fun findsButtonByLabelWhenIdChanges() {
        assertEquals(6 to 0, showStuckSkipButton(id = "renamed", label = "Saltar anuncios"))
        assertEquals(0 to 0, showStuckSkipButton(id = "renamed", label = "Skip forward 10 seconds"))
    }

    @Test
    fun ignoresOtherApps() {
        context.screenTapAllowed = true
        assertEquals(0 to 0, showStuckSkipButton(app = "com.example.fake"))
    }

    @Test
    fun switch_staysOffUntilRiskIsAccepted() {
        val switch = openSwitch()
        assertFalse(switch.isChecked)

        switch.performClick()
        assertFalse(switch.isChecked)
        assertTrue(shadowOf(dialog()).message.toString().contains("malicious app"))
        press(DialogInterface.BUTTON_NEGATIVE)
        assertFalse(switch.isChecked)
        assertFalse(context.screenTapAllowed)

        switch.performClick()
        press(DialogInterface.BUTTON_POSITIVE)
        assertTrue(switch.isChecked)
        assertTrue(context.screenTapAllowed)
        assertTrue(openSwitch().isChecked)

        switch.performClick()
        assertFalse(context.screenTapAllowed)
    }

    /** Shows a Skip button that never goes away for 10 seconds. Returns the clicks and taps it got. */
    private fun showStuckSkipButton(
        app: String = "com.google.android.youtube",
        clickable: Boolean = true,
        id: String = "skip_ad_button",
        label: String = "Skip",
    ): Pair<Int, Int> {
        var clicks = 0
        val button = node(app).apply {
            viewIdResourceName = "$app:id/$id"
            text = label
            isClickable = clickable
            setBoundsInScreen(Rect(100, 100, 200, 150))
        }
        shadowOf(button).setOnPerformActionListener { action, _ ->
            if (action == AccessibilityNodeInfo.ACTION_CLICK) clicks++
            true
        }
        val root = node(app)
        shadowOf(root).addChild(button)
        listOf(button, root).forEach { seal(it) }
        val window = AccessibilityWindowInfo.obtain()
        shadowOf(window).setRoot(root)

        val service = Robolectric.setupService(SkipAdService::class.java)
        shadowOf(service).setWindows(listOf(window))
        service.onAccessibilityEvent(AccessibilityEvent.obtain())
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(10))
        return clicks to shadowOf(service).gesturesDispatched.size
    }

    private fun node(app: String) = AccessibilityNodeInfo.obtain().apply {
        packageName = app
        isVisibleToUser = true
    }

    /** Android seals nodes before it hands them to a service. */
    private fun seal(node: AccessibilityNodeInfo) {
        ReflectionHelpers.callInstanceMethod<Unit>(
            node, "setSealed", ReflectionHelpers.ClassParameter.from(Boolean::class.javaPrimitiveType, true),
        )
    }

    private fun openSwitch(): Switch {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        return find(activity.window.decorView)!!
    }

    private fun find(view: View): Switch? = when (view) {
        is Switch -> view
        is ViewGroup -> (0 until view.childCount).firstNotNullOfOrNull { find(view.getChildAt(it)) }
        else -> null
    }

    private fun dialog() = ShadowAlertDialog.getLatestDialog() as AlertDialog

    private fun press(which: Int) {
        dialog().getButton(which).performClick()
        shadowOf(Looper.getMainLooper()).idle()
    }
}

/** Robolectric does not implement searching for nodes, so this does it the way Android documents it. */
@Implements(AccessibilityNodeInfo::class)
class SearchableNode : ShadowAccessibilityNodeInfo() {

    @RealObject
    private lateinit var self: AccessibilityNodeInfo

    @Implementation
    fun findAccessibilityNodeInfosByViewId(viewId: String): List<AccessibilityNodeInfo> =
        tree(self).filter { it.viewIdResourceName == viewId }

    @Implementation
    fun findAccessibilityNodeInfosByText(text: String): List<AccessibilityNodeInfo> =
        tree(self).filter { node ->
            listOf(node.text, node.contentDescription).any { it?.contains(text, ignoreCase = true) == true }
        }

    private fun tree(node: AccessibilityNodeInfo): List<AccessibilityNodeInfo> =
        listOf(node) + (0 until node.childCount).flatMap { tree(node.getChild(it)) }
}
