package com.stopscroll.blocking

import android.accessibilityservice.AccessibilityService
import android.util.Log

object BlockController {
    private const val TAG = "StopScroll"
    private var lastActionTime = 0L

    fun goBack(service: AccessibilityService, reason: String) {
        val now = System.currentTimeMillis()
        if (now - lastActionTime < 700L) return
        lastActionTime = now

        Log.d(TAG, "BLOCK -> GLOBAL_ACTION_BACK ($reason)")
        service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
    }
}
