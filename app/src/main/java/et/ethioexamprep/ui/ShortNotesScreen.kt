package et.ethioexamprep.ui

import android.util.Base64
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import java.io.ByteArrayInputStream
import java.util.zip.GZIPInputStream

private data class RevisionNote(val id:String,val grade:Int,val subject:String,val title:String,val body:String)

private fun readRevisionNotes(context: android.content.Context): List<RevisionNote> = runCatching {
    val encoded=context.assets.open("short-notes.json.gz.b64").bufferedReader().use { it.readText() }
    val compressed=Base64.decode(encoded,Base64.DEFAULT)
    val json=GZIPInputStream(ByteArrayInputStream(compressed)).bufferedReader().use { it.readText() }
    val array=JSONArray(json)
    List(array.length()) { i ->
        val o=array.getJSONObject(i)
        RevisionNote(o.getString("id"),o.getInt("grade"),o.getString("subject"),o.getString("title"),o.getString("body"))
    }
}.getOrElse { emptyList() }

@Composable
fun ShortNotesScreen(padding: PaddingValues,onBack:()->Unit) {
    val context= LocalContext.current
    val notes= remember { readRevisionNotes(context) }
    var grade by remember { mutableIntStateOf(12) }
    var subject by remember { mutableStateOf("All subjects") }
    var query by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf<String?>(null) }
    val subjects= remember(notes) { listOf("All subjects")+notes.map { it.subject }.distinct().sorted() }
    val filtered= remember(notes,grade,subject,query) {
        notes.filter { it.grade==grade && (subject=="All subjects" || it.subject==subject) &&
            (query.isBlank() || it.title.contains(query,true) || it.body.contains(query,true) || it.subject.contains(query,true)) }
    }
    Column(Modifier.fillMaxSize().padding(padding)) {
        LazyColumn(
            modifier=Modifier.fillMaxSize(),
            contentPadding=PaddingValues(18.dp),
            verticalArrangement=Arrangement.spacedBy(10.dp)
        ) {
            item {
                TextButton(onClick=onBack) { Text("‹  Back to Learn",color=Color(0xFFD6A63D)) }
                Text("200 SHORT REVISION NOTES",color=Color(0xFFD6A63D),fontWeight=FontWeight.Bold,letterSpacing=1.5.sp)
                Text("Fast, focused revision for Grades 9–12",color=Color(0xFFF4F1E8),fontSize=23.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=5.dp))
                Text("${notes.size} offline notes across 13 subjects",color=Color(0xFFCBD9F5),fontSize=12.sp,modifier=Modifier.padding(top=4.dp))
            }
            item {
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                    (9..12).forEach { g ->
                        Button(onClick={grade=g;expanded=null},modifier=Modifier.weight(1f),
                            colors=ButtonDefaults.buttonColors(containerColor=if(grade==g) Color(0xFFD6A63D) else Color(0xFF123F9E),contentColor=if(grade==g) Color(0xFF071B4A) else Color.White),
                            contentPadding=PaddingValues(vertical=9.dp,horizontal=2.dp)) { Text("Grade $g",fontSize=11.sp,fontWeight=FontWeight.Bold) }
                    }
                }
            }
            item {
                OutlinedTextField(value=query,onValueChange={query=it},modifier=Modifier.fillMaxWidth(),
                    label={Text("Search notes")},singleLine=true)
            }
            item {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                    subjects.forEach { s ->
                        FilterChip(selected=subject==s,onClick={subject=s;expanded=null},label={Text(s)})
                    }
                }
            }
            item { Text("${filtered.size} notes • Grade $grade",color=Color(0xFFD6A63D),fontWeight=FontWeight.SemiBold) }
            if(filtered.isEmpty()) item { Text("No notes match this filter.",color=Color(0xFFCBD9F5)) }
            items(filtered,key={it.id}) { note ->
                Card(onClick={expanded=if(expanded==note.id)null else note.id},
                    colors=CardDefaults.cardColors(containerColor=Color(0xFF123F9E)),shape=RoundedCornerShape(15.dp)) {
                    Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        Text(note.subject.uppercase(),color=Color(0xFFD6A63D),fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
                        Text(note.title,color=Color(0xFFF4F1E8),fontWeight=FontWeight.SemiBold,fontSize=15.sp)
                        if(expanded==note.id) Text(note.body,color=Color(0xFFCBD9F5),fontSize=13.sp)
                        else Text("Tap to read note",color=Color(0xFFCBD9F5),fontSize=11.sp)
                    }
                }
            }
        }
    }
}
