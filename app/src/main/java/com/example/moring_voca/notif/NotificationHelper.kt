package com.example.moring_voca.notif

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

// 알림 채널 ID (알림 띄울 때 이 이름으로 사용)
const val CHANNEL_ID = "morning_alarm"

// 채널 생성 함수 — 앱 시작 시나 알림 띄우기 전에 한 번만 호출해주면 됨
fun ensureNotificationChannel(ctx: Context) {
    // Android 8.0 이상일 때만 실행
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Morning Alarm", // 설정 화면에 표시될 채널 이름
            NotificationManager.IMPORTANCE_HIGH // 알림 중요도 (HIGH면 소리+진동)
        ).apply {
            description = "Morning Voca의 아침 알람 및 단어 퀴즈 알림용 채널"
        }

        // 시스템에 채널 등록
        val manager = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }
}