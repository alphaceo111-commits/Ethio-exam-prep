package et.ethioexamprep.ui

import android.content.Intent
import android.net.Uri

import androidx.compose.ui.Alignment
import androidx.compose.material3.Icon
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.text.input.PasswordVisualTransformation
import kotlinx.coroutines.launch
import et.ethioexamprep.data.SupabaseAuthRepository
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import et.ethioexamprep.data.PracticeBank
import et.ethioexamprep.data.PracticeQuestion
import et.ethioexamprep.data.LocalStudyStore
import et.ethioexamprep.data.Stream
import et.ethioexamprep.data.StudyCatalog
import et.ethioexamprep.data.TextbookCatalog

private enum class Tab(val label: String) { PRACTICE("Practice"), MOCK("Mock Exam"), STUDY("Study"), PROGRESS("Progress"), PROFILE("Profile") }

@Composable
fun EthioExamApp(
    isPasswordRecovery: Boolean = false,
    authRepository: SupabaseAuthRepository = SupabaseAuthRepository(),
    authSessionVersion: Int = 0,
    authCallbackError: String? = null
) {
    var tab by remember { mutableStateOf(if (isPasswordRecovery || !authCallbackError.isNullOrBlank()) Tab.PROFILE else Tab.STUDY) }

    LaunchedEffect(isPasswordRecovery, authCallbackError) {
        if (isPasswordRecovery || !authCallbackError.isNullOrBlank()) tab = Tab.PROFILE
    }
    var practiceSubject by remember { mutableStateOf<String?>(null) }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF0B2D78)) {
                Tab.entries.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = {
                            tab = item
                            if (item == Tab.PRACTICE) practiceSubject = null
                        },
                        icon = {
                            if (item == Tab.STUDY) {
                                Box(
                                    modifier = Modifier.size(48.dp).background(Color(0xFFD6A63D), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.AutoStories, contentDescription = "Study", tint = Color(0xFF18221F), modifier = Modifier.size(27.dp))
                                }
                            } else {
                                val navIcon = when (item) {
                                    Tab.PRACTICE -> Icons.Filled.Quiz
                                    Tab.MOCK -> Icons.Filled.Timer
                                    Tab.PROGRESS -> Icons.Filled.Insights
                                    Tab.PROFILE -> Icons.Filled.Person
                                    Tab.STUDY -> Icons.Filled.AutoStories
                                }
                                Icon(navIcon, contentDescription = item.label, tint = if (tab == item) Color(0xFFFFD76B) else Color(0xFFD8E4FF), modifier = Modifier.size(22.dp))
                            }
                        },
                        label = {
                            Text(
                                item.label,
                                fontSize = if (item == Tab.STUDY) 11.sp else 10.sp,
                                fontWeight = if (item == Tab.STUDY) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFFFFD76B),
                            selectedTextColor = Color.White,
                            unselectedIconColor = Color(0xFFD8E4FF),
                            unselectedTextColor = Color(0xFFD8E4FF),
                            indicatorColor = Color(0xFF173F98)
                        ),
                        alwaysShowLabel = true
                    )
                }
            }
        },
        containerColor = Color(0xFFF5F7FC)
    ) { padding ->
        when (tab) {
            Tab.PRACTICE -> PracticeScreen(padding, practiceSubject)
            Tab.MOCK -> MockExamHubScreen(padding)
            Tab.STUDY -> StudyScreen(
                padding = padding,
                onPracticeSubject = { subject ->
                    practiceSubject = subject
                    tab = Tab.PRACTICE
                },
                onProfile = { tab = Tab.PROFILE },
                onExamCenter = { tab = Tab.MOCK }
            )
            Tab.PROGRESS -> ProgressScreen(padding)
            Tab.PROFILE -> ProfileScreen(padding, isPasswordRecovery, authRepository, authSessionVersion, authCallbackError)
        }
    }
}

@Composable
private fun HomeScreen(padding: PaddingValues, onSubjects: () -> Unit, onPapers: () -> Unit, onPractice: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
        Text("ETHIO EXAM PREP", color = Color(0xFFD6A63D), fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(18.dp))
        Text("Your exam. Your future.", color = Color(0xFF13264D), fontSize = 29.sp, fontWeight = FontWeight.Bold)
        Text("Prepare with focus, wherever you are.", color = Color(0xFF5E6D88), modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(24.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF0B2D78)), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(20.dp)) {
                Text("GRADE 12", color = Color(0xFFD6A63D), fontWeight = FontWeight.Bold)
                Text("Build confidence one lesson at a time.", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(vertical = 10.dp))
                Text("Choose your stream and start studying.", color = Color(0xFFD8E4FF))
                Button(onClick = onSubjects, modifier = Modifier.padding(top = 14.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD6A63D), contentColor = Color(0xFF18221F))) { Text("Explore subjects") }
            }
        }
        Spacer(Modifier.height(14.dp))
        ActionCard("Practice questions", "Try original starter questions with explanations.", onPractice)
        Spacer(Modifier.height(10.dp))
        ActionCard("Past examination papers", "Browse Ethiopian examination papers from 2016 EC through 2018 EC.", onPapers)
        Spacer(Modifier.weight(1f))
        Text("Offline starter practice • English interface", color = Color(0xFF78849A), fontSize = 12.sp)
    }
}

@Composable
private fun ActionCard(title: String, subtitle: String, action: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)), shape = RoundedCornerShape(18.dp), onClick = action) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Text(title, color = Color(0xFF13264D), fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            Text(subtitle, color = Color(0xFF5E6D88), fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp))
        }
    }
}

@Composable
private fun SubjectsScreen(padding: PaddingValues, stream: Stream, onStream: (Stream) -> Unit, selected: String?, onSelected: (String?) -> Unit, onPractice: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
        Text(if (selected == null) "Your subjects" else selected, color = Color(0xFF13264D), fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Stream.entries.forEach { item ->
                Button(onClick = { onStream(item); onSelected(null) }, colors = ButtonDefaults.buttonColors(containerColor = if (stream == item) Color(0xFFD6A63D) else Color(0xFFE9EEFA), contentColor = if (stream == item) Color(0xFF18221F) else Color.White)) { Text(item.title, fontSize = 11.sp) }
            }
        }
        Spacer(Modifier.height(14.dp))
        if (selected == null) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(stream.subjects) { subject -> ActionCard(subject, "Open starter practice for $subject.", { onSelected(subject) }) }
            }
        } else {
            Text("Practice questions for $selected", color = Color(0xFF5E6D88))
            Button(onClick = onPractice, modifier = Modifier.padding(top = 16.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD6A63D), contentColor = Color(0xFF18221F))) { Text("Start practice") }
            Button(onClick = { onSelected(null) }, modifier = Modifier.padding(top = 8.dp)) { Text("Back to subjects") }
        }
    }
}

@Composable
private fun PracticeScreen(padding: PaddingValues, preferredSubject: String?) {
    val context = LocalContext.current
    val studyStore = remember(context) { LocalStudyStore(context) }
    val available = remember(preferredSubject) {
        if (preferredSubject == null) PracticeBank.questions
        else PracticeBank.questions.filter { it.subject == preferredSubject }
    }
    var questionIndex by remember(preferredSubject) { mutableIntStateOf(0) }
    var chosen by remember(preferredSubject, questionIndex) { mutableIntStateOf(-1) }
    var finished by remember(preferredSubject) { mutableStateOf(false) }
    var score by remember(preferredSubject) { mutableIntStateOf(0) }
    var practiceRound by remember(preferredSubject) { mutableIntStateOf(0) }
    val question = available.getOrNull(questionIndex) ?: PracticeBank.questions.first()
    var saved by remember(question.id) { mutableStateOf(studyStore.bookmarkedQuestionIds().contains(question.id)) }
    var resultRecorded by remember(question.id, practiceRound) { mutableStateOf(false) }
    LaunchedEffect(question.id, chosen, practiceRound) {
        if (chosen >= 0 && !resultRecorded) {
            studyStore.recordQuestionResult(question.id, chosen, chosen == question.answerIndex)
            resultRecorded = true
        }
    }

    if (available.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("PRACTICE MODE", color = Color(0xFFD6A63D), fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text(preferredSubject ?: "Mixed subjects", color = Color(0xFF13264D), fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Question set coming soon", color = Color(0xFF13264D), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("There are no original practice questions for this subject in the current build yet. We will not replace them with unrelated questions or label invented content as an official exam.", color = Color(0xFF5E6D88), fontSize = 13.sp)
                }
            }
            Text("Choose another subject or return to Study to continue.", color = Color(0xFF5E6D88), fontSize = 13.sp)
        }
    } else Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
        Text("PRACTICE MODE", color = Color(0xFFD6A63D), fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(10.dp))
        Text(preferredSubject ?: "Mixed subjects", color = Color(0xFF13264D), fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Original starter questions • not official past-paper content", color = Color(0xFF78849A), fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
        if (finished) {
            Spacer(Modifier.height(28.dp))
            Text("Practice complete", color = Color(0xFF13264D), fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Your score: $score / ${available.size}", color = Color(0xFFD6A63D), fontSize = 22.sp, modifier = Modifier.padding(top = 12.dp))
            Button(onClick = { practiceRound++; questionIndex = 0; chosen = -1; score = 0; finished = false }, modifier = Modifier.padding(top = 20.dp)) { Text("Try again") }
        } else {
            Text("Question ${questionIndex + 1} of ${available.size}", color = Color(0xFF5E6D88), modifier = Modifier.padding(vertical = 12.dp))
            Text(question.prompt, color = Color(0xFF13264D), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(18.dp))
            question.choices.forEachIndexed { index, choice ->
                val selected = chosen == index
                val background = if (selected) Color(0xFFD6A63D) else Color(0xFFFFFFFF)
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp),
                    colors = CardDefaults.cardColors(containerColor = background),
                    shape = RoundedCornerShape(14.dp),
                    onClick = { if (chosen == -1) chosen = index }
                ) {
                    Text("${('A' + index)}. $choice", color = if (selected) Color(0xFF18221F) else Color(0xFF13264D), modifier = Modifier.padding(16.dp), fontSize = 16.sp)
                }
            }
            if (chosen != -1) {
                val correct = chosen == question.answerIndex
                if (correct && chosen != -1) {
                    Text("Correct", color = Color(0xFF16834A), fontWeight = FontWeight.Bold)
                } else {
                    Text("Not quite. Correct answer: ${question.choices[question.answerIndex]}", color = Color(0xFFB86A00), fontWeight = FontWeight.Bold)
                }
                Text(question.explanation, color = Color(0xFF5E6D88), modifier = Modifier.padding(top = 6.dp))
                Button(onClick = { saved = !saved; studyStore.setBookmarked(question.id, saved) }, modifier = Modifier.padding(top = 8.dp)) { Text(if (saved) "Remove bookmark" else "Save question") }
                Button(
                    onClick = {
                        val updatedScore = score + if (correct) 1 else 0
                        score = updatedScore
                        if (questionIndex == available.lastIndex) {
                            studyStore.recordAttempt("practice", preferredSubject ?: "Mixed subjects", available.size, updatedScore)
                            finished = true
                        } else questionIndex++
                    },
                    modifier = Modifier.padding(top = 14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD6A63D), contentColor = Color(0xFF18221F))
                ) { Text(if (questionIndex == available.lastIndex) "Finish practice" else "Next question") }
            }
        }
    }
}


@Composable
private fun SavedQuestionsScreen(padding: PaddingValues, onBack: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { LocalStudyStore(context) }
    var refresh by remember { mutableIntStateOf(0) }
    val savedIds = remember(refresh) { store.bookmarkedQuestionIds() }
    val incorrectIds = remember(refresh) { store.incorrectQuestionIds() }
    val byId = PracticeBank.questions.associateBy { it.id }

    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
        TextButton(onClick = onBack) { Text("‹  Back to profile", color = Color(0xFFD6A63D)) }
        Text("Revision center", color = Color(0xFF13264D), fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("Your saved questions and questions you have answered incorrectly.", color = Color(0xFF5E6D88), modifier = Modifier.padding(top = 6.dp, bottom = 16.dp))
        Text("BOOKMARKED", color = Color(0xFFD6A63D), fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            items(savedIds.toList()) { id ->
                val q = byId[id]
                if (q != null) {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF))) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Text(q.subject, color = Color(0xFFD6A63D), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(q.prompt, color = Color(0xFF13264D), modifier = Modifier.padding(top = 4.dp))
                            TextButton(onClick = { store.setBookmarked(id, false); refresh++ }) { Text("Remove bookmark", color = Color(0xFFD6A63D)) }
                        }
                    }
                }
            }
            item {
                Spacer(Modifier.height(10.dp))
                Text("NEEDS REVISION", color = Color(0xFFD6A63D), fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            }
            items(incorrectIds.toList()) { id ->
                val q = byId[id]
                if (q != null) {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF))) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Text(q.subject, color = Color(0xFFD6A63D), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(q.prompt, color = Color(0xFF13264D), modifier = Modifier.padding(top = 4.dp))
                            Text("Correct answer: ${q.choices[q.answerIndex]}", color = Color(0xFF16834A), modifier = Modifier.padding(top = 5.dp))
                            Text(q.explanation, color = Color(0xFF5E6D88), fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PapersScreen(padding: PaddingValues) {
    val context = LocalContext.current
    var selectedYear by remember { mutableStateOf<Int?>(null) }
    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
        Text("ETHIOPIAN EXAM ARCHIVE", color = Color(0xFFD6A63D), fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text(selectedYear?.toString() ?: "Past examination papers", color = Color(0xFF13264D), fontSize = 27.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp, bottom = 8.dp))
        if (selectedYear == null) {
            Text("Browse past Ethiopian examination years from 2016 EC through 2018 EC. The 2019 EC examination (2026 GC) is coming soon because it has not yet been released.", color = Color(0xFF5E6D88), modifier = Modifier.padding(bottom = 16.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(StudyCatalog.archiveYears) { year ->
                    ActionCard("Examination year ${year.label}", year.note) { selectedYear = year.ethiopianYear }
                }
                item {
                    ActionCard(StudyCatalog.upcomingArchiveYear.label, StudyCatalog.upcomingArchiveYear.note) { selectedYear = StudyCatalog.upcomingArchiveYear.ethiopianYear }
                }
            }
        } else {
            Text(if (selectedYear == 2019) "COMING SOON" else "PAST EXAMINATION YEAR", color = Color(0xFF5E6D88), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(if (selectedYear == 2019) "The 2019 EC Ethiopian examination (2026 GC) has not been officially released yet. Papers will appear here only after release and verification." else "No third-party paper has been independently verified or imported into this app for $selectedYear EC.", color = Color(0xFFD6A63D), modifier = Modifier.padding(top = 12.dp, bottom = 18.dp))

            if (selectedYear?.let { it in 2016..2018 } == true) {
                val externalArchiveUrl = when (selectedYear) {
                    2016 -> "https://temari.et/exam-prep/papers/grade-12-2016"
                    2017 -> "https://temari.et/exam-prep/papers/grade-12-2017"
                    else -> "https://temari.et/exam-prep/papers/grade-12-2018"
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("EXTERNAL GRADE 12 ARCHIVE", color = Color(0xFF9A711B), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Text("A third-party archive lists Grade 12 entrance-exam papers for this year, with question and answer resources. This source is not the Ministry of Education, and its files have not been independently checked or imported into ETHIO EXAM PREP.", color = Color(0xFF5E6D88), fontSize = 12.sp)
                        TextButton(onClick = {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(externalArchiveUrl)))
                        }) { Text("Open external $selectedYear EC archive", color = Color(0xFFD6A63D)) }
                    }
                }
            }

            Text("The in-app archive will show a paper as verified only after its original document, exam year, subject, stream and answer key have been checked.", color = Color(0xFF5E6D88), modifier = Modifier.padding(top = 12.dp))
            Button(onClick = { selectedYear = null }, modifier = Modifier.padding(top = 20.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD6A63D), contentColor = Color(0xFF18221F))) { Text("Back to all years") }
        }
    }
}

@Composable
private fun ProfileScreen(
    padding: PaddingValues,
    isPasswordRecovery: Boolean,
    auth: SupabaseAuthRepository,
    authSessionVersion: Int,
    authCallbackError: String?
) {
    val context = LocalContext.current
    val store = remember(context) { LocalStudyStore(context) }
    var refreshProgress by remember { mutableIntStateOf(0) }
    val stats = remember(context, refreshProgress) { store.stats() }
    val recentAttempts = remember(context, refreshProgress) { store.recentAttempts(6) }
    val scope = rememberCoroutineScope()
    var showRevision by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var registering by remember { mutableStateOf(false) }
    var authBusy by remember { mutableStateOf(false) }
    var authMessage by remember { mutableStateOf("") }
    var signedInThisSession by remember { mutableStateOf(false) }
    var syncBusy by remember { mutableStateOf(false) }
    var syncMessage by remember { mutableStateOf("") }
    LaunchedEffect(authCallbackError) {
        if (!authCallbackError.isNullOrBlank()) authMessage = authCallbackError
    }

    LaunchedEffect(auth, authSessionVersion, isPasswordRecovery) {
        if (auth.isConfigured()) {
            runCatching { auth.awaitSessionInitialization() }
            signedInThisSession = auth.isSignedIn()
        }
    }

    if (showRevision) {
        SavedQuestionsScreen(padding) { showRevision = false }
    } else Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Image(
                painter = painterResource(id = et.ethioexamprep.R.drawable.ethio_exam_prep_logo),
                contentDescription = "ETHIO EXAM PREP logo",
                modifier = Modifier.size(width = 54.dp, height = 68.dp),
                contentScale = ContentScale.Fit
            )
            Column {
                Text(
                    if (isPasswordRecovery) "Reset your password" else if (signedInThisSession) "Your profile" else if (registering) "Create account" else "Welcome back",
                    color = Color(0xFF13264D), fontSize = 24.sp, fontWeight = FontWeight.Bold
                )
                Text(
                    if (signedInThisSession) "Your learning profile" else "Your study journey starts here",
                    color = Color(0xFF5E6D88), fontSize = 13.sp
                )
            }
        }
        if (!signedInThisSession) {
            Text(
                "Sign in or create your free student account to keep your learning progress synchronized across your devices.",
                color = Color(0xFF5E6D88), fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    if (isPasswordRecovery) "PASSWORD RECOVERY" else if (signedInThisSession) "YOUR STUDY ACCOUNT" else if (registering) "CREATE YOUR ACCOUNT" else "WELCOME BACK • STUDENT LOGIN",
                    color = Color(0xFF0B2D78), fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.1.sp
                )
                Text(
                    if (!auth.isConfigured()) "Cloud account service is not configured."
                    else if (signedInThisSession) "Signed in for this session."
                    else "Create an account or sign in to begin account-based study.",
                    color = Color(0xFF13264D), fontSize = 13.sp
                )
                if (!auth.isConfigured()) {
                    Text(
                        "Supabase project URL and public anon key are required. No demo account is created and your local study data remains on this device.",
                        color = Color(0xFF5E6D88), fontSize = 12.sp
                    )
                }
                if (isPasswordRecovery) {
                    Text("Choose a new password", color = Color(0xFF9A711B), fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = newPassword, onValueChange = { newPassword = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text("New password (minimum 8 characters)") },
                        visualTransformation = PasswordVisualTransformation()
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                authBusy = true
                                authMessage = runCatching { auth.updatePassword(newPassword) }
                                    .fold(
                                        onSuccess = { "Your password has been updated. You can continue with your account." },
                                        onFailure = { it.message ?: "Could not update your password." }
                                    )
                                authBusy = false
                            }
                        },
                        enabled = !authBusy && auth.isConfigured() && newPassword.length >= 8,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD6A63D), contentColor = Color(0xFF18221F))
                    ) { Text(if (authBusy) "Please wait…" else "Update password") }
                }
                if (!signedInThisSession) {
                    OutlinedTextField(
                        value = email, onValueChange = { email = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text("Email address") }
                    )
                    OutlinedTextField(
                        value = password, onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text("Password (minimum 8 characters)") },
                        visualTransformation = PasswordVisualTransformation()
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    authBusy = true
                                    authMessage = ""
                                    authMessage = runCatching {
                                        if (registering) auth.register(email, password) else auth.signIn(email, password)
                                    }.fold(
                                        onSuccess = {
                                            if (registering) {
                                                signedInThisSession = auth.isSignedIn()
                                                if (signedInThisSession) "Account created and signed in."
                                                else "Registration request sent. Check your email for confirmation before signing in."
                                            } else {
                                                signedInThisSession = true
                                                "Successfully signed in."
                                            }
                                        },
                                        onFailure = { it.message ?: "Account request failed. Please try again." }
                                    )
                                    authBusy = false
                                }
                            },
                            enabled = !authBusy && auth.isConfigured() && email.isNotBlank() && password.isNotBlank(),
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD6A63D), contentColor = Color(0xFF18221F))
                        ) {
                            Text(if (authBusy) "Please wait…" else if (registering) "Create account" else "Sign in")
                        }
                        TextButton(onClick = { registering = !registering; authMessage = "" }) {
                            Text(if (registering) "Sign in" else "Register", color = Color(0xFFD6A63D))
                        }
                    }
                    TextButton(
                        onClick = {
                            scope.launch {
                                authBusy = true
                                authMessage = runCatching { auth.sendPasswordRecovery(email) }
                                    .fold(
                                        onSuccess = { "If the address is registered, a password recovery email has been requested." },
                                        onFailure = { it.message ?: "Could not request password recovery." }
                                    )
                                authBusy = false
                            }
                        },
                        enabled = !authBusy && auth.isConfigured() && email.isNotBlank()
                    ) {
                        Text("Forgot password?", color = Color(0xFFD6A63D))
                    }
                }

                if (authMessage.isNotBlank()) {
                    Text(authMessage, color = Color(0xFF9A711B), fontSize = 12.sp)
                }
                Button(
                    onClick = {
                        scope.launch {
                            syncBusy = true
                            syncMessage = ""
                            syncMessage = runCatching { auth.syncProgress(store) }
                                .fold(
                                    onSuccess = { result ->
                                        refreshProgress++
                                        "Synced ${result.uploaded} answers, ${result.bookmarksUploaded} bookmarks and ${result.examAttemptsUploaded} exam results; received ${result.downloaded} answers, ${result.bookmarksDownloaded} bookmarks and ${result.examAttemptsDownloaded} exam results."
                                    },
                                    onFailure = { it.message ?: "Progress sync failed. Your local progress is safe." }
                                )
                            syncBusy = false
                        }
                    },
                    enabled = !syncBusy && signedInThisSession && auth.isConfigured(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2455C6), contentColor = Color.White)
                ) {
                    Text(if (syncBusy) "Synchronizing…" else "Sync study progress")
                }
                if (syncMessage.isNotBlank()) {
                    Text(syncMessage, color = Color(0xFF9A711B), fontSize = 12.sp)
                }
                if (signedInThisSession) {
                    TextButton(onClick = {
                        scope.launch {
                            authBusy = true
                            authMessage = runCatching { auth.signOut(); signedInThisSession = false }
                                .fold(onSuccess = { "Signed out." }, onFailure = { it.message ?: "Could not sign out." })
                            authBusy = false
                        }
                    }, enabled = !authBusy) { Text("Sign out", color = Color(0xFFD6A63D)) }
                }
            }
        }
        if (signedInThisSession) {
            Spacer(Modifier.height(16.dp))
            Text("Saved on this device", color = Color(0xFF0B2D78), fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        Text("Completed mock exams: ${stats.attempts}", color = Color(0xFF13264D))
        Text("Questions answered: ${stats.questionsAnswered}", color = Color(0xFF13264D), modifier = Modifier.padding(top = 6.dp))
        Text("Correct answers: ${stats.correctAnswers}", color = Color(0xFF13264D), modifier = Modifier.padding(top = 6.dp))
        Text("Accuracy: ${stats.accuracyPercent}%", color = Color(0xFF13264D), modifier = Modifier.padding(top = 6.dp))
        Text("Bookmarked questions: ${stats.bookmarkedQuestions}", color = Color(0xFF13264D), modifier = Modifier.padding(top = 6.dp))
        Text("RECENT ACTIVITY", color = Color(0xFFD6A63D), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 18.dp, bottom = 8.dp))
        AttemptHistory(recentAttempts)
        ActionCard("Open revision center", "Review bookmarked questions and questions you answered incorrectly.", { showRevision = true })
            Text("Study history is always saved on this device first. Cloud synchronization requires the Supabase project credentials and all database migrations to be configured and tested.", color = Color(0xFF5E6D88), modifier = Modifier.padding(top = 14.dp))
        }
    }
}


@Composable
private fun StudyScreen(
    padding: PaddingValues,
    onPracticeSubject: (String) -> Unit,
    onProfile: () -> Unit,
    onExamCenter: () -> Unit
) {
    var grade by remember { mutableIntStateOf(12) }
    var stream by remember { mutableStateOf(Stream.NATURAL) }
    var selectedSubject by remember { mutableStateOf<String?>(null) }
    val subjects = StudyCatalog.subjectsFor(grade, stream)
    val context = LocalContext.current
    val practiceCounts = remember { PracticeBank.questions.groupingBy { it.subject }.eachCount() }

    if (selectedSubject == null) {
        Column(Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                            Image(
                                painter = painterResource(id = et.ethioexamprep.R.drawable.ethio_exam_prep_logo),
                                contentDescription = "ETHIO EXAM PREP logo",
                                modifier = Modifier.size(width = 48.dp, height = 58.dp),
                                contentScale = ContentScale.Fit
                            )
                            Column {
                                Text("ETHIO EXAM PREP", color = Color(0xFF13264D), fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                Text("LEARN • PRACTISE • ACHIEVE", color = Color(0xFF5E6D88), fontSize = 9.sp, letterSpacing = 1.2.sp)
                            }
                        }
                        Box(
                            modifier = Modifier.size(42.dp).background(Color(0xFFFFFFFF), CircleShape).clickable(onClick = onProfile),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Person, contentDescription = "Student profile", tint = Color(0xFFD6A63D))
                        }
                    }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("WELCOME TO YOUR STUDY SPACE", color = Color(0xFFD6A63D), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
                        Text("Your future is\nworth preparing for.", color = Color(0xFF13264D), fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold)
                        Text("Build confidence with focused learning and exam practice.", color = Color(0xFF5E6D88), fontSize = 14.sp)
                    }
                }
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0B2D78)),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("YOUR EXAM JOURNEY", color = Color(0xFFFFD76B), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                            Text("Prepare smarter.\nGo further.", color = Color(0xFFFFFFFF), fontSize = 24.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold)
                            Text("Choose your grade, explore your subjects and keep moving toward your goal.", color = Color(0xFFD8E4FF), fontSize = 13.sp)
                            Button(
                                onClick = { selectedSubject = subjects.firstOrNull() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD6A63D), contentColor = Color(0xFF18221F)),
                                shape = RoundedCornerShape(13.dp)
                            ) {
                                Text("Continue learning", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                item {
                    ActionCard(
                        "Exam center & past papers",
                        "Open timed mock examinations and the Ethiopian exam archive.",
                        onExamCenter
                    )
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("SELECT YOUR GRADE", color = Color(0xFFD6A63D), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            (9..12).forEach { value ->
                                val selected = grade == value
                                Button(
                                    onClick = { grade = value; selectedSubject = null },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(13.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (selected) Color(0xFFD6A63D) else Color(0xFFFFFFFF),
                                        contentColor = if (selected) Color(0xFF18221F) else Color(0xFF13264D)
                                    ),
                                    contentPadding = PaddingValues(vertical = 12.dp, horizontal = 4.dp)
                                ) {
                                    Text("$value", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Text(
                            if (grade >= 11) "Choose your academic stream" else "General secondary curriculum",
                            color = Color(0xFF5E6D88), fontSize = 12.sp
                        )
                        if (grade >= 11) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Stream.entries.forEach { item ->
                                    val selected = stream == item
                                    Button(
                                        onClick = { stream = item },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (selected) Color(0xFFD6A63D) else Color(0xFFE9EEFA),
                                            contentColor = Color(0xFF13264D)
                                        ),
                                        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 8.dp)
                                    ) {
                                        Text(item.title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Explore your subjects", color = Color(0xFF13264D), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text(if (grade >= 11) "${stream.title} • Grade $grade" else "Grade $grade", color = Color(0xFF5E6D88), fontSize = 12.sp)
                        }
                        Text("${subjects.size} subjects", color = Color(0xFFD6A63D), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                items(subjects) { subject ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)),
                        shape = RoundedCornerShape(17.dp),
                        onClick = { selectedSubject = subject }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 17.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(13.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(42.dp).background(Color(0xFFE9EEFA), RoundedCornerShape(13.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(subject.take(1), color = Color(0xFFD6A63D), fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(Modifier.weight(1f)) {
                                Text(subject, color = Color(0xFF13264D), fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                val questionCount = practiceCounts[subject] ?: 0
                                Text(
                                    if (questionCount > 0) "$questionCount original practice questions available"
                                    else "Practice questions and verified textbook coming soon",
                                    color = Color(0xFF5E6D88), fontSize = 11.sp
                                )
                            }
                            Text("›", color = Color(0xFFD6A63D), fontSize = 27.sp, fontWeight = FontWeight.Light)
                        }
                    }
                }
                item {
                    Text(
                        "Study materials are added only when verified source content is available.",
                        color = Color(0xFF78849A), fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    } else {
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp)) {
            TextButton(onClick = { selectedSubject = null }) { Text("‹  Back to study space", color = Color(0xFFD6A63D)) }
            Text("GRADE $grade", color = Color(0xFFD6A63D), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text(selectedSubject!!, color = Color(0xFF13264D), fontSize = 29.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            Text(if (grade >= 11) stream.title else "General curriculum", color = Color(0xFF5E6D88), modifier = Modifier.padding(top = 5.dp))
            val availablePracticeQuestions = practiceCounts[selectedSubject!!] ?: 0
            Text(
                if (availablePracticeQuestions > 0) "$availablePracticeQuestions original practice questions are available in this build."
                else "A subject-specific practice set has not been added yet. No unrelated questions will be substituted.",
                color = Color(0xFF5E6D88), fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp)
            )
            Button(
                onClick = { onPracticeSubject(selectedSubject!!) },
                modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD6A63D), contentColor = Color(0xFF18221F)),
                shape = RoundedCornerShape(13.dp)
            ) {
                Text("Practice this subject", fontWeight = FontWeight.Bold)
            }
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("TEXTBOOK & CHAPTER LIBRARY", color = Color(0xFFD6A63D), fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
                    Text("Your learning materials belong here.", color = Color(0xFF13264D), fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Open the Ministry-linked textbook PDF and use the chapter outline where one has been verified. Older archive books are clearly marked so they are not mistaken for current curriculum editions.",
                        color = Color(0xFF5E6D88), fontSize = 13.sp
                    )
                    val textbookResources = TextbookCatalog.resourcesFor(grade, selectedSubject!!)
                    if (textbookResources.isEmpty()) {
                        Text(
                            "No direct textbook PDF has been catalogued for this grade and subject yet. Check the Ministry digital library for newer releases.",
                            color = Color(0xFF9A711B), fontSize = 12.sp
                        )
                    } else {
                        textbookResources.forEach { resource ->
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(resource.title, color = Color(0xFF13264D), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                Text(
                                    if (resource.currentCurriculumEdition) "CURRENT CURRICULUM SOURCE"
                                    else "MINISTRY ARCHIVE SOURCE · EDITION CHECK REQUIRED",
                                    color = if (resource.currentCurriculumEdition) Color(0xFF16834A) else Color(0xFF9A711B),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(resource.sourceNote, color = Color(0xFF5E6D88), fontSize = 11.sp)
                                if (resource.chapters.isNotEmpty()) {
                                    Text("CHAPTER OUTLINE", color = Color(0xFFD6A63D), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    resource.chapters.forEach { chapter ->
                                        Text(
                                            "Unit ${chapter.number} · ${chapter.title} · p. ${chapter.firstPage}",
                                            color = Color(0xFF13264D), fontSize = 12.sp
                                        )
                                    }
                                }
                                TextButton(onClick = {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(resource.pdfUrl)))
                                }) {
                                    Text("Open Grade $grade textbook PDF", color = Color(0xFFD6A63D))
                                }
                            }
                        }
                    }
                    TextButton(onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://moe.gov.et/resources/digital-library-e-learning?lang=en")))
                    }) {
                        Text("Open Ministry digital library", color = Color(0xFFD6A63D))
                    }
                }
            }
        }
    }
}
@Composable
private fun MockExamHubScreen(padding: PaddingValues) {
    var destination by remember { mutableStateOf("hub") }
    when (destination) {
        "exam" -> MockExamScreen(padding)
        "papers" -> PapersScreen(padding)
        else -> Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
            Text("EXAM CENTER", color = Color(0xFFD6A63D), fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("Prepare under exam conditions.", color = Color(0xFF13264D), fontSize = 27.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp, bottom = 18.dp))
            ActionCard("Start a mock examination", "Take a timed test, answer questions and review your result.", { destination = "exam" })
            Spacer(Modifier.height(12.dp))
            ActionCard("Past examination papers", "Browse the archive by year, subject and stream. Only verified uploads are presented as available.", { destination = "papers" })
        }
    }
}

@Composable
private fun ProgressScreen(padding: PaddingValues) {
    val context = LocalContext.current
    val store = remember(context) { LocalStudyStore(context) }
    val stats = remember(context) { store.stats() }
    val recentAttempts = remember(context) { store.recentAttempts(8) }
    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp).verticalScroll(rememberScrollState())) {
        Text("YOUR PROGRESS", color = Color(0xFFD6A63D), fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Text("See how your preparation is improving.", color = Color(0xFF13264D), fontSize = 25.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp, bottom = 18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Mock exams", stats.attempts.toString(), Modifier.weight(1f))
            StatCard("Accuracy", "${stats.accuracyPercent}%", Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Answered", stats.questionsAnswered.toString(), Modifier.weight(1f))
            StatCard("Correct", stats.correctAnswers.toString(), Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))
        Text("Your saved questions: ${stats.bookmarkedQuestions}", color = Color(0xFF13264D))
        Text("RECENT ACTIVITY", color = Color(0xFFD6A63D), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 22.dp, bottom = 8.dp))
        AttemptHistory(recentAttempts)
        Text("These figures come from practice and exam activity recorded on this device.", color = Color(0xFF5E6D88), modifier = Modifier.padding(top = 8.dp))
    }
}


@Composable
private fun AttemptHistory(attempts: List<et.ethioexamprep.data.ExamAttempt>) {
    if (attempts.isEmpty()) {
        Text("No completed examinations yet. Your results will appear here after your first mock exam.", color = Color(0xFF5E6D88), fontSize = 13.sp, modifier = Modifier.padding(vertical = 8.dp))
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            attempts.forEach { attempt ->
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)), shape = RoundedCornerShape(15.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(if (attempt.mode == "mock_exam") "Mock examination" else attempt.mode.replace('_', ' ').replaceFirstChar { it.uppercase() }, color = Color(0xFF13264D), fontWeight = FontWeight.SemiBold)
                            Text("${attempt.subject} • ${SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(attempt.completedAt))}", color = Color(0xFF5E6D88), fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${attempt.correctCount}/${attempt.questionCount}", color = Color(0xFFD6A63D), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("${attempt.scorePercent}%", color = Color(0xFF5E6D88), fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(title, color = Color(0xFF5E6D88), fontSize = 12.sp)
            Text(value, color = Color(0xFFD6A63D), fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 5.dp))
        }
    }
}
