package com.stopscroll.accessibility

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.stopscroll.blocking.BlockController
import com.stopscroll.detection.AppDetector

class ScrollAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: ScrollAccessibilityService? = null
            private set

        const val LBANKALIK_PACKAGE = "com.attijariwafabank.lbankalik"

        // Packages that immediately disable this service on launch
        val bankingAutoDisablePackages = setOf(
            LBANKALIK_PACKAGE
        )

        val allowedTargetPackages = setOf(
            AppDetector.INSTAGRAM_PACKAGE,
            AppDetector.FACEBOOK_PACKAGE,
            AppDetector.FACEBOOK_LITE_PACKAGE,
            AppDetector.TIKTOK_PACKAGE,
            AppDetector.YOUTUBE_PACKAGE
        )


        fun enableNow(context: android.content.Context): Boolean {
            return try {
                val component = "${context.packageName}/${ScrollAccessibilityService::class.java.name}"
                val resolver = context.contentResolver
                val existing = android.provider.Settings.Secure.getString(
                    resolver,
                    android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
                ).orEmpty()

                val updated = if (existing.isBlank()) {
                    component
                } else if (existing.split(":").contains(component)) {
                    existing
                } else {
                    "$existing:$component"
                }

                android.provider.Settings.Secure.putString(
                    resolver,
                    android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
                    updated
                )
                android.provider.Settings.Secure.putString(
                    resolver,
                    android.provider.Settings.Secure.ACCESSIBILITY_ENABLED,
                    "1"
                )
                true
            } catch (e: SecurityException) {
                false
            }
        }

        fun disableNow(): Boolean {
            val service = instance ?: return false
            service.disableSelf()
            return true
        }
    }

    private val tag = "StopScroll"
    private var allowedDmReelDesc: String? = null
    private var inDmReelSession = false
    private var dmReelOpenedAt = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Log.d(tag, "Accessibility service connected (strict allowlist + banking auto-disable)")
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        val pkg = event.packageName?.toString() ?: return

        // Auto-disable immediately on banking app launch (never inspect or read UI)
        if (pkg in bankingAutoDisablePackages) {
            Log.d(tag, "Banking app detected ($pkg) — starting watcher & calling disableSelf()")
            val watcherIntent = android.content.Intent(this, BankingWatcherService::class.java)
            androidx.core.content.ContextCompat.startForegroundService(this, watcherIntent)
            disableSelf()
            return
        }

        // Immediate allowlist guard: never inspect, log, or act on non-target apps
        if (pkg !in allowedTargetPackages) return

        // Respect per-app toggle
        if (!AppDetector.isAppEnabled(this, pkg)) return

        when (pkg) {
            AppDetector.INSTAGRAM_PACKAGE -> handleInstagram(event)
            AppDetector.FACEBOOK_PACKAGE -> logAppNodes("FB", event)
            AppDetector.FACEBOOK_LITE_PACKAGE -> handleFacebookLite(event)
            AppDetector.TIKTOK_PACKAGE -> Log.d(tag, "TikTok active (rules pending)")
            AppDetector.YOUTUBE_PACKAGE -> Log.d(tag, "YouTube active (rules pending)")
        }
    }

    private fun handleFacebookLite(event: AccessibilityEvent) {
        logAppNodes("FB_LITE", event)
        if (event.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED &&
            event.className?.toString() == "androidx.recyclerview.widget.RecyclerView"
        ) {
            BlockController.goBack(this, "FB_LITE RecyclerView scroll")
        }
    }

    private fun logAppNodes(label: String, event: AccessibilityEvent) {
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
            event.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED
        ) {
            val eventName = AccessibilityEvent.eventTypeToString(event.eventType)
            Log.d(tag, "[$label] $eventName class=${event.className} desc=${event.contentDescription} text=${event.text}")
            val root = rootInActiveWindow ?: return
            if (root.packageName?.toString() !in allowedTargetPackages) return
            dumpNodes(label, root, 0)
        }
    }

    private fun dumpNodes(label: String, node: AccessibilityNodeInfo?, depth: Int) {
        if (node == null || depth > 12) return
        val id = node.viewIdResourceName
        val desc = node.contentDescription
        val text = node.text
        if (!id.isNullOrBlank() || !desc.isNullOrBlank() || !text.isNullOrBlank()) {
            Log.d(tag, "  [$label d=$depth] cls=${node.className} id=$id desc=$desc text=$text selected=${node.isSelected}")
        }
        for (i in 0 until node.childCount) {
            dumpNodes(label, node.getChild(i), depth + 1)
        }
    }

    private fun handleInstagram(event: AccessibilityEvent) {
        val root = rootInActiveWindow ?: return
        if (root.packageName?.toString() != AppDetector.INSTAGRAM_PACKAGE) return

        val clipsTab = findById(root, AppDetector.ID_CLIPS_TAB)
        val isReelsTabSelected = clipsTab?.isSelected == true
        val clipsPager = findById(root, AppDetector.ID_CLIPS_VIEWER_PAGER)
        val isInReelsViewer = clipsPager != null

        if (isReelsTabSelected) {
            resetDmSession()
            BlockController.goBack(this, "Reels tab selected")
            return
        }

        if (isInReelsViewer) {
            val currentReelDesc = findById(root, AppDetector.ID_CLIPS_MEDIA_COMPONENT)
                ?.contentDescription?.toString()

            if (!inDmReelSession) {
                inDmReelSession = true
                allowedDmReelDesc = currentReelDesc
                dmReelOpenedAt = System.currentTimeMillis()
                Log.d(tag, "DM Reel ALLOWED (single): $allowedDmReelDesc")
                return
            }

            if (event.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED &&
                event.className?.toString() == "androidx.viewpager.widget.ViewPager" &&
                System.currentTimeMillis() - dmReelOpenedAt > 1000L
            ) {
                resetDmSession()
                BlockController.goBack(this, "Scrolled past DM Reel")
                return
            }

            if (!allowedDmReelDesc.isNullOrBlank() &&
                !currentReelDesc.isNullOrBlank() &&
                currentReelDesc != allowedDmReelDesc
            ) {
                resetDmSession()
                BlockController.goBack(this, "Reel changed from $allowedDmReelDesc to $currentReelDesc")
                return
            }
        } else {
            if (inDmReelSession) {
                Log.d(tag, "Exited DM Reel session")
                resetDmSession()
            }
        }
    }

    private fun resetDmSession() {
        inDmReelSession = false
        allowedDmReelDesc = null
        dmReelOpenedAt = 0L
    }

    private fun findById(root: AccessibilityNodeInfo, id: String): AccessibilityNodeInfo? {
        val matches = root.findAccessibilityNodeInfosByViewId(id)
        return matches?.firstOrNull()
    }

    override fun onInterrupt() {
        Log.d(tag, "Accessibility service interrupted")
    }
}
