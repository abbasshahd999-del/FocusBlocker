package com.example.focusblockertest

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class FocusAccessibilityService : AccessibilityService() {

    private var blockScreenIsOpen = false

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {

        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return
        }

        val openedPackage = event.packageName?.toString() ?: return

        val prefs = getSharedPreferences(
            "FocusBlockerPrefs",
            MODE_PRIVATE
        )

        val focusActive = prefs.getBoolean("focusActive", false)
        val endTime = prefs.getLong("endTimeMillis", 0L)

        if (focusActive && System.currentTimeMillis() >= endTime) {
            prefs.edit()
                .putBoolean("focusActive", false)
                .apply()
            blockScreenIsOpen = false
            return
        }

        if (!focusActive) {
            blockScreenIsOpen = false
            return
        }

        if (openedPackage == packageName) {
            blockScreenIsOpen = false
            return
        }

        val selectedApps =
            prefs.getStringSet("selectedApps", emptySet()) ?: emptySet()

        if (openedPackage in selectedApps && !blockScreenIsOpen) {

            blockScreenIsOpen = true

            val intent = Intent(this, BlockScreenActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }

            startActivity(intent)
        }
    }

    override fun onInterrupt() {}

}