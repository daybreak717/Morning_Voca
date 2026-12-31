package com.morningvoca.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.morningvoca.app.AppViewModel
import com.morningvoca.app.data.Word

private enum class ViewMode(val label: String) {
    ALL("전체 보기"),
    WORD_ONLY("단어만 보기"),
    MEANING_ONLY("뜻 및 품사만 보기"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnScreen(viewModel: AppViewModel) {
    val words by viewModel.words.collectAsState()
    var filterStarredOnly by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingWord by remember { mutableStateOf<Word?>(null) }
    var deletingWord by remember { mutableStateOf<Word?>(null) }
    var viewMode by remember { mutableStateOf(ViewMode.ALL) }
    var viewModeMenuExpanded by remember { mutableStateOf(false) }
    var revealedIds by remember { mutableStateOf(setOf<Long>()) }
    var editModeEnabled by remember { mutableStateOf(false) }

    val filteredWords = if (filterStarredOnly) words.filter { it.starred } else words

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("학습") },
            actions = {
                Box {
                    TextButton(onClick = { viewModeMenuExpanded = true }) {
                        Text(viewMode.label, fontSize = 13.sp)
                    }
                    DropdownMenu(
                        expanded = viewModeMenuExpanded,
                        onDismissRequest = { viewModeMenuExpanded = false },
                    ) {
                        ViewMode.entries.forEach { mode ->
                            DropdownMenuItem(
                                text = { Text(mode.label) },
                                onClick = {
                                    viewMode = mode
                                    revealedIds = emptySet()
                                    viewModeMenuExpanded = false
                                },
                            )
                        }
                    }
                }
                IconButton(
                    onClick = { editModeEnabled = !editModeEnabled },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = if (editModeEnabled) MaterialTheme.colorScheme.primary else Color.Transparent,
                        contentColor = if (editModeEnabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    modifier = Modifier.padding(end = 8.dp),
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = "단어 수정")
                }
            },
        )
        Column(Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { filterStarredOnly = false },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f),
                ) { Text("전체", fontSize = 13.sp, maxLines = 1, softWrap = false) }
                OutlinedButton(
                    onClick = { filterStarredOnly = true },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f),
                ) { Text("⭐ 즐겨찾기", fontSize = 13.sp, maxLines = 1, softWrap = false) }
                Button(
                    onClick = { showAddDialog = true },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f),
                ) { Text("➕ 추가", fontSize = 13.sp, maxLines = 1, softWrap = false) }
            }
            Spacer(Modifier.height(12.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filteredWords, key = { it.id }) { word ->
                    WordRow(
                        word = word,
                        viewMode = viewMode,
                        revealed = word.id in revealedIds,
                        onReveal = { revealedIds = revealedIds + word.id },
                        onToggleStar = { viewModel.toggleStar(word) },
                        editModeEnabled = editModeEnabled,
                        onEdit = { editingWord = word },
                        onDelete = { deletingWord = word },
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddWordDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { english, meaning, pos ->
                viewModel.addWord(english, meaning, pos)
                showAddDialog = false
            },
        )
    }

    editingWord?.let { word ->
        AddWordDialog(
            existing = word,
            onDismiss = { editingWord = null },
            onAdd = { english, meaning, pos ->
                viewModel.updateWord(word.copy(english = english, meaning = meaning, pos = pos))
                editingWord = null
            },
            onDelete = {
                viewModel.deleteWord(word.id)
                editingWord = null
            },
        )
    }

    deletingWord?.let { word ->
        AlertDialog(
            onDismissRequest = { deletingWord = null },
            title = { Text("단어 삭제") },
            text = { Text("\"${word.english}\" 단어를 삭제하시겠습니까?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteWord(word.id)
                    deletingWord = null
                }) { Text("삭제", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deletingWord = null }) { Text("취소") }
            },
        )
    }
}

@Composable
private fun WordRow(
    word: Word,
    viewMode: ViewMode,
    revealed: Boolean,
    onReveal: () -> Unit,
    onToggleStar: () -> Unit,
    editModeEnabled: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            if (viewMode == ViewMode.MEANING_ONLY && !revealed) {
                RevealPlaceholder(onReveal = onReveal)
            } else {
                Text(word.english, fontSize = 16.sp)
            }
            Spacer(Modifier.height(4.dp))
            if (viewMode == ViewMode.WORD_ONLY && !revealed) {
                RevealPlaceholder(onReveal = onReveal)
            } else {
                Text(word.meaning, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(word.pos, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (editModeEnabled) {
            Row {
                TextButton(onClick = onEdit, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("수정") }
                TextButton(onClick = onDelete, contentPadding = PaddingValues(horizontal = 8.dp)) {
                    Text("삭제", color = MaterialTheme.colorScheme.error)
                }
            }
        } else {
            TextButton(onClick = onToggleStar) {
                Text(if (word.starred) "⭐" else "☆")
            }
        }
    }
}

@Composable
private fun RevealPlaceholder(onReveal: () -> Unit) {
    val outline = MaterialTheme.colorScheme.outline
    Box(
        Modifier
            .fillMaxWidth(0.7f)
            .drawBehind {
                val stroke = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f),
                )
                drawRoundRect(color = outline, style = stroke, cornerRadius = CornerRadius(8.dp.toPx()))
            }
            .clickable(onClick = onReveal)
            .padding(vertical = 8.dp, horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text("터치하세요", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
