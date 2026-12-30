package com.stopscroll.accessibility

import android.content.Intent
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class StopScrollTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    override fun onClick() {
        super.onClick()
        val wasRunning = ScrollAccessibilityService.disableNow()
        if (!wasRunning) {
            val reenabled = ScrollAccessibilityService.enableNow(this)
            if (!reenabled) {
                val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivityAndCollapse(intent)
            }
        }
        updateTile()
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val active = ScrollAccessibilityService.instance != null
        tile.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = if (active) "StopScroll: ON" else "StopScroll: OFF"
        tile.updateTile()
    }
}
