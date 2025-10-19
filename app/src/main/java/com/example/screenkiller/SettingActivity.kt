package com.example.screenkiller

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.screenkiller.data.AppPreferences
import com.example.screenkiller.service.OverlayService
import com.example.screenkiller.util.PermissionHelper

class SettingActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val overlayEnabled = remember { mutableStateOf(AppPreferences.isOverlayEnabled(this)) }
                val autoStart = remember { mutableStateOf(AppPreferences.isAutoStart(this)) }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("오버레이 사용", modifier = Modifier.weight(1f))
                        Switch(
                            checked = overlayEnabled.value,
                            onCheckedChange = {
                                overlayEnabled.value = it
                                AppPreferences.setOverlayEnabled(this@SettingActivity, it)
                            }
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("부팅 시 자동 실행", modifier = Modifier.weight(1f))
                        Switch(
                            checked = autoStart.value,
                            onCheckedChange = {
                                autoStart.value = it
                                AppPreferences.setAutoStart(this@SettingActivity, it)
                            }
                        )
                    }

                    Button(onClick = {
                        if (!PermissionHelper.ensureOverlayPermission(this@SettingActivity)) return@Button
                        if (Build.VERSION.SDK_INT >= 33 && !PermissionHelper.hasNotificationPermission(this@SettingActivity)) {
                            startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                            })
                            Toast.makeText(this@SettingActivity, "알림 권한을 허용해주세요.", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        startForegroundService(Intent(this@SettingActivity, OverlayService::class.java))
                        Toast.makeText(this@SettingActivity, "오버레이 시작", Toast.LENGTH_SHORT).show()
                    }) { Text("오버레이 시작") }

                    Button(onClick = {
                        stopService(Intent(this@SettingActivity, OverlayService::class.java))
                        Toast.makeText(this@SettingActivity, "오버레이 중지", Toast.LENGTH_SHORT).show()
                    }) { Text("오버레이 중지") }

                    Button(onClick = {
                        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        Toast.makeText(this@SettingActivity, "접근성 서비스에서 ScreenKiller를 활성화하세요.", Toast.LENGTH_LONG).show()
                    }) { Text("접근성 설정 열기") }

                    Button(onClick = {
                        if (Build.VERSION.SDK_INT >= 33) {
                            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                            if (!nm.areNotificationsEnabled()) {
                                startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                    putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                                })
                            } else {
                                Toast.makeText(this@SettingActivity, "알림 권한 이미 허용됨", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            Toast.makeText(this@SettingActivity, "Android 13 미만은 알림 권한 불필요", Toast.LENGTH_SHORT).show()
                        }
                    }) { Text("알림 권한 확인") }

                    Button(onClick = {
                        if (!Settings.canDrawOverlays(this@SettingActivity)) {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:$packageName")
                            )
                            startActivity(intent)
                        } else {
                            Toast.makeText(this@SettingActivity, "오버레이 권한 이미 허용됨", Toast.LENGTH_SHORT).show()
                        }
                    }) { Text("오버레이 권한 열기") }
                }
            }
        }
    }
}
