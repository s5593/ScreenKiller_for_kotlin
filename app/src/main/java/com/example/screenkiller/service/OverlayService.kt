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
            startForeground(
                1001,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(1001, notification)
        }

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createHandle()
    }

    private fun buildNotification(): Notification {
        val pi = PendingIntent.getActivity(
            this, 0,
            Intent(this, SettingActivity::class.java),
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

        // ✅ 클릭하면 화면 잠금
        image.setOnClickListener {
            // 여기서 LockManager가 접근성 서비스 켜져 있으면 즉시 화면 잠금
            // 안 켜져 있으면 접근성 설정 화면으로 이동
            LockManager.turnScreenOff(this)
        }

        // ✅ 드래그 + 위치 저장 + performClick 연결
        image.setOnTouchListener(object : View.OnTouchListener {
            private var lastX = 0
            private var lastY = 0
            private var downX = 0
            private var downY = 0
            private var isDragging = false

            // 너무 작은 움직임은 클릭으로 처리하기 위한 기준
            private val touchSlop = ViewConfiguration.get(this@OverlayService).scaledTouchSlop

            override fun onTouch(v: View?, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        lastX = params!!.x
                        lastY = params!!.y
                        downX = event.rawX.toInt()
                        downY = event.rawY.toInt()
                        isDragging = false
                    }

                    MotionEvent.ACTION_MOVE -> {
                        val dx = event.rawX.toInt() - downX
                        val dy = event.rawY.toInt() - downY

                        // 일정 이상 움직이면 드래그로 판단
                        if (!isDragging && (kotlin.math.abs(dx) > touchSlop || kotlin.math.abs(dy) > touchSlop)) {
                            isDragging = true
                        }

                        if (isDragging) {
                            params!!.x = lastX + dx
                            params!!.y = lastY + dy
                            windowManager.updateViewLayout(handleView, params)
                        }
                    }

                    MotionEvent.ACTION_UP -> {
                        // 손 뗐을 때 드래그가 아니었다면 클릭으로 처리
                        if (!isDragging) {
                            v?.performClick()
                        }
                        // 위치 저장
                        AppPreferences.setHandlePosition(
                            this@OverlayService,
                            params!!.x,
                            params!!.y
                        )
                    }
                }
                // 우리가 터치를 모두 처리했으니 true 반환
                return true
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
