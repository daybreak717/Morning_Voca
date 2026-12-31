package com.morningvoca.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.morningvoca.app.AppViewModel
import com.morningvoca.app.alarm.previewAlarm
import com.morningvoca.app.data.AlarmEntity
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmListScreen(viewModel: AppViewModel) {
    val alarms by viewModel.alarms.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var editingAlarm by remember { mutableStateOf<AlarmEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("알람") },
            actions = {
                TextButton(onClick = { showAddDialog = true }) { Text("➕") }
            },
        )
        if (alarms.isEmpty()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("🔔", fontSize = 48.sp)
                Spacer(Modifier.height(16.dp))
                Text("아직 등록한 알람이 없습니다.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(alarms, key = { it.id }) { alarm ->
                    AlarmCard(
                        alarm = alarm,
                        onEdit = { editingAlarm = alarm },
                        onToggle = { viewModel.toggleAlarmEnabled(alarm) },
                        onPreview = {
                            scope.launch {
                                previewAlarm(context, alarm, viewModel.wordsSnapshot())
                            }
                        },
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AlarmEditDialog(
            existing = null,
            onDismiss = { showAddDialog = false },
            onSave = { time, day, count ->
                viewModel.addAlarm(time, day, count)
                showAddDialog = false
            },
        )
    }

    editingAlarm?.let { alarm ->
        AlarmEditDialog(
            existing = alarm,
            onDismiss = { editingAlarm = null },
            onSave = { time, day, count ->
                viewModel.updateAlarm(alarm.copy(time = time, day = day, questionCount = count))
                editingAlarm = null
            },
            onDelete = {
                viewModel.deleteAlarm(alarm.id)
                editingAlarm = null
            },
        )
    }
}

@Composable
private fun AlarmCard(alarm: AlarmEntity, onEdit: () -> Unit, onToggle: () -> Unit, onPreview: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).clickable(onClick = onEdit)) {
            Text(alarm.time, fontSize = 24.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            Text(
                "${alarm.day} · 문제 ${alarm.questionCount}개",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TextButton(onClick = onPreview) { Text("🔔") }
        Switch(checked = alarm.enabled, onCheckedChange = { onToggle() })
    }
}
