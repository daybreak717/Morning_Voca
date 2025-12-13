package com.example.moring_voca.alarm

import android.Manifest
import android.app.Notification
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.moring_voca.R
import com.example.moring_voca.notif.CHANNEL_ID
import com.example.moring_voca.notif.ensureNotificationChannel

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        ensureNotificationChannel(context)

        // 풀스크린으로 띄울 대상 Activity
        val fullScreenIntent = Intent(context, AlarmActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val fullScreenPi = PendingIntent.getActivity(
            context, 2001, fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 알림 객체 구성 (채널은 HIGH여야 함)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Morning Voca")
            .setContentText("알람 시간입니다. 단어 퀴즈 시작!")
            .setCategory(Notification.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(fullScreenPi, true)
            .build()

        // ✅ 13+ 권한 체크: 없으면 알림은 생략하고 바로 전체 화면만 띄움
        val hasPostNotiPermission =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else true

        if (hasPostNotiPermission) {
            try {
                NotificationManagerCompat.from(context).notify(9991, notification)
            } catch (se: SecurityException) {
                // 드물게 제조사 정책 등으로 SecurityException 발생 시 풀스크린만 시도
                context.startActivity(fullScreenIntent)
            }
        } else {
            // 권한이 없으면 헤드업/상태바 알림은 못 띄우므로 풀스크린만 직접 띄움
            context.startActivity(fullScreenIntent)
        }
    }
}
