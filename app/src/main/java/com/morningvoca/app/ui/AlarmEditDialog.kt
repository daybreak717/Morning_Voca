package com.morningvoca.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.morningvoca.app.data.AlarmEntity
import com.morningvoca.app.domain.DayMatcher

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmEditDialog(
    existing: AlarmEntity?,
    onDismiss: () -> Unit,
    onSave: (time: String, day: String, questionCount: Int) -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    val initialHour = existing?.time?.substringBefore(":")?.toIntOrNull() ?: 7
    val initialMinute = existing?.time?.substringAfter(":")?.toIntOrNull() ?: 0
    val timeState = rememberTimePickerState(initialHour = initialHour, initialMinute = initialMinute, is24Hour = true)
    var selectedDays by remember {
        mutableStateOf(existing?.let { DayMatcher.daysFor(it.day) } ?: DayMatcher.allDays.toSet())
    }
    var questionCount by remember { mutableStateOf(existing?.questionCount ?: 3) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.large) {
            Column(
                Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(if (existing != null) "알람 수정" else "알람 추가", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(16.dp))

                TimePicker(state = timeState)

                Spacer(Modifier.height(16.dp))
                Text("반복", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                FlowChips(
                    options = DayMatcher.allDays,
                    selected = selectedDays,
                    onToggle = { day ->
                        selectedDays = if (day in selectedDays) selectedDays - day else selectedDays + day
                    },
                )

                Spacer(Modifier.height(16.dp))
                Text("풀어야 할 단어 수", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { questionCount = (questionCount - 1).coerceAtLeast(1) }) { Text("-") }
                    Text("$questionCount", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(onClick = { questionCount = (questionCount + 1).coerceAtMost(10) }) { Text("+") }
                }

                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    if (onDelete != null) {
                        OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f)) { Text("삭제") }
                    }
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("취소") }
                    Button(
                        onClick = {
                            val time = "%02d:%02d".format(timeState.hour, timeState.minute)
                            val dayLabel = DayMatcher.labelFor(selectedDays)
                            onSave(time, dayLabel, questionCount)
                        },
                        modifier = Modifier.weight(1f),
                    ) { Text(if (existing != null) "저장" else "추가") }
                }
            }
        }
    }
}
