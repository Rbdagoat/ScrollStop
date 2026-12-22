package com.chirag.scrollstop

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent

class ScrollAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return

        if (event.packageName?.toString() != "com.instagram.android") return

        val type = when (event.eventType) {
            AccessibilityEvent.TYPE_VIEW_SCROLLED -> "SCROLLED"
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> "WINDOW_CHANGED"
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> "CONTENT_CHANGED"
            AccessibilityEvent.TYPE_VIEW_SELECTED -> "VIEW_SELECTED"
            AccessibilityEvent.TYPE_VIEW_CLICKED -> "VIEW_CLICKED"
            else -> "OTHER"
        }

        if (type == "OTHER") return

        Log.d(
            "ScrollStop",
            "TYPE=$type (${event.eventType}) " +
            "CLASS=${event.className} " +
            "FROM=${event.fromIndex} " +
            "TO=${event.toIndex} " +
            "COUNT=${event.itemCount}"
        )
    }

    override fun onInterrupt() {}
}
