package et.ethioexamprep.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import et.ethioexamprep.data.PracticeBank
import et.ethioexamprep.data.LocalStudyStore
import et.ethioexamprep.data.ExamDraft
import et.ethioexamprep.data.remainingExamSeconds
import kotlinx.coroutines.delay

private val examGreen = Color(0xFF123D31)
private val examGold = Color(0xFFD6A63D)
private val examIvory = Color(0xFFF4F1E8)
private val examMuted = Color(0xFFB7C8BE)

@Composable
fun MockExamScreen(scaffoldPadding: PaddingValues) {
    val context = LocalContext.current
    val studyStore = remember(context) { LocalStudyStore(context) }
    val savedQuestions = remember(context) { mutableStateListOf<String>().apply { addAll(studyStore.bookmarkedQuestionIds()) } }
    var examRound by remember { mutableIntStateOf(0) }
    var didPersist by remember(examRound) { mutableStateOf(false) }
    val draft = remember(context) { studyStore.loadExamDraft() }
    val questionLookup = PracticeBank.questions.associateBy { it.id }
    val questions = remember(examRound) {
        val restored = if (examRound == 0) draft?.let { saved ->
            saved.questionIds.mapNotNull { questionLookup[it] }
                .takeIf { it.size == saved.questionIds.size && it.isNotEmpty() }
        } else null
        restored ?: PracticeBank.questions.shuffled().take(8)
    }
    val answers = remember(examRound) {
        mutableStateListOf<Int>().apply {
            if (examRound == 0 && draft != null && draft.answers.size == questions.size) addAll(draft.answers)
            else repeat(questions.size) { add(-1) }
        }
    }
    val flagged = remember(examRound) {
        mutableStateListOf<Boolean>().apply {
            if (examRound == 0 && draft != null && draft.flagged.size == questions.size) addAll(draft.flagged)
            else repeat(questions.size) { add(false) }
        }
    }
    var index by remember(examRound) { mutableIntStateOf(if (examRound == 0) (draft?.currentIndex ?: 0).coerceIn(0, questions.lastIndex) else 0) }
    var remaining by remember(examRound) { mutableIntStateOf(if (examRound == 0) draft?.remainingSeconds?.coerceAtLeast(0) ?: 8 * 60 else 8 * 60) }
    var deadline by remember(examRound) { mutableLongStateOf(if (examRound == 0) draft?.deadlineAtEpochMillis ?: 0L else 0L) }
    var started by remember(examRound) { mutableStateOf(examRound == 0 && draft?.started == true) }
    var submitted by remember(examRound) { mutableStateOf(false) }
    var confirmSubmit by remember(examRound) { mutableStateOf(false) }
    val question = questions[index.coerceIn(0, questions.lastIndex)]
    val correctCount = questions.indices.count { answers[it] == questions[it].answerIndex }
    val answeredCount = answers.count { it >= 0 }

    LaunchedEffect(started, submitted, index, remaining, deadline, answers.toList(), flagged.toList()) {
        if (started && !submitted) {
            studyStore.saveExamDraft(
                ExamDraft(
                    questionIds = questions.map { it.id },
                    answers = answers.toList(),
                    flagged = flagged.toList(),
                    currentIndex = index,
                    remainingSeconds = remaining,
                    started = true,
                    deadlineAtEpochMillis = deadline
                )
            )
        } else if (submitted) {
            studyStore.clearExamDraft()
        }
    }

    LaunchedEffect(submitted) {
        if (submitted && !didPersist) {
            questions.forEachIndexed { qIndex, item ->
                if (answers[qIndex] >= 0) studyStore.recordQuestionResult(item.id, answers[qIndex], answers[qIndex] == item.answerIndex)
            }
            studyStore.recordAttempt("mock_exam", "Mixed subjects", questions.size, correctCount)
            didPersist = true
        }
    }

    LaunchedEffect(started, submitted, deadline) {
        if (started && !submitted) {
            // Older saved drafts have no deadline; establish one once on upgrade.
            if (deadline <= 0L) {
                deadline = System.currentTimeMillis() + remaining.coerceAtLeast(0) * 1_000L
            } else {
                while (started && !submitted) {
                    remaining = remainingExamSeconds(deadline, System.currentTimeMillis())
                    if (remaining == 0) {
                        submitted = true
                        break
                    }
                    delay(250)
                }
            }
        }
    }

    if (!started) {
        Column(Modifier.fillMaxSize().padding(scaffoldPadding).padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("MOCK EXAM", color = examGold, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("Entrance exam simulation", color = examIvory, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("An original starter assessment using the current practice bank. It is not an official Ethiopian entrance examination paper.", color = examMuted)
            Card(colors = CardDefaults.cardColors(containerColor = examGreen)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("8 questions", color = examIvory, fontWeight = FontWeight.SemiBold)
                    Text("8-minute timer", color = examIvory)
                    Text("Answers are hidden until submission.", color = examMuted)
                    Text("Your answers and timer are saved on this device. You can resume after an interruption.", color = examMuted)
                }
            }
            Button(onClick = {
                if (deadline <= 0L) deadline = System.currentTimeMillis() + remaining.coerceAtLeast(0) * 1_000L
                started = true
            }, colors = ButtonDefaults.buttonColors(containerColor = examGold, contentColor = Color(0xFF18221F))) {
                Text(if (examRound == 0 && draft?.started == true) "Resume examination" else "Start examination")
            }
        }
    } else if (submitted) {
        Column(Modifier.fillMaxSize().padding(scaffoldPadding).verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("EXAMINATION RESULT", color = examGold, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("$correctCount / ${questions.size}", color = examIvory, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Text("${(correctCount * 100) / questions.size}% score • $answeredCount answered • ${questions.size - answeredCount} unanswered", color = examMuted)
            Text("Answer review", color = examIvory, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            questions.forEachIndexed { qIndex, item ->
                val isCorrect = answers[qIndex] == item.answerIndex
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF24332D))) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Q${qIndex + 1}. ${item.prompt}", color = examIvory, fontWeight = FontWeight.SemiBold)
                        Text("Your answer: ${if (answers[qIndex] < 0) "Not answered" else item.choices[answers[qIndex]]}", color = examMuted)
                        Text("Correct answer: ${item.choices[item.answerIndex]}", color = if (isCorrect) Color(0xFF8FD3A8) else examGold)
                        Text(item.explanation, color = examMuted, fontSize = 13.sp)
                    }
                }
            }
            Button(
                onClick = { examRound++ },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = examGold, contentColor = Color(0xFF18221F))
            ) { Text("Start another mock exam") }
        }
    } else {
        Column(Modifier.fillMaxSize().padding(scaffoldPadding).verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("MOCK EXAM", color = examGold, fontWeight = FontWeight.Bold)
                Text(" ${remaining / 60}:${(remaining % 60).toString().padStart(2, '0')}", color = if (remaining < 60) Color(0xFFFF8A80) else examIvory, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Question ${index + 1} of ${questions.size}", color = examIvory)
                Text("$answeredCount answered", color = examMuted)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                itemsIndexed(questions) { qIndex, _ ->
                    val status = when {
                        qIndex == index -> examGold
                        flagged[qIndex] -> Color(0xFF9C78D4)
                        answers[qIndex] >= 0 -> Color(0xFF438A69)
                        else -> Color(0xFF405149)
                    }
                    OutlinedButton(onClick = { index = qIndex }, modifier = Modifier.size(48.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = status)) {
                        Text("${qIndex + 1}", fontSize = 12.sp)
                    }
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF24332D))) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(question.subject.uppercase(), color = examGold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text(question.prompt, color = examIvory, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    question.choices.forEachIndexed { choiceIndex, choice ->
                        val selected = answers[index] == choiceIndex
                        OutlinedButton(
                            onClick = { answers[index] = choiceIndex },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = if (selected) examGold else examIvory)
                        ) { Text("${('A' + choiceIndex)}. $choice") }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { flagged[index] = !flagged[index] }) {
                    Text(if (flagged[index]) "Remove flag" else "Flag for review", color = examGold)
                }
                TextButton(onClick = { answers[index] = -1 }) { Text("Clear answer", color = examMuted) }
                TextButton(onClick = {
                    if (savedQuestions.contains(question.id)) {
                        savedQuestions.remove(question.id)
                        studyStore.setBookmarked(question.id, false)
                    } else {
                        savedQuestions.add(question.id)
                        studyStore.setBookmarked(question.id, true)
                    }
                }) { Text(if (savedQuestions.contains(question.id)) "Saved" else "Save", color = examGold) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { if (index > 0) index-- }, modifier = Modifier.weight(1f), enabled = index > 0) { Text("Previous") }
                Button(onClick = { if (index < questions.lastIndex) index++ else confirmSubmit = true }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = examGold, contentColor = Color(0xFF18221F))) {
                    Text(if (index == questions.lastIndex) "Review & submit" else "Next")
                }
            }
            TextButton(onClick = { confirmSubmit = true }) { Text("Submit examination", color = examGold) }
        }
    }

    if (confirmSubmit && !submitted) {
        AlertDialog(
            onDismissRequest = { confirmSubmit = false },
            title = { Text("Submit examination?") },
            text = { Text("$answeredCount of ${questions.size} questions answered. You cannot change answers after submission.") },
            confirmButton = { TextButton(onClick = { submitted = true; confirmSubmit = false }) { Text("Submit") } },
            dismissButton = { TextButton(onClick = { confirmSubmit = false }) { Text("Continue exam") } }
        )
    }
}
