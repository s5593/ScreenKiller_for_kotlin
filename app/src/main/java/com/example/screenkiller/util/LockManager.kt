package com.example.screenkiller.util

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.example.screenkiller.accessibility.LockAccessibilityService

object LockManager {
    fun turnScreenOff(context: Context): Boolean {
        val service = LockAccessibilityService.instance
        return if (service != null) {
            service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN)
        } else {
            context.startActivity(
                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            false
        }
    }
}
