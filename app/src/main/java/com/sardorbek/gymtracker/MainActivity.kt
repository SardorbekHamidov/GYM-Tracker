package com.sardorbek.gymtracker

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import java.io.File

private data class Workout(val day: Int, val title: String, val exercises: List<String>)
private val plan = listOf(
 Workout(1,"Orqa", listOf("Lat pulldown — 2×10–12","Seated cable row — 2×10–12","Chest-supported row — 2×10","Face pull — 2×12")),
 Workout(2,"Ko‘krak", listOf("Machine chest press — 2×10–12","Incline machine press — 2×10","Cable fly — 2×12")),
 Workout(3,"Oyoq", listOf("Leg press — 2×10","Seated leg curl — 2×12","Leg extension — 2×10","Calf raise — 2×12")),
 Workout(4,"Yelka", listOf("Machine shoulder press — 2×10","Lateral raise — 2×12","Reverse pec deck — 2×12")),
 Workout(5,"Biceps", listOf("Cable biceps curl — 2×12","Machine preacher curl — 2×10")),
 Workout(6,"Triceps", listOf("Cable pushdown — 2×12","Overhead cable extension — 2×10")),
 Workout(7,"Orqa", listOf("Lat pulldown — 2×10","Seated row — 2×12","Straight-arm pulldown — 2×12","Face pull — 2×12")),
 Workout(8,"Ko‘krak", listOf("Machine chest press — 2×10","Incline press — 2×10","Cable fly — 2×12")),
 Workout(9,"Oyoq", listOf("Leg press — 2×10","Leg curl — 2×12","Leg extension — 2×10","Calf raise — 2×12")),
 Workout(10,"Yelka", listOf("Machine shoulder press — 2×10","Lateral raise — 2×12","Reverse pec deck — 2×12")),
 Workout(11,"Biceps + triceps", listOf("Cable curl — 2×12","Hammer curl — 2×10","Cable pushdown — 2×12")),
 Workout(12,"Core", listOf("Dead bug — 2×8","Bird dog — 2×8","Plank — 2×15–20 soniya"))
)

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { GymApp() } }
}

@Composable
private fun GymApp() {
 val context = LocalContext.current
 val prefs = remember { context.getSharedPreferences("gym_tracker", Context.MODE_PRIVATE) }
 var refresh by remember { mutableIntStateOf(0) }
 var selected by remember { mutableIntStateOf(1) }
 var note by remember(selected, refresh) { mutableStateOf(prefs.getString("note_$selected","") ?: "") }
 var photo by remember(selected, refresh) { mutableStateOf(prefs.getString("photo_$selected", null)) }
 val done = remember(refresh) { (1..12).filter { prefs.getBoolean("done_$it", false) }.toSet() }
 val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
  if (uri != null) try {
   val file = File(context.filesDir, "day_${selected}_${System.currentTimeMillis()}.jpg")
   context.contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use { output -> input.copyTo(output) } }
   prefs.edit().putString("photo_$selected", file.absolutePath).apply()
   photo = file.absolutePath
  } catch (_: Exception) {}
 }
 MaterialTheme(colorScheme = darkColorScheme(primary=Color(0xFF9BE15D), background=Color(0xFF101310), surface=Color(0xFF1B211B), onPrimary=Color(0xFF101310))) {
  Surface(Modifier.fillMaxSize(), color=Color(0xFF101310)) {
   LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
    item {
     Text("GYM TRACKER", fontSize=25.sp, fontWeight=FontWeight.ExtraBold, color=Color(0xFF9BE15D))
     Text("12 mashg‘ulotlik kuzatuv rejasi", color=Color.LightGray)
    }
    item {
     Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF1B211B))) {
      Column(Modifier.padding(16.dp)) {
       Text("Progress: ${done.size}/12", fontSize=20.sp, fontWeight=FontWeight.Bold, color=Color(0xFF9BE15D))
       LinearProgressIndicator(progress={done.size/12f}, modifier=Modifier.fillMaxWidth().padding(top=8.dp))
      }
     }
    }
    item { Text("Mashg‘ulot kunini tanla", fontWeight=FontWeight.Bold, fontSize=18.sp) }
    items(plan) { w ->
     Card(onClick={ selected=w.day; note=prefs.getString("note_${w.day}","") ?: ""; photo=prefs.getString("photo_${w.day}",null) },
      colors=CardDefaults.cardColors(containerColor=if(selected==w.day) Color(0xFF2A3825) else Color(0xFF1B211B)),
      shape=RoundedCornerShape(14.dp)) {
      Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment=Alignment.CenterVertically) {
       Column(Modifier.weight(1f)) { Text("KUN ${w.day} · ${w.title}", fontWeight=FontWeight.Bold); Text("${w.exercises.size} ta mashq", color=Color.LightGray, fontSize=12.sp) }
       if(done.contains(w.day)) Text("✓", color=Color(0xFF9BE15D), fontSize=22.sp)
      }
     }
    }
    item {
     val w=plan[selected-1]
     Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF1B211B)), shape=RoundedCornerShape(18.dp)) {
      Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
       Text("KUN $selected — ${w.title}", fontSize=20.sp, fontWeight=FontWeight.Bold)
       w.exercises.forEach { Text("• $it") }
       OutlinedTextField(value=note, onValueChange={note=it; prefs.edit().putString("note_$selected",it).apply()}, modifier=Modifier.fillMaxWidth(), label={Text("Mashg‘ulot qaydi")})
       Button(onClick={picker.launch("image/*")}, modifier=Modifier.fillMaxWidth()) { Text(if(photo==null) "Bugungi rasmni yuklash" else "Rasmni almashtirish") }
       if(photo!=null && File(photo!!).exists()) AsyncImage(model=File(photo!!), contentDescription="Kunlik surat", modifier=Modifier.fillMaxWidth().height(210.dp), contentScale=ContentScale.Crop)
       Button(onClick={prefs.edit().putBoolean("done_$selected",!done.contains(selected)).apply(); refresh++}, modifier=Modifier.fillMaxWidth()) {
        Text(if(done.contains(selected)) "Bajarildi — bekor qilish" else "Mashg‘ulotni bajardim")
       }
      }
     }
    }
    item { Text("Rasmlar va qaydlar telefon ichida saqlanadi. Ilovani o‘chirishdan oldin rasmlarni zaxiralang. Mashqlarni murabbiy nazoratida, yengil qarshilikda bajaring.", color=Color.LightGray, fontSize=12.sp) }
   }
  }
 }
}
