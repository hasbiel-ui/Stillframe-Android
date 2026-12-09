package com.stillframe.app

import android.accessibilityservice.AccessibilityService
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class StillframeAccessibilityService : AccessibilityService() {
    private var lastHomeActionAt = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_ENABLED, false)) return

        val packageName = event.packageName?.toString()?.lowercase() ?: return
        val shouldReturnHome = when (packageName) {
            TIKTOK, TIKTOK_LITE, TIKTOK_LEGACY -> true
            INSTAGRAM, YOUTUBE -> isShortVideoScreen(packageName, rootInActiveWindow)
            else -> false
        }
        if (!shouldReturnHome) return

        val now = SystemClock.elapsedRealtime()
        if (now - lastHomeActionAt < ACTION_COOLDOWN_MS) return
        lastHomeActionAt = now
        performGlobalAction(GLOBAL_ACTION_HOME)
    }

    private fun isShortVideoScreen(
        packageName: String,
        root: AccessibilityNodeInfo?
    ): Boolean {
        if (root == null) return false
        val ids = mutableListOf<String>()
        collectViewIds(root, ids, MAX_NODES)
        return when (packageName) {
            INSTAGRAM -> ids.any { id ->
                id.contains("reel_viewer") ||
                    id.contains("reels_viewer") ||
                    id.contains("clips_viewer") ||
                    id.contains("clips_video_container") ||
                    id.contains("reel_media")
            }
            YOUTUBE -> ids.any { id ->
                id.contains("reel_player") ||
                    id.contains("reel_watch") ||
                    id.contains("shorts_player") ||
                    id.contains("shorts_container") ||
                    id.contains("shorts_video")
            }
            else -> false
        }
    }

    private fun collectViewIds(
        node: AccessibilityNodeInfo,
        output: MutableList<String>,
        remaining: Int
    ) {
        if (remaining <= 0 || output.size >= MAX_NODES) return
        node.viewIdResourceName?.let { output.add(it.lowercase()) }
        for (index in 0 until node.childCount) {
            if (output.size >= MAX_NODES) break
            val child = node.getChild(index) ?: continue
            collectViewIds(child, output, remaining - 1)
        }
    }

    override fun onInterrupt() = Unit

    companion object {
        private const val PREFS_NAME = "stillframe_prefs"
        private const val KEY_ENABLED = "protection_enabled"
        private const val TIKTOK = "com.zhiliaoapp.musically"
        private const val TIKTOK_LITE = "com.zhiliaoapp.musically.go"
        private const val TIKTOK_LEGACY = "com.ss.android.ugc.trill"
        private const val INSTAGRAM = "com.instagram.android"
        private const val YOUTUBE = "com.google.android.youtube"
        private const val ACTION_COOLDOWN_MS = 2_500L
        private const val MAX_NODES = 450
    }
}
