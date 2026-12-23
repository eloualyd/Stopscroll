package com.stopscroll.detection

import android.content.Context

data class TargetApp(
    val name: String,
    val subtitle: String,
    val packageName: String,
    val defaultEnabled: Boolean = true
)

object AppDetector {
    const val INSTAGRAM_PACKAGE = "com.instagram.android"
    const val TIKTOK_PACKAGE = "com.zhiliaoapp.musically"
    const val YOUTUBE_PACKAGE = "com.google.android.youtube"
    const val FACEBOOK_PACKAGE = "com.facebook.katana"
    const val FACEBOOK_LITE_PACKAGE = "com.facebook.lite"

    const val ID_CLIPS_TAB = "com.instagram.android:id/clips_tab"
    const val ID_DIRECT_TAB = "com.instagram.android:id/direct_tab"
    const val ID_CLIPS_VIEWER_PAGER = "com.instagram.android:id/clips_viewer_view_pager"
    const val ID_CLIPS_MEDIA_COMPONENT = "com.instagram.android:id/clips_media_component"

    private const val PREFS_NAME = "stopscroll_prefs"

    val supportedApps = listOf(
        TargetApp(
            name = "Instagram",
            subtitle = "Block Reels tab • Allow 1 Reel from DM",
            packageName = INSTAGRAM_PACKAGE,
            defaultEnabled = true
        ),
        TargetApp(
            name = "Facebook",
            subtitle = "Reels detection ready to tune",
            packageName = FACEBOOK_PACKAGE,
            defaultEnabled = false
        ),
        TargetApp(
            name = "Facebook Lite",
            subtitle = "Reels detection ready to tune",
            packageName = FACEBOOK_LITE_PACKAGE,
            defaultEnabled = false
        ),
        TargetApp(
            name = "TikTok",
            subtitle = "Detection coming next",
            packageName = TIKTOK_PACKAGE,
            defaultEnabled = false
        ),
        TargetApp(
            name = "YouTube",
            subtitle = "Shorts detection coming next",
            packageName = YOUTUBE_PACKAGE,
            defaultEnabled = false
        )
    )

    fun isAppEnabled(context: Context, packageName: String): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val defaultVal = supportedApps.find { it.packageName == packageName }?.defaultEnabled ?: false
        return prefs.getBoolean(packageName, defaultVal)
    }

    fun setAppEnabled(context: Context, packageName: String, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(packageName, enabled).apply()
    }
}
