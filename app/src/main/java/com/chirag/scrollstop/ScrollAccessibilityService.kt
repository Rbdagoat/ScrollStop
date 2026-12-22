package com.chirag.scrollstop

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.graphics.Rect
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.ArrayDeque
import java.util.concurrent.Executors

class ScrollAccessibilityService : AccessibilityService() {

    private val executor = Executors.newSingleThreadExecutor()

    private var lastSnapshotAt = 0L
    private var lastContentEventAt = 0L

    private val prefs by lazy {
        getSharedPreferences("diagnostics", MODE_PRIVATE)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return

        if (!prefs.getBoolean("logging", false)) return

        if (event.packageName?.toString() != "com.instagram.android") return

        val now = System.currentTimeMillis()

        // Content-change events can be extremely frequent.
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
            if (now - lastContentEventAt < 500) return
            lastContentEventAt = now
        }

        val record = JSONObject().apply {
            put("timestamp", now)
            put("package", "com.instagram.android")
            put("eventType", event.eventType)
            put("eventName", eventName(event.eventType))
            put("className", event.className?.toString() ?: "")
            put("fromIndex", event.fromIndex)
            put("toIndex", event.toIndex)
            put("itemCount", event.itemCount)
            put("contentChangeTypes", event.contentChangeTypes)
            put("scrollX", event.scrollX)
            put("scrollY", event.scrollY)
        }

        // Sample the active Instagram UI hierarchy at most once per second.
        if (now - lastSnapshotAt >= 1000) {
            lastSnapshotAt = now

            val root = rootInActiveWindow

            if (root != null) {
                if (root.packageName?.toString() == "com.instagram.android") {
                    record.put("hierarchy", collectStructure(root))
                } else {
                    root.recycle()
                    record.put("hierarchy", JSONArray())
                }
            } else {
                record.put("hierarchy", JSONArray())
            }
        }

        executor.execute {
            appendRecord(record)
        }
    }

    private fun collectStructure(root: AccessibilityNodeInfo): JSONArray {
        val result = JSONArray()
        val queue = ArrayDeque<Pair<AccessibilityNodeInfo, Int>>()

        queue.addLast(root to 0)

        val maxNodes = 250
        val maxDepth = 12

        while (queue.isNotEmpty() && result.length() < maxNodes) {
            val (node, depth) = queue.removeFirst()

            try {
                val childCount = node.childCount
                val bounds = Rect()
                node.getBoundsInScreen(bounds)

                val item = JSONObject().apply {
                    put("depth", depth)
                    put("className", node.className?.toString() ?: "")
                    put("resourceId", node.viewIdResourceName ?: "")
                    put("scrollable", node.isScrollable)
                    put("clickable", node.isClickable)
                    put("childCount", childCount)
                    put("visible", node.isVisibleToUser)

                    put("bounds", JSONObject().apply {
                        put("left", bounds.left)
                        put("top", bounds.top)
                        put("right", bounds.right)
                        put("bottom", bounds.bottom)
                    })
                }

                result.put(item)

                if (depth < maxDepth) {
                    val childrenToInspect = minOf(childCount, 40)

                    for (i in 0 until childrenToInspect) {
                        val child = node.getChild(i) ?: continue

                        if (result.length() + queue.size < maxNodes) {
                            queue.addLast(child to depth + 1)
                        } else {
                            child.recycle()
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w("ScrollStop", "Could not inspect UI structure")
            } finally {
                node.recycle()
            }
        }

        return result
    }

    private fun eventName(type: Int): String {
        return when (type) {
            AccessibilityEvent.TYPE_VIEW_SCROLLED -> "SCROLLED"
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> "WINDOW_CHANGED"
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> "CONTENT_CHANGED"
            AccessibilityEvent.TYPE_VIEW_SELECTED -> "VIEW_SELECTED"
            AccessibilityEvent.TYPE_VIEW_CLICKED -> "VIEW_CLICKED"
            else -> "OTHER"
        }
    }

    private fun appendRecord(record: JSONObject) {
        try {
            val file = File(filesDir, "scrollstop-diagnostics.jsonl")

            FileOutputStream(file, true).bufferedWriter(Charsets.UTF_8).use {
                it.append(record.toString())
                it.newLine()
            }
        } catch (e: Exception) {
            Log.e("ScrollStop", "Could not save diagnostic record")
        }
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        executor.shutdown()
        super.onDestroy()
    }
}
