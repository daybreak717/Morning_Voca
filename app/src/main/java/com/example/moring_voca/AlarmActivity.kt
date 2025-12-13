package com.example.moring_voca.alarm

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Button
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import com.example.moring_voca.R
import com.example.moring_voca.quiz.QuizActivity

class AlarmActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // 잠금화면 위로 띄우고 화면 켜기
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
        // 알람 중 화면 꺼지지 않게
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alarm)

        // 뒤로가기 막기 (제스처 포함)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // 아무것도 하지 않음
            }
        })

        // 1) 알람 끄기
        findViewById<Button>(R.id.btnDismiss).setOnClickListener {
            finish()
        }

        // 2) 퀴즈 시작 (✅ 추가)
        findViewById<Button>(R.id.btnStartQuiz).setOnClickListener {
            val i = Intent(this, QuizActivity::class.java)
            startActivity(i)
        }
    }
}
