package com.morningvoca.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.morningvoca.app.AppViewModel
import com.morningvoca.app.data.Word
import com.morningvoca.app.domain.DateUtils
import com.morningvoca.app.ui.theme.PrimaryBlue
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: AppViewModel) {
    val words by viewModel.words.collectAsState()
    val settings by viewModel.settings.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }

    val accuracyLabel = settings?.let {
        if (it.testTotal == 0) "-" else "${Math.round(it.testCorrect * 100.0 / it.testTotal)}%"
    } ?: "-"
    val streakLabel = "${DateUtils.computeStreak(settings?.visitDates.orEmpty())}일"
    val examDDayLabel = DateUtils.examDDayLabel(settings?.examDate)
    val recentWords = words.take(3)
    val lastWrongWord = settings?.lastWrongWordId?.let { id -> words.find { it.id == id } }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("모닝보카") })
        Column(
            Modifier
                .fillMaxSize()
                .padding(16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatBox("시험일", examDDayLabel, Modifier.weight(1f).clickable { showDatePicker = true })
                StatBox("총 단어", words.size.toString(), Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatBox("정답률", accuracyLabel, Modifier.weight(1f))
                StatBox("연속일", streakLabel, Modifier.weight(1f))
            }

            Spacer(Modifier.height(20.dp))
            Text("최근 틀린 단어", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            if (lastWrongWord != null) {
                RecentWordCard(lastWrongWord)
            } else {
                Text(
                    "아직 틀린 단어가 없습니다. 테스트를 진행해주세요.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                        .padding(16.dp),
                )
            }

            Spacer(Modifier.height(20.dp))
            Text("최근 단어", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(recentWords) { word -> RecentWordCard(word) }
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = settings?.examDate?.let {
            java.time.LocalDate.parse(it).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate()
                        viewModel.setExamDate(date.format(DateTimeFormatter.ISO_LOCAL_DATE))
                    }
                    showDatePicker = false
                }) { Text("설정") }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.setExamDate(null)
                    showDatePicker = false
                }) { Text("지우기") }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
        Spacer(Modifier.height(8.dp))
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun RecentWordCard(word: Word) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(word.english, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(word.meaning, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (word.starred) {
            Icon(Icons.Filled.Star, contentDescription = null, tint = PrimaryBlue)
        }
    }
}
