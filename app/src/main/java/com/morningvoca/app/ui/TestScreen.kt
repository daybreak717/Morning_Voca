package com.morningvoca.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.morningvoca.app.AppViewModel
import com.morningvoca.app.data.Word
import com.morningvoca.app.domain.AnswerGrader

private data class TestFeedback(val correct: Boolean, val pos: String, val meaning: String)

private enum class TestPhase { READY, IN_PROGRESS, RESULTS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestScreen(viewModel: AppViewModel) {
    val words by viewModel.words.collectAsState()
    val starredCount = words.count { it.starred }

    var phase by remember { mutableStateOf(TestPhase.READY) }
    var questions by remember { mutableStateOf<List<Word>>(emptyList()) }
    var wrongWords by remember { mutableStateOf<List<Word>>(emptyList()) }
    var index by remember { mutableStateOf(0) }
    var selectedPos by remember { mutableStateOf<String?>(null) }
    var answerText by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<TestFeedback?>(null) }
    var showPosRequiredError by remember { mutableStateOf(false) }

    fun beginTest(pool: List<Word>) {
        questions = pool
        wrongWords = emptyList()
        index = 0
        selectedPos = null
        answerText = ""
        feedback = null
        phase = TestPhase.IN_PROGRESS
    }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("테스트") },
            actions = {
                if (phase == TestPhase.IN_PROGRESS) {
                    Text("${index + 1}/${questions.size}", modifier = Modifier.padding(end = 16.dp))
                }
            },
        )

        when (phase) {
            TestPhase.READY -> {
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text("✏️", fontSize = 48.sp)
                    Spacer(Modifier.height(16.dp))
                    Text("테스트 준비 완료", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "즐겨찾기한 단어 ${starredCount}개를 테스트합니다",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(32.dp))
                    Button(
                        onClick = {
                            val starred = words.filter { it.starred }
                            if (starred.isEmpty()) return@Button
                            beginTest(starred)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("시작하기") }
                }
            }

            TestPhase.IN_PROGRESS -> {
                val currentWord = questions.getOrNull(index)
                val isLast = index + 1 >= questions.size

                Column(Modifier.padding(16.dp)) {
                    LinearProgressIndicator(
                        progress = { (index + 1) / questions.size.toFloat() },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        currentWord?.english.orEmpty(),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text("품사를 선택하세요", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    FlowChips(
                        options = POS_OPTIONS,
                        selected = selectedPos?.let { setOf(it) } ?: emptySet(),
                        onToggle = { selectedPos = it; showPosRequiredError = false },
                    )
                    if (showPosRequiredError) {
                        Text("품사를 선택해주세요", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = answerText,
                        onValueChange = { answerText = it },
                        placeholder = { Text("뜻을 입력하세요") },
                        enabled = feedback == null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (feedback != null) {
                                if (isLast) {
                                    phase = TestPhase.RESULTS
                                } else {
                                    index += 1
                                    selectedPos = null
                                    answerText = ""
                                    feedback = null
                                }
                            } else {
                                if (selectedPos == null) {
                                    showPosRequiredError = true
                                    return@Button
                                }
                                val word = currentWord ?: return@Button
                                if (answerText.isBlank()) return@Button
                                val meaningCorrect = AnswerGrader.isCorrect(answerText, word.meaning, word.synonyms)
                                val posCorrect = selectedPos == word.pos
                                val correct = meaningCorrect && posCorrect
                                viewModel.recordAnswer(correct, word)
                                if (!correct && wrongWords.none { it.id == word.id }) {
                                    wrongWords = wrongWords + word
                                }
                                feedback = TestFeedback(correct, word.pos, word.meaning)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (feedback == null) "확인" else if (isLast) "완료" else "다음")
                    }
                    feedback?.let {
                        Spacer(Modifier.height(12.dp))
                        val bg = if (it.correct) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                        Text(
                            if (it.correct) "✓ 정답: ${it.pos} · \"${it.meaning}\""
                            else "✗ 오답 - 정답: ${it.pos} · \"${it.meaning}\"",
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(bg, MaterialTheme.shapes.small)
                                .padding(12.dp),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            TestPhase.RESULTS -> {
                val total = questions.size
                val wrongCount = wrongWords.size
                val correctCount = total - wrongCount

                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(if (wrongCount == 0) "🎉" else "📊", fontSize = 48.sp)
                    Spacer(Modifier.height(16.dp))
                    Text("테스트 완료", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "총 ${total}개 중 ${correctCount}개 정답, ${wrongCount}개 오답",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(32.dp))
                    if (wrongCount > 0) {
                        Button(
                            onClick = { beginTest(wrongWords) },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("틀린 단어만 모아서 다시 테스트하기") }
                        Spacer(Modifier.height(8.dp))
                    }
                    OutlinedButton(
                        onClick = { phase = TestPhase.READY },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("나가기") }
                }
            }
        }
    }
}
