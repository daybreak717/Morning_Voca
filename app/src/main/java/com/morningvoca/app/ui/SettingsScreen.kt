package com.morningvoca.app.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.morningvoca.app.AppViewModel
import com.morningvoca.app.PermissionUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: AppViewModel) {
    val context = LocalContext.current
    var showResetConfirm by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("설정") })
        Column(Modifier.padding(16.dp)) {
            PermissionStatusCard(context)

            Spacer(Modifier.height(12.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                    .padding(16.dp),
            ) {
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("🗑️ 데이터 초기화", color = MaterialTheme.colorScheme.error) }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                "모닝보카 v1.0.0",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("데이터 초기화") },
            text = { Text("정말 모든 데이터를 초기화하시겠습니까?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetAll()
                    showResetConfirm = false
                }) { Text("초기화") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("취소") }
            },
        )
    }
}

@Composable
private fun PermissionStatusCard(context: Context) {
    val exactAlarmGranted = PermissionUtils.hasExactAlarmPermission(context)
    val fullScreenGranted = PermissionUtils.hasFullScreenIntentPermission(context)

    if (exactAlarmGranted && fullScreenGranted) return

    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.errorContainer, MaterialTheme.shapes.medium)
            .padding(16.dp),
    ) {
        Text("알람이 울리려면 권한이 필요해요", fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        if (!exactAlarmGranted) {
            PermissionRow(
                label = "정확한 알람 권한",
                onGrant = {
                    context.startActivity(
                        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}"))
                    )
                },
            )
        }
        if (!fullScreenGranted) {
            PermissionRow(
                label = "전체화면 알림 권한",
                onGrant = {
                    context.startActivity(
                        Intent(
                            "android.settings.MANAGE_APP_USE_FULL_SCREEN_INTENT",
                            Uri.parse("package:${context.packageName}"),
                        )
                    )
                },
            )
        }
    }
}

@Composable
private fun PermissionRow(label: String, onGrant: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 13.sp)
        TextButton(onClick = onGrant) { Text("설정 열기") }
    }
}
