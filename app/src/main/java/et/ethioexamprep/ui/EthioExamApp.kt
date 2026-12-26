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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import et.ethioexamprep.data.Stream
import et.ethioexamprep.data.StudyCatalog

private enum class Tab(val label: String) { HOME("Home"), SUBJECTS("Subjects"), PAPERS("Past Papers"), PROFILE("Profile") }

@Composable
fun EthioExamApp() {
    var tab by remember { mutableStateOf(Tab.HOME) }
    var selectedStream by remember { mutableStateOf(Stream.NATURAL) }
    var selectedSubject by remember { mutableStateOf<String?>(null) }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF123D31)) {
                Tab.entries.forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item; selectedSubject = null },
                        icon = {},
                        label = { Text(item.label, fontSize = 11.sp) }
                    )
                }
            }
        },
        containerColor = Color(0xFF18221F)
    ) { padding ->
        when (tab) {
            Tab.HOME -> HomeScreen(padding, onSubjects = { tab = Tab.SUBJECTS }, onPapers = { tab = Tab.PAPERS })
            Tab.SUBJECTS -> SubjectsScreen(padding, selectedStream, { selectedStream = it }, selectedSubject, { selectedSubject = it })
            Tab.PAPERS -> PapersScreen(padding)
            Tab.PROFILE -> ProfileScreen(padding)
        }
    }
}

@Composable
private fun HomeScreen(padding: PaddingValues, onSubjects: () -> Unit, onPapers: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
        Text("ETHIO EXAM PREP", color = Color(0xFFD6A63D), fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(18.dp))
        Text("Your exam. Your future.", color = Color(0xFFF4F1E8), fontSize = 29.sp, fontWeight = FontWeight.Bold)
        Text("Prepare with focus, wherever you are.", color = Color(0xFFB7C8BE), modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(24.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF123D31)), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(20.dp)) {
                Text("GRADE 12", color = Color(0xFFD6A63D), fontWeight = FontWeight.Bold)
                Text("Build confidence one lesson at a time.", color = Color(0xFFF4F1E8), fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(vertical = 10.dp))
                Text("Choose your stream and start studying.", color = Color(0xFFB7C8BE))
                Button(onClick = onSubjects, modifier = Modifier.padding(top = 14.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD6A63D), contentColor = Color(0xFF18221F))) { Text("Explore subjects") }
            }
        }
        Spacer(Modifier.height(16.dp))
        ActionCard("Past examination papers", "Browse the 2016–2019 archive categories.", onPapers)
        Spacer(Modifier.height(12.dp))
        ActionCard("Practice & mock exams", "Practice questions and timed exams will appear as verified content is published.", onSubjects)
        Spacer(Modifier.weight(1f))
        Text("Learn online or offline • English & Amharic-ready", color = Color(0xFF9EAEA5), fontSize = 12.sp)
    }
}

@Composable
private fun ActionCard(title: String, subtitle: String, action: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF24332D)), shape = RoundedCornerShape(18.dp), onClick = action) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Text(title, color = Color(0xFFF4F1E8), fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            Text(subtitle, color = Color(0xFFB7C8BE), fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp))
        }
    }
}

@Composable
private fun SubjectsScreen(padding: PaddingValues, stream: Stream, onStream: (Stream) -> Unit, selected: String?, onSelected: (String?) -> Unit) {
    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
        Text(if (selected == null) "Your subjects" else selected, color = Color(0xFFF4F1E8), fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Stream.entries.forEach { item ->
                Button(onClick = { onStream(item); onSelected(null) }, colors = ButtonDefaults.buttonColors(containerColor = if (stream == item) Color(0xFFD6A63D) else Color(0xFF30463C), contentColor = if (stream == item) Color(0xFF18221F) else Color.White)) { Text(item.title) }
            }
        }
        Spacer(Modifier.height(14.dp))
        if (selected == null) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(stream.subjects) { subject -> ActionCard(subject, "Open chapters, notes, formulas and practice.", { onSelected(subject) }) }
            }
        } else {
            Text("Study materials for $selected will be added after content review.", color = Color(0xFFB7C8BE))
            Spacer(Modifier.height(12.dp))
            Text("No unverified questions or answer keys are displayed.", color = Color(0xFFD6A63D))
            Button(onClick = { onSelected(null) }, modifier = Modifier.padding(top = 16.dp)) { Text("Back to subjects") }
        }
    }
}

@Composable
private fun PapersScreen(padding: PaddingValues) {
    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
        Text("Past paper archive", color = Color(0xFFF4F1E8), fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("Archive years are categories, not a claim that every paper is available.", color = Color(0xFFB7C8BE), modifier = Modifier.padding(top = 8.dp, bottom = 18.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(StudyCatalog.archiveYears) { year ->
                ActionCard(year.label, year.note, {})
            }
        }
        Text("Calendar system and source details will be shown with each verified document.", color = Color(0xFFD6A63D), modifier = Modifier.padding(top = 16.dp))
    }
}

@Composable
private fun ProfileScreen(padding: PaddingValues) {
    Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
        Text("Your learning profile", color = Color(0xFFF4F1E8), fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text("Sign-in, saved progress, study plans and achievements will be enabled when secure account and sync services are connected.", color = Color(0xFFB7C8BE))
    }
}
