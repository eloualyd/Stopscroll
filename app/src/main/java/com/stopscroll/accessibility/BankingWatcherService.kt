package com.stopscroll.accessibility

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log

class BankingWatcherService : Service() {

    private val tag = "StopScroll"
    private val channelId = "stopscroll_banking_watcher"
    private val notifId = 1002
    private val pollMs = 1500L
    private val handler = Handler(Looper.getMainLooper())
    private var sawBankingApp = false
    private var startedAt = 0L

    private val checkRunnable = object : Runnable {
        override fun run() {
            val currentPkg = getForegroundPackage()
            val elapsed = System.currentTimeMillis() - startedAt

            if (currentPkg == ScrollAccessibilityService.LBANKALIK_PACKAGE) {
                sawBankingApp = true
            } else if (currentPkg != null && (sawBankingApp || elapsed > 5000L)) {
                Log.d(tag, "Left banking app (now in $currentPkg) — re-enabling StopScroll")
                ScrollAccessibilityService.enableNow(this@BankingWatcherService)
                stopSelf()
                return
            }

            // Safety timeout: stop watching after 15 minutes max
            if (elapsed > 15 * 60 * 1000L) {
                Log.d(tag, "Watcher timeout — stopping")
                stopSelf()
                return
            }

            handler.postDelayed(this, pollMs)
        }
    }

    override fun onCreate() {
        super.onCreate()
        startedAt = System.currentTimeMillis()
        createNotificationChannel()
        startForeground(notifId, buildNotification())
        handler.postDelayed(checkRunnable, pollMs)
        Log.d(tag, "BankingWatcherService started")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacks(checkRunnable)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun getForegroundPackage(): String? {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val end = System.currentTimeMillis()
        val events = usm.queryEvents(end - 5000L, end)
        val event = UsageEvents.Event()
        var lastPkg: String? = null

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                lastPkg = event.packageName
            }
        }
        return lastPkg
    }

    private fun createNotificationChannel() {
        val nm = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            channelId,
            "StopScroll Banking Pause",
            NotificationManager.IMPORTANCE_LOW
        )
        nm.createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        return Notification.Builder(this, channelId)
            .setContentTitle("StopScroll paused for banking")
            .setContentText("Will re-enable automatically when you leave L'bankalik")
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .build()
    }
}
