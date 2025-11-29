package com.example.screenkiller

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.example.screenkiller.SettingActivity

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 앱 실행 → 바로 SettingActivity로 이동
        startActivity(Intent(this, SettingActivity::class.java))

        // MainActivity는 더 이상 필요 없음
        finish()
    }
}
