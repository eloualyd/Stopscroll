package com.stopscroll.accessibility

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.stopscroll.blocking.BlockController
import com.stopscroll.detection.AppDetector

class ScrollAccessibilityService : AccessibilityService() {

    private val tag = "StopScroll"
    private var allowedDmReelDesc: String? = null
    private var inDmReelSession = false
    private var dmReelOpenedAt = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d(tag, "Accessibility service connected (BLOCKING ACTIVE)")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        val pkg = event.packageName?.toString() ?: return

        if (!AppDetector.isAppEnabled(this, pkg)) return

        when (pkg) {
            AppDetector.INSTAGRAM_PACKAGE -> handleInstagram(event)
            AppDetector.FACEBOOK_PACKAGE -> Log.d(tag, "Facebook event: ${event.className} desc='${event.contentDescription}'")
            AppDetector.FACEBOOK_LITE_PACKAGE -> Log.d(tag, "Facebook Lite event: ${event.className} desc='${event.contentDescription}'")
            AppDetector.TIKTOK_PACKAGE -> Log.d(tag, "TikTok active (rules pending)")
            AppDetector.YOUTUBE_PACKAGE -> Log.d(tag, "YouTube active (rules pending)")
        }
    }

    private fun handleInstagram(event: AccessibilityEvent) {
        val root = rootInActiveWindow ?: return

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
                BlockController.goBack(this, "Reel changed from '$allowedDmReelDesc' to '$currentReelDesc'")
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
