package com.morningvoca.app.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.morningvoca.app.PermissionUtils
import com.morningvoca.app.ui.theme.PrimaryBlue
import com.morningvoca.app.ui.theme.PrimaryLight
import com.morningvoca.app.ui.theme.SuccessGreen

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var exactAlarmGranted by remember { mutableStateOf(PermissionUtils.hasExactAlarmPermission(context)) }
    var fullScreenGranted by remember { mutableStateOf(PermissionUtils.hasFullScreenIntentPermission(context)) }

    // Re-check when the user comes back from the system Settings screen.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                exactAlarmGranted = PermissionUtils.hasExactAlarmPermission(context)
                fullScreenGranted = PermissionUtils.hasFullScreenIntentPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val allGranted = exactAlarmGranted && fullScreenGranted
    val grantedCount = listOf(exactAlarmGranted, fullScreenGranted).count { it }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Hero header
        Column(
            Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(PrimaryBlue, PrimaryLight)))
                .padding(top = 56.dp, bottom = 36.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Alarm, contentDescription = null, tint = Color.White, modifier = Modifier.size(44.dp))
            }
            Spacer(Modifier.height(20.dp))
            Text(
                "알람이 울리려면\n권한 설정이 필요해요",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "안드로이드 보안 정책상 아래 두 권한은 자동 팝업이 뜨지 않아서, 직접 켜주셔야 잠금화면 위로 알람이 정상적으로 울립니다",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                lineHeight = 18.sp,
            )
        }

        Column(
            Modifier
                .fillMaxSize()
                .padding(24.dp),
        ) {
            Text(
                "$grantedCount / 2 완료",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))

            PermissionStep(
                icon = Icons.Filled.NotificationsActive,
                title = "정확한 알람 권한",
                description = "설정한 시각에 정확히 알람이 울리도록 허용합니다",
                granted = exactAlarmGranted,
                onGrant = {
                    context.startActivity(
                        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}"))
                    )
                },
            )
            Spacer(Modifier.height(12.dp))
            PermissionStep(
                icon = Icons.Filled.Fullscreen,
                title = "전체화면 알림 권한",
                description = "화면이 꺼져있거나 잠겨있을 때도\n알람 화면이 뜨도록 허용합니다",
                granted = fullScreenGranted,
                onGrant = {
                    context.startActivity(
                        Intent(
                            "android.settings.MANAGE_APP_USE_FULL_SCREEN_INTENT",
                            Uri.parse("package:${context.packageName}"),
                        )
                    )
                },
            )

            Spacer(Modifier.weight(1f))

            Button(
                onClick = onFinish,
                enabled = allGranted,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text(
                    if (allGranted) "시작하기" else "위 권한을 모두 허용해주세요",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(4.dp))
            TextButton(onClick = onFinish, modifier = Modifier.fillMaxWidth()) {
                Text("나중에 설정하기", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun PermissionStep(
    icon: ImageVector,
    title: String,
    description: String,
    granted: Boolean,
    onGrant: () -> Unit,
) {
    val accent = if (granted) SuccessGreen else PrimaryBlue
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, accent.copy(alpha = if (granted) 0.3f else 0.25f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Spacer(Modifier.height(3.dp))
            Text(description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 16.sp)
        }
        if (granted) {
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Filled.CheckCircle, contentDescription = "허용됨", tint = SuccessGreen)
        } else {
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onGrant,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            ) { Text("허용", fontSize = 13.sp) }
        }
    }
}
