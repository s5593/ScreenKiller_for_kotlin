// app/src/main/java/com/example/screenkiller/receiver/BootReceiver.kt
package com.example.screenkiller.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.util.Log
import com.example.screenkiller.data.AppPreferences
import com.example.screenkiller.service.OverlayService

class BootReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "BootReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        Log.d(TAG, "onReceive: $action")

        // 1) 앱 업데이트 후에도 다시 시작되도록 MY_PACKAGE_REPLACED 포함
        val shouldHandle = when (action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_LOCKED_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> true
            else -> false
        }
        if (!shouldHandle) return

        // 2) 사용자 설정 확인
        val autoStart = AppPreferences.isAutoStart(context)
        val overlayEnabled = AppPreferences.isOverlayEnabled(context)
        if (!autoStart || !overlayEnabled) {
            Log.d(TAG, "Auto-start disabled or overlay disabled. Skip starting service.")
            return
        }

        // 3) 오버레이 권한 체크 (없으면 시작 보류)
        if (!Settings.canDrawOverlays(context)) {
            Log.w(TAG, "Overlay permission not granted. Skip starting service.")
            return
        }

        // 4) API 레벨 분기: 26+에서는 startForegroundService 필수
        val serviceIntent = Intent(context, OverlayService::class.java)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
                Log.d(TAG, "startForegroundService(OverlayService) called.")
            } else {
                context.startService(serviceIntent)
                Log.d(TAG, "startService(OverlayService) called.")
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to start OverlayService on boot.", t)
        }
    }
}
