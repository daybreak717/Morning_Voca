package com.example.moring_voca

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.moring_voca.alarm.AlarmScheduler
import com.example.moring_voca.notif.ensureNotificationChannel
import java.util.Calendar

class MainActivity : ComponentActivity() {

    // Android 13+ 알림 권한 런처
    private val requestNotiPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* no-op */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 알림 채널은 앱 시작 시 한 번 보장
        ensureNotificationChannel(this)

        // ✅ XML 레이아웃 사용
        setContentView(R.layout.activity_main)

        // 뷰 바인딩
        val tvNext = findViewById<TextView>(R.id.tvNextAlarm)
        val btnSet = findViewById<Button>(R.id.btnSetAlarm)
        val btnCancel = findViewById<Button>(R.id.btnCancelAlarm)

        // 알람 시간 설정
        btnSet.setOnClickListener {
            // 13+ 알림 권한 체크
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) {
                    requestNotiPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    return@setOnClickListener
                }
            }

            val now = Calendar.getInstance()
            TimePickerDialog(
                this,
                { _, h, m ->
                    AlarmScheduler.scheduleExact(this, h, m)
                    tvNext.text = String.format("%02d:%02d", h, m)
                },
                now.get(Calendar.HOUR_OF_DAY),
                now.get(Calendar.MINUTE),
                true
            ).show()
        }

        // 알람 취소
        btnCancel.setOnClickListener {
            AlarmScheduler.cancel(this)
            tvNext.text = "아직 없음"
        }
    }
}
