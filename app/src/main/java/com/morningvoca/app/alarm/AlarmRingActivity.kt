package com.morningvoca.app.alarm

import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.morningvoca.app.data.MorningVocaRepository
import kotlinx.coroutines.launch

class AlarmRingActivity : ComponentActivity() {
    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private lateinit var repository: MorningVocaRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = MorningVocaRepository(applicationContext)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
        (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancel(alarmId.toInt())

        startRinging()

        setContent {
            val session by AlarmRingState.session.collectAsState()
            BackHandler(enabled = true) { /* consume back button: alarm can't be dismissed this way */ }

            MaterialTheme {
                if (session == null || session?.alarmId != alarmId) {
                    // Nothing to show (e.g. re-launch after already dismissed) — close.
                    LaunchedEffect(Unit) { finishRing() }
                } else {
                    AlarmRingScreen(
                        session = session!!,
                        onChoose = { choice -> handleChoice(choice) },
                        onAdvance = { handleAdvance() },
                    )
                }
            }
        }
    }

    /** Only a correct choice advances; a wrong one just shows feedback and lets them try again. */
    private fun handleChoice(choice: String) {
        val session = AlarmRingState.session.value ?: return
        if (session.feedback?.correct == true) return
        val question = session.queue.getOrNull(session.index) ?: return
        val correct = choice == question.word.meaning
        lifecycleScope.launch { repository.recordAnswer(correct, question.word) }
        AlarmRingState.update { it.copy(feedback = RingFeedback(correct, question.word.meaning)) }
    }

    private fun handleAdvance() {
        val session = AlarmRingState.session.value ?: return
        val nextIndex = session.index + 1
        if (nextIndex >= session.queue.size) {
            finishRing()
        } else {
            AlarmRingState.update { it.copy(index = nextIndex, feedback = null) }
        }
    }

    private fun finishRing() {
        AlarmRingState.clear()
        stopRinging()
        finish()
    }

    private fun startRinging() {
        try {
            val uri = RingtoneManager.getActualDefaultRingtoneUri(this, RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(this@AlarmRingActivity, uri)
                isLooping = true
                prepare()
                start()
            }
        } catch (e: Exception) {
            // Missing/unreadable ringtone shouldn't crash the alarm screen.
        }

        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        val pattern = longArrayOf(0, 800, 400)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(pattern, 0)
        }
    }

    private fun stopRinging() {
        mediaPlayer?.apply { stop(); release() }
        mediaPlayer = null
        vibrator?.cancel()
        vibrator = null
    }

    override fun onDestroy() {
        stopRinging()
        super.onDestroy()
    }
}

@Composable
private fun AlarmRingScreen(
    session: RingSession,
    onChoose: (String) -> Unit,
    onAdvance: () -> Unit,
) {
    val question = session.queue.getOrNull(session.index)
    val isLast = session.index + 1 >= session.queue.size
    val awaitingAdvance = session.feedback?.correct == true

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFFF8A5C), Color(0xFFF4442E)))),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("⏰", fontSize = 56.sp)
            Spacer(Modifier.height(8.dp))
            Text("일어날 시간이에요!", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                "정답을 맞춰야 알람이 꺼집니다 (${session.index + 1}/${session.queue.size})",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(24.dp))
            LinearProgressIndicator(
                progress = { session.index / session.queue.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.3f),
            )
            Spacer(Modifier.height(28.dp))
            Text(question?.word?.english.orEmpty(), color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(question?.word?.pos.orEmpty(), color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
            Spacer(Modifier.height(24.dp))

            if (awaitingAdvance) {
                Button(
                    onClick = onAdvance,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B4D8)),
                ) {
                    Text(if (isLast) "완료" else "다음 문제")
                }
            } else {
                question?.choices?.forEach { choice ->
                    Button(
                        onClick = { onChoose(choice) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFFF4442E)),
                    ) { Text(choice) }
                }
            }

            session.feedback?.let { feedback ->
                Spacer(Modifier.height(12.dp))
                Text(
                    if (feedback.correct) "✓ 정답입니다!" else "✗ 오답입니다. 다시 선택해 보세요.",
                    color = Color.White,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.15f), MaterialTheme.shapes.small)
                        .padding(12.dp),
                )
            }
        }
    }
}
