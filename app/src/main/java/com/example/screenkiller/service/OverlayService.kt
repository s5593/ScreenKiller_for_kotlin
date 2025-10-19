package com.example.screenkiller.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.*
import android.widget.ImageView
import androidx.core.app.NotificationCompat
import com.example.screenkiller.SettingActivity
import com.example.screenkiller.data.AppPreferences
import com.example.screenkiller.util.LockManager

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var handleView: View? = null
    private var params: WindowManager.LayoutParams? = null

    override fun onCreate() {
        super.onCreate()
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= 34) {
            // targetSdk 34+ : 타입 함께 전달 (Manifest에도 foregroundServiceType 지정 필요)
            startForeground(1001, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(1001, notification)
        }

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createHandle()
    }

    private fun buildNotification(): Notification {
        val pi = PendingIntent.getActivity(
            this, 0, Intent(this, SettingActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, "overlay_service")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("ScreenKiller 실행 중")
            .setContentText("잠금 핸들이 표시되고 있습니다")
            .setOngoing(true)
            .setContentIntent(pi)
            .build()
    }

    private fun createHandle() {
        val image = ImageView(this).apply {
            setImageResource(android.R.drawable.ic_lock_lock)
            alpha = 0.9f
            isClickable = true
            isFocusable = false
        }

        val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = AppPreferences.getHandleX(this@OverlayService)
            y = AppPreferences.getHandleY(this@OverlayService)
        }

        image.setOnLongClickListener {
            LockManager.turnScreenOff(this)
        }

        image.setOnTouchListener(object : View.OnTouchListener {
            private var lastX = 0
            private var lastY = 0
            private var downX = 0
            private var downY = 0
            override fun onTouch(v: View?, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        lastX = params!!.x
                        lastY = params!!.y
                        downX = event.rawX.toInt()
                        downY = event.rawY.toInt()
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params!!.x = lastX + (event.rawX.toInt() - downX)
                        params!!.y = lastY + (event.rawY.toInt() - downY)
                        windowManager.updateViewLayout(handleView, params)
                    }
                    MotionEvent.ACTION_UP -> {
                        AppPreferences.setHandlePosition(this@OverlayService, params!!.x, params!!.y)
                    }
                }
                return false
            }
        })

        handleView = image
        windowManager.addView(handleView, params)
    }

    override fun onDestroy() {
        super.onDestroy()
        handleView?.let { windowManager.removeView(it) }
        handleView = null
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
