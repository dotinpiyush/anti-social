package com.focusfence.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager

class MonitorService : Service() {

    companion object {
        const val TAG = "MonitorService"
        const val CHANNEL_ID = "monitor_channel"
        const val NOTIF_ID = 1001
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
        // Default target package to monitor; users can change this in a future settings screen
        const val TARGET_PACKAGE = "com.instagram.android"
    }

    private val handler = Handler()
    private val checkRunnable = object : Runnable {
        override fun run() {
            checkForegroundApp()
            handler.postDelayed(this, 3000)
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_START) {
            createNotificationChannel()
            val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("FocusFence: monitoring")
                .setContentText("Monitoring target apps")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .build()

            startForeground(NOTIF_ID, notification)
            handler.post(checkRunnable)
        } else if (intent?.action == ACTION_STOP) {
            handler.removeCallbacks(checkRunnable)
            stopForeground(true)
            stopSelf()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacks(checkRunnable)
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Monitor", NotificationManager.IMPORTANCE_LOW)
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    private fun checkForegroundApp() {
        try {
            val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val now = System.currentTimeMillis()
            val events = usm.queryEvents(now - 5000, now)
            var lastPackage: String? = null
            val ev = UsageEvents.Event()
            while (events.hasNextEvent()) {
                events.getNextEvent(ev)
                if (ev.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                    lastPackage = ev.packageName
                }
            }
            if (lastPackage != null) {
                Log.d(TAG, "Foreground: $lastPackage")
                if (lastPackage == TARGET_PACKAGE) {
                    // Notify user that they opened the target app
                    val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    val notif = NotificationCompat.Builder(this, CHANNEL_ID)
                        .setContentTitle("FocusFence")
                        .setContentText("Detected opening of target app: $lastPackage")
                        .setSmallIcon(android.R.drawable.ic_dialog_alert)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .build()
                    nm.notify((System.currentTimeMillis() % 10000).toInt(), notif)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "checkForegroundApp error", e)
        }
    }
}
