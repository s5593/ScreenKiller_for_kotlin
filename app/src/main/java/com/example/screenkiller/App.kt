package com.example.screenkiller

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        // Foreground Service용 채널
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(
                "overlay_service",
                "ScreenKiller Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }
}
