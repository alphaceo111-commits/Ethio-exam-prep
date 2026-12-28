package et.ethioexamprep.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class EntrancePaperCollection(val ec:Int,val papers:Int,val subjects:Int,val questions:Int,val url:String,val subjectNames:String)
private val entrancePaperCollections=listOf(
    EntrancePaperCollection(2018,45,9,3632,"https://temari.et/exam-prep/papers/grade-12-2018","Biology • Chemistry • Economics • English • Geography • History • Mathematics • Physics • Scholastic Aptitude"),
    EntrancePaperCollection(2017,29,9,2042,"https://temari.et/exam-prep/papers/grade-12-2017","Biology • Chemistry • Economics • English • Geography • History • Mathematics • Physics • Scholastic Aptitude"),
    EntrancePaperCollection(2016,28,10,2064,"https://temari.et/exam-prep/papers/grade-12-2016","Biology • Chemistry • Civics • Economics • English • Geography • History • Mathematics • Physics • Scholastic Aptitude")
)

@Composable
fun PapersScreen(padding:PaddingValues) {
    val context=LocalContext.current
    LazyColumn(Modifier.fillMaxSize().padding(padding),contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        item {
            Text("ETHIOPIAN ENTRANCE EXAM ARCHIVE",color=Color(0xFFD6A63D),fontWeight=FontWeight.Bold,letterSpacing=1.5.sp)
            Text("Grade 12 past papers",color=Color(0xFFF4F1E8),fontSize=26.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=6.dp))
            Text("Browse the published collections by Ethiopian Calendar year. The source pages host question PDFs and answer/explanation PDFs.",color=Color(0xFFCBD9F5),fontSize=12.sp,modifier=Modifier.padding(top=5.dp))
        }
        items(entrancePaperCollections.size) { index ->
            val collection=entrancePaperCollections[index]
            Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF123F9E)),shape=RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text("${collection.ec} EC  •  Grade 12",color=Color(0xFFD6A63D),fontSize=17.sp,fontWeight=FontWeight.Bold)
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        Column(Modifier.weight(1f)) { Text("${collection.papers}",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold);Text("Papers",color=Color(0xFFCBD9F5),fontSize=11.sp) }
                        Column(Modifier.weight(1f)) { Text("${collection.subjects}",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold);Text("Subjects",color=Color(0xFFCBD9F5),fontSize=11.sp) }
                        Column(Modifier.weight(1f)) { Text(collection.questions.toString(),color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold);Text("Answered questions",color=Color(0xFFCBD9F5),fontSize=11.sp) }
                    }
                    Text(collection.subjectNames,color=Color(0xFFCBD9F5),fontSize=11.sp)
                    Button(onClick={context.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(collection.url)))},
                        colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFD6A63D),contentColor=Color(0xFF071B4A))) { Text("Open ${collection.ec} EC paper collection") }
                }
            }
        }
        item {
            Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF0B2D78)),shape=RoundedCornerShape(16.dp)) {
                Text("These are external source collections, not PDFs stored offline in this APK. 2019 EC is not listed because its examination release has not been verified.",color=Color(0xFFCBD9F5),fontSize=12.sp,modifier=Modifier.padding(15.dp))
            }
        }
    }
}
