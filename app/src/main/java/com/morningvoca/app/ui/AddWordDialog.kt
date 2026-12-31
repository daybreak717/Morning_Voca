package com.morningvoca.app.ui

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.morningvoca.app.data.Word

val POS_OPTIONS = listOf("명사", "동사", "형용사", "부사", "접속사", "전치사")

@Composable
fun AddWordDialog(
    existing: Word? = null,
    onDismiss: () -> Unit,
    onAdd: (english: String, meaning: String, pos: String) -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    var english by remember { mutableStateOf(existing?.english ?: "") }
    var meaning by remember { mutableStateOf(existing?.meaning ?: "") }
    var pos by remember { mutableStateOf(existing?.pos ?: POS_OPTIONS[0]) }
    var showError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.large) {
            Column(Modifier.padding(20.dp)) {
                Text(if (existing != null) "단어 수정" else "단어 추가", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = english,
                    onValueChange = { english = it },
                    label = { Text("영어") },
                    placeholder = { Text("단어 입력") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = meaning,
                    onValueChange = { meaning = it },
                    label = { Text("뜻") },
                    placeholder = { Text("뜻 입력") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                Text("품사", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                FlowChips(options = POS_OPTIONS, selected = setOf(pos), onToggle = { pos = it })

                if (showError) {
                    Spacer(Modifier.height(8.dp))
                    Text("필드를 입력하세요", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    if (onDelete != null) {
                        OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f)) {
                            Text("삭제", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("취소") }
                    Button(
                        onClick = {
                            if (english.isBlank() || meaning.isBlank()) {
                                showError = true
                            } else {
                                onAdd(english.trim(), meaning.trim(), pos)
                            }
                        },
                        modifier = Modifier.weight(1f),
                    ) { Text(if (existing != null) "저장" else "추가") }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowChips(options: List<String>, selected: Set<String>, onToggle: (String) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        options.forEach { option ->
            FilterChip(
                selected = option in selected,
                onClick = { onToggle(option) },
                label = { Text(option) },
            )
        }
    }
}
