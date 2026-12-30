package com.sardorbek.gymtracker

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class Exercise(
    val name: String,
    val machine: String,
    val sets: Int,
    val reps: String,
    val description: String,
    val formTip: String,
    val group: String
)

private data class DayPlan(val day: Int, val title: String, val focus: String, val exercises: List<Exercise>)

private fun ex(
    name: String,
    machine: String,
    sets: Int,
    reps: String,
    description: String,
    tip: String,
    group: String = "Asosiy"
) = Exercise(name, machine, sets, reps, description, tip, group)

private val plan = listOf(
    DayPlan(1, "Orqa", "Orqa mushaklari va gavda nazorati", listOf(
        ex("Yengil yurish", "Yo‘lakcha", 1, "5 daqiqa", "Tanani mashg‘ulotga tayyorlash uchun qulay tezlikda yuring.", "Nafasni tekis saqlang.", "Qizish"),
        ex("Yelka aylantirish", "Jihozsiz", 1, "10+10", "Yelkalarni oldinga va orqaga sekin aylantiring.", "Harakatni og‘riqsiz amplitudada bajaring.", "Qizish"),
        ex("Lat pulldown", "Yuqoridan tortish trenajyori", 3, "10–12", "Tutqichni ko‘krak yuqorisiga nazorat bilan torting, so‘ng sekin qaytaring.", "Belni ortiqcha qayirmang."),
        ex("Seated cable row", "O‘tirib tortish trenajyori", 3, "10–12", "Tutqichni qorin tomonga tortib, kuraklarni yengil yaqinlashtiring.", "Tanani oldinga-orqaga tebratmang."),
        ex("Chest-supported row", "Ko‘krak tayanchli row", 2, "10", "Ko‘krak tayanchda qolgan holda tutqichlarni torting.", "Bo‘yin va yelkani bo‘sh tuting."),
        ex("Straight-arm pulldown", "Kabel trenajyori", 2, "12", "Qo‘llarni deyarli tekis tutib, tutqichni son tomonga tushiring.", "Bel bilan siltamang."),
        ex("Face pull", "Arqonli kabel", 2, "12", "Arqonni yuz tomonga torting, tirsaklar yon tomonga ochilsin.", "Yengil vazndan boshlang."),
        ex("Yengil kardio", "Velotrenajyor", 1, "5–8 daqiqa", "Mashg‘ulotni yengil tempda yakunlang.", "Nafasni tiklashga imkon bering.", "Kardio")
    )),
    DayPlan(2, "Ko‘krak", "Ko‘krak va yuqori gavda", listOf(
        ex("Yengil velosiped", "Velotrenajyor", 1, "5 daqiqa", "Oson tempda pedal aylantiring.", "Qizish uchun, charchash uchun emas.", "Qizish"),
        ex("Qo‘l va yelka mobilizatsiyasi", "Jihozsiz", 1, "2 daqiqa", "Qo‘lni yengil aylantirib, yelkani tayyorlang.", "Keskin harakat qilmang.", "Qizish"),
        ex("Machine chest press", "Ko‘krak press trenajyori", 3, "10–12", "Tutqichlarni ko‘krakdan oldinga itaring va nazorat bilan qaytaring.", "Belni suyanchiqdan uzmang."),
        ex("Incline chest press", "Qiya ko‘krak pressi", 3, "10", "Qiya suyanchiqda tutqichlarni oldinga itaring.", "Yelkani quloqqa ko‘tarmang."),
        ex("Pec deck fly", "Butterfly trenajyori", 2, "12", "Qo‘llarni oldinda yaqinlashtirib, sekin oching.", "Harakatni nazorat qiling."),
        ex("Cable fly", "Krossover kabel", 2, "12", "Kabel tutqichlarini ko‘krak oldida birlashtiring.", "Tirsakni biroz bukilgan saqlang."),
        ex("Triceps pushdown", "Kabel + arqon", 2, "12", "Tirsaklarni yoningizda ushlab, tutqichni pastga bosing.", "Tirsakni oldinga siljitmang."),
        ex("Yengil yurish", "Yo‘lakcha", 1, "5–8 daqiqa", "Qulay tempda yurib, nafasni tiklang.", "Yakunida sekinlashtiring.", "Kardio")
    )),
    DayPlan(3, "Oyoq", "Oyoq va muvozanat", listOf(
        ex("Yo‘lakchada yurish", "Yo‘lakcha", 1, "5 daqiqa", "Yengil yurish bilan oyoqlarni qizdiring.", "Tezlikni asta oshiring.", "Qizish"),
        ex("To‘piq va son mobilizatsiyasi", "Jihozsiz", 1, "2 daqiqa", "To‘piq va son bo‘g‘imlarini nazorat bilan harakatlantiring.", "Og‘riq bo‘lmasin.", "Qizish"),
        ex("Leg press", "Leg press trenajyori", 3, "10–12", "Platformani itaring, tizzalarni qattiq qulflamang.", "Bel suyanchiqda qolsin."),
        ex("Seated leg curl", "O‘tirib oyoq bukish", 3, "12", "Tovonlarni pastga-orqaga tortib, sekin qaytaring.", "Og‘irlikni tashlab yubormang."),
        ex("Leg extension", "Oyoq yozish trenajyori", 2, "10–12", "Tizzani nazorat bilan yozing va sekin tushiring.", "Keskin tepishdan saqlaning."),
        ex("Hip abductor", "Son tashqi mushak trenajyori", 2, "12", "Tizzalarni tashqariga ochib, sekin qaytaring.", "Belni suyanchiqda tuting."),
        ex("Calf raise", "Boldir trenajyori", 2, "12", "Tovonni ko‘tarib, sekin pastga tushiring.", "Harakat amplitudasini nazorat qiling."),
        ex("Velotrenajyor", "Velotrenajyor", 1, "5–8 daqiqa", "Yengil tempda pedal aylantiring.", "Sovush uchun.", "Kardio")
    )),
    DayPlan(4, "Yelka", "Yelka va yuqori gavda barqarorligi", listOf(
        ex("Yengil yurish", "Yo‘lakcha", 1, "5 daqiqa", "Qulay tempda yuring.", "Tana qizisin, charchamang.", "Qizish"),
        ex("Yelka aylantirish", "Jihozsiz", 1, "10+10", "Yelkalarni sekin aylantiring.", "Og‘riqsiz bajaring.", "Qizish"),
        ex("Machine shoulder press", "Yelka press trenajyori", 3, "10", "Tutqichlarni yuqoriga itaring, nazorat bilan tushiring.", "Belni ortiqcha qayirmang."),
        ex("Lateral raise", "Yon yelka trenajyori", 3, "12", "Qo‘llarni yon tomonga ko‘taring va sekin tushiring.", "Yelkani ko‘tarmang."),
        ex("Reverse pec deck", "Orqa yelka trenajyori", 2, "12", "Qo‘llarni orqaga ochib, sekin qaytaring.", "Harakatni yelka bilan boshqaring."),
        ex("Cable lateral raise", "Pastki kabel", 2, "12", "Bir qo‘lni yon tomonga nazorat bilan ko‘taring.", "Yengil qarshilikdan boshlang."),
        ex("Face pull", "Arqonli kabel", 2, "12", "Arqonni yuz tomonga torting.", "Bo‘yin taranglashmasin."),
        ex("Yengil velosiped", "Velotrenajyor", 1, "5 daqiqa", "Mashg‘ulotdan keyin yengil pedal aylantiring.", "Sokin temp.", "Kardio")
    )),
    DayPlan(5, "Biceps", "Qo‘l bukuvchi mushaklar", listOf(
        ex("Yengil velosiped", "Velotrenajyor", 1, "5 daqiqa", "Yengil pedal aylantiring.", "Tana qizishi kifoya.", "Qizish"),
        ex("Bilak aylantirish", "Jihozsiz", 1, "10+10", "Bilaklarni aylantirib, tirsaklarni tayyorlang.", "Sekin bajaring.", "Qizish"),
        ex("Machine preacher curl", "Preacher curl trenajyori", 3, "10–12", "Qo‘llarni bukib, tutqichni ko‘taring va sekin tushiring.", "Yelka bilan yordam bermang."),
        ex("Cable biceps curl", "Pastki kabel", 3, "12", "Tirsaklarni yoningizda ushlab, tutqichni ko‘taring.", "Tanani tebratmang."),
        ex("Hammer curl", "Gantel", 2, "10", "Kaftlar bir-biriga qaragan holda buking.", "Yengil ganteldan boshlang."),
        ex("Seated row yengil", "O‘tirib tortish trenajyori", 2, "12", "Orqa mushaklarini yengil ishlating.", "Texnikani saqlang."),
        ex("Yo‘lakchada yurish", "Yo‘lakcha", 1, "5–8 daqiqa", "Qulay tempda yuring.", "Nafasni tiklang.", "Kardio")
    )),
    DayPlan(6, "Triceps", "Qo‘l yozuvchi mushaklar", listOf(
        ex("Yengil yurish", "Yo‘lakcha", 1, "5 daqiqa", "Yengil yurish bilan qizining.", "Qulay temp.", "Qizish"),
        ex("Tirsak mobilizatsiyasi", "Jihozsiz", 1, "2 daqiqa", "Tirsak va bilaklarni sekin harakatlantiring.", "Keskin bukmang.", "Qizish"),
        ex("Cable pushdown", "Kabel + arqon", 3, "12", "Tirsaklarni yoningizda ushlab, pastga bosing.", "Yelkani qimirlatmang."),
        ex("Overhead cable extension", "Yuqori kabel", 2, "10", "Tutqichni bosh ortidan yuqoriga yozing.", "Belni qayirmang."),
        ex("Triceps machine", "Triceps trenajyori", 2, "12", "Tutqichlarni pastga itaring.", "Tirsakni nazorat qiling."),
        ex("Chest press yengil", "Ko‘krak pressi", 2, "10", "Juda yengil qarshilikda press harakatini bajaring.", "Charchoq bo‘lsa tashlab keting."),
        ex("Velotrenajyor", "Velotrenajyor", 1, "5–8 daqiqa", "Yengil tempda pedal aylantiring.", "Sovush.", "Kardio")
    )),
    DayPlan(7, "Orqa", "Orqa mushaklari — ikkinchi mashg‘ulot", listOf(
        ex("Yengil yurish", "Yo‘lakcha", 1, "5 daqiqa", "Tana qizishi uchun yuring.", "Oson temp.", "Qizish"),
        ex("Lat pulldown", "Yuqoridan tortish", 3, "10", "Tutqichni ko‘krak tomonga torting.", "Siltamang."),
        ex("Seated cable row", "O‘tirib tortish", 3, "12", "Tutqichni qorin tomonga torting.", "Belni tik tuting."),
        ex("Assisted pull-up", "Yordamchi turnik trenajyori", 2, "8–10", "Yordam platformasi bilan nazoratli tortiling.", "Murabbiydan sozlashni so‘rang."),
        ex("Reverse pec deck", "Orqa yelka trenajyori", 2, "12", "Qo‘llarni orqaga oching.", "Yengil vazn."),
        ex("Back extension yengil", "Bel trenajyori", 2, "10", "Gavdani neytral holatda nazorat bilan ko‘taring.", "Orqani ortiqcha qayirmang."),
        ex("Yengil yurish", "Yo‘lakcha", 1, "5 daqiqa", "Mashg‘ulotni yengil yurish bilan tugating.", "Sokin temp.", "Kardio")
    )),
    DayPlan(8, "Ko‘krak", "Ko‘krak — ikkinchi mashg‘ulot", listOf(
        ex("Velotrenajyor", "Velotrenajyor", 1, "5 daqiqa", "Yengil pedal aylantiring.", "Qizish.", "Qizish"),
        ex("Machine chest press", "Ko‘krak pressi", 3, "10–12", "Tutqichlarni oldinga itaring.", "Nazorat bilan bajaring."),
        ex("Incline press", "Qiya ko‘krak pressi", 2, "10", "Qiya burchakda press qiling.", "Yelkani quloqqa ko‘tarmang."),
        ex("Pec deck fly", "Butterfly", 3, "12", "Qo‘llarni oldinda yaqinlashtiring.", "Harakat silliq bo‘lsin."),
        ex("Cable fly", "Krossover", 2, "12", "Tutqichlarni ko‘krak oldida birlashtiring.", "Tirsakni yumshoq buking."),
        ex("Seated shoulder press yengil", "Yelka pressi", 2, "10", "Yengil qarshilikda bajaring.", "Og‘riq bo‘lsa bajarmang."),
        ex("Yo‘lakcha", "Yo‘lakcha", 1, "5–8 daqiqa", "Yengil yurib sovushing.", "Nafasni tekislang.", "Kardio")
    )),
    DayPlan(9, "Oyoq", "Oyoq — ikkinchi mashg‘ulot", listOf(
        ex("Yo‘lakcha", "Yo‘lakcha", 1, "5 daqiqa", "Qulay tempda yuring.", "Qizish.", "Qizish"),
        ex("Leg press", "Leg press", 3, "10", "Platformani nazorat bilan itaring.", "Tizzani qulflamang."),
        ex("Seated leg curl", "Oyoq bukish", 3, "12", "Tovonni orqaga torting.", "Silliq bajaring."),
        ex("Leg extension", "Oyoq yozish", 2, "12", "Tizzani sekin yozing.", "Siltamang."),
        ex("Hip adductor", "Son ichki mushak trenajyori", 2, "12", "Tizzalarni ichkariga yaqinlashtiring.", "Qulay amplituda."),
        ex("Calf raise", "Boldir trenajyori", 2, "12", "Tovonni ko‘tarib tushiring.", "Tayanchdan foydalaning."),
        ex("Velotrenajyor", "Velotrenajyor", 1, "5 daqiqa", "Yengil pedal aylantiring.", "Sovush.", "Kardio")
    )),
    DayPlan(10, "Yelka", "Yelka — ikkinchi mashg‘ulot", listOf(
        ex("Yengil yurish", "Yo‘lakcha", 1, "5 daqiqa", "Yengil yuring.", "Qizish.", "Qizish"),
        ex("Machine shoulder press", "Yelka pressi", 3, "10", "Tutqichlarni yuqoriga itaring.", "Belni neytral tuting."),
        ex("Lateral raise", "Yon yelka trenajyori", 3, "12", "Qo‘llarni yon tomonga ko‘taring.", "Yengil vazn."),
        ex("Reverse pec deck", "Orqa yelka trenajyori", 3, "12", "Qo‘llarni orqaga oching.", "Bo‘yin bo‘sh."),
        ex("Cable face pull", "Arqonli kabel", 2, "12", "Arqonni yuz tomonga torting.", "Tirsaklarni oching."),
        ex("Yengil velosiped", "Velotrenajyor", 1, "5–8 daqiqa", "Yengil pedal aylantiring.", "Sovush.", "Kardio")
    )),
    DayPlan(11, "Biceps + triceps", "Qo‘l mushaklari", listOf(
        ex("Velotrenajyor", "Velotrenajyor", 1, "5 daqiqa", "Yengil tempda pedal aylantiring.", "Qizish.", "Qizish"),
        ex("Cable biceps curl", "Pastki kabel", 3, "12", "Tutqichni bukib ko‘taring.", "Tirsakni yoningizda tuting."),
        ex("Preacher curl", "Preacher trenajyori", 2, "10", "Qo‘lni buking va sekin yozing.", "Siltamang."),
        ex("Hammer curl", "Gantel", 2, "10", "Kaftlar bir-biriga qaragan holda buking.", "Yengil qarshilik."),
        ex("Cable pushdown", "Kabel + arqon", 3, "12", "Tutqichni pastga bosing.", "Tirsakni qimirlatmang."),
        ex("Overhead extension", "Kabel", 2, "10", "Qo‘lni bosh ortidan yozing.", "Belni qayirmang."),
        ex("Yengil yurish", "Yo‘lakcha", 1, "5 daqiqa", "Yengil tempda yuring.", "Sovush.", "Kardio")
    )),
    DayPlan(12, "Core", "Qorin va gavda barqarorligi", listOf(
        ex("Yengil yurish", "Yo‘lakcha", 1, "5 daqiqa", "Tana qizishi uchun yuring.", "Oson temp.", "Qizish"),
        ex("Dead bug", "Mat", 2, "8 har tomon", "Qarama-qarshi qo‘l va oyoqni sekin uzating.", "Belni polga yaqin tuting."),
        ex("Bird dog", "Mat", 2, "8 har tomon", "Qarama-qarshi qo‘l va oyoqni uzating.", "Tosni qimirlatmang."),
        ex("Pallof press", "Kabel", 2, "10 har tomon", "Kabelni ko‘krakdan oldinga itaring.", "Tanani burmang."),
        ex("Abdominal crunch", "Qorin trenajyori", 2, "12", "Qorin mushaklari bilan gavdani buking.", "Bo‘yinni tortmang."),
        ex("Plank", "Mat", 2, "15–25 soniya", "Gavdani bir chiziqda ushlang.", "Nafasni ushlab qolmang."),
        ex("Yengil kardio", "Velotrenajyor", 1, "5–8 daqiqa", "Yengil tempda yakunlang.", "Sovush.", "Kardio")
    ))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GymTrackerApp() }
    }
}

private enum class Tab(val label: String, val icon: ImageVector) {
    HOME("Asosiy", Icons.Default.Home),
    PROGRESS("Jarayon", Icons.Default.Insights),
    TODAY("Bugungi mashq", Icons.Default.FitnessCenter),
    PROFILE("Profil", Icons.Default.Person)
}

@Composable
private fun GymTrackerApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("gym_tracker_v2", Context.MODE_PRIVATE) }
    var dark by remember { mutableStateOf(prefs.getBoolean("dark", true)) }
    var tab by remember { mutableStateOf(Tab.HOME) }
    var selectedDay by remember { mutableIntStateOf(1) }
    var sessionStarted by remember { mutableStateOf(prefs.getBoolean("session_started", false)) }
    var startTime by remember { mutableLongStateOf(prefs.getLong("start_time", 0L)) }
    var finishTime by remember { mutableLongStateOf(prefs.getLong("finish_time", 0L)) }
    var photoPath by remember { mutableStateOf(prefs.getString("finish_photo", "") ?: "") }
    var refresh by remember { mutableIntStateOf(0) }

    val today = plan[selectedDay - 1]
    val doneCount = remember(refresh) { (1..12).count { prefs.getBoolean("done_$it", false) } }
    val totalMs = remember(refresh) { (1..12).sumOf { prefs.getLong("duration_$it", 0L) } }
    val todayMs = if (sessionStarted && startTime > 0) {
        System.currentTimeMillis() - startTime
    } else {
        prefs.getLong("duration_$selectedDay", 0L)
    }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val file = File(context.filesDir, "finish_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            photoPath = file.absolutePath
            prefs.edit().putString("finish_photo", photoPath).apply()
            refresh++
        }
    }

    val colors = if (dark) {
        darkColorScheme(
            primary = Color(0xFF7DE7F5),
            secondary = Color(0xFFB8A1FF),
            background = Color(0xFF080E20),
            surface = Color(0xFF18213A),
            onBackground = Color(0xFFF4F6FF),
            onSurface = Color(0xFFF4F6FF)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF315FEA),
            secondary = Color(0xFF7C4DFF),
            background = Color(0xFFF1F5FF),
            surface = Color(0xFFFFFFFF),
            onBackground = Color(0xFF10182D),
            onSurface = Color(0xFF10182D)
        )
    }

    MaterialTheme(colorScheme = colors) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)) {
                    Tab.entries.forEach { item ->
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (tab) {
                    Tab.HOME -> HomeScreen(
                        doneCount = doneCount,
                        onDay = { selectedDay = it; tab = Tab.TODAY },
                        dark = dark,
                        onTheme = { dark = !dark; prefs.edit().putBoolean("dark", dark).apply() }
                    )
                    Tab.PROGRESS -> ProgressScreen(doneCount, totalMs, todayMs, sessionStarted, startTime, finishTime)
                    Tab.TODAY -> TodayScreen(
                        day = today,
                        selectedDay = selectedDay,
                        prefs = prefs,
                        started = sessionStarted,
                        startTime = startTime,
                        finishTime = finishTime,
                        onStart = {
                            if (!sessionStarted) {
                                startTime = System.currentTimeMillis()
                                sessionStarted = true
                                prefs.edit()
                                    .putBoolean("session_started", true)
                                    .putLong("start_time", startTime)
                                    .apply()
                            }
                        },
                        onFinish = {
                            val end = System.currentTimeMillis()
                            finishTime = end
                            val duration = if (startTime > 0) end - startTime else 0L
                            prefs.edit()
                                .putBoolean("session_started", false)
                                .putLong("finish_time", end)
                                .putLong("duration_$selectedDay", duration)
                                .putBoolean("done_$selectedDay", true)
                                .apply()
                            sessionStarted = false
                            refresh++
                            camera.launch(null)
                        },
                        onPhoto = { camera.launch(null) },
                        photoPath = photoPath,
                        refresh = refresh
                    )
                    Tab.PROFILE -> ProfileScreen(prefs, dark, onTheme = {
                        dark = it
                        prefs.edit().putBoolean("dark", it).apply()
                    })
                }
            }
        }
    }
}

@Composable
private fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

@Composable
private fun HomeScreen(doneCount: Int, onDay: (Int) -> Unit, dark: Boolean, onTheme: () -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth().padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("GYM TRACKER", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    Text("Bugun o‘zingga sarmoya qil.", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text("12 mashg‘ulotlik dastur", color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f))
                }
                IconButton(onClick = onTheme) {
                    Icon(if (dark) Icons.Default.LightMode else Icons.Default.DarkMode, "Mavzuni almashtirish")
                }
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Umumiy natija", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(10.dp))
                Text("$doneCount / 12", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                LinearProgressIndicator(progress = { doneCount / 12f }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                Text("Mashg‘ulotlar bajarilishi", color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f), fontSize = 12.sp)
            }
        }
        item { Text("12 kunlik reja", fontWeight = FontWeight.Bold, fontSize = 19.sp) }
        items(plan) { p ->
            Card(
                onClick = { onDay(p.day) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = .15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(p.day.toString().padStart(2, '0'), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${p.title} · ${p.exercises.size} mashq", fontWeight = FontWeight.Bold)
                        Text(p.focus, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .62f))
                    }
                    Icon(Icons.Default.ChevronRight, null)
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun ProgressScreen(done: Int, totalMs: Long, todayMs: Long, started: Boolean, start: Long, finish: Long) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("Jarayon", fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("Mashg‘ulotlaring vaqt bo‘yicha statistikasi", color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f))
        }
        item { StatCard("Umumiy mashg‘ulot vaqti", formatDuration(totalMs), Icons.Default.Timer) }
        item {
            StatCard(
                "Bugungi mashg‘ulot vaqti",
                if (started && start > 0) formatDuration(System.currentTimeMillis() - start) else formatDuration(todayMs),
                Icons.Default.Today
            )
        }
        item { StatCard("Bajarilgan mashg‘ulotlar", "$done / 12", Icons.Default.CheckCircle) }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Oxirgi mashg‘ulot vaqtlari", fontWeight = FontWeight.Bold)
                Text("Boshlanish: ${if (start > 0) dateTime(start) else "Hali boshlanmagan"}")
                Text("Tugash: ${if (finish > 0) dateTime(finish) else "Hali yakunlanmagan"}")
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, icon: ImageVector) {
    GlassCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f), fontSize = 13.sp)
                Text(value, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun TodayScreen(
    day: DayPlan,
    selectedDay: Int,
    prefs: android.content.SharedPreferences,
    started: Boolean,
    startTime: Long,
    finishTime: Long,
    onStart: () -> Unit,
    onFinish: () -> Unit,
    onPhoto: () -> Unit,
    photoPath: String,
    refresh: Int
) {
    var expanded by remember(selectedDay) { mutableIntStateOf(-1) }
    var beforeWeights by remember(selectedDay, refresh) {
        mutableStateOf((day.exercises.indices).associateWith { prefs.getString("before_${selectedDay}_$it", "") ?: "" })
    }
    var afterWeights by remember(selectedDay, refresh) {
        mutableStateOf((day.exercises.indices).associateWith { prefs.getString("after_${selectedDay}_$it", "") ?: "" })
    }
    val groups = day.exercises.groupBy { it.group }

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Bugungi mashq", fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("Kun $selectedDay · ${day.title}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Text(day.focus, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("Boshlanish: ${if (startTime > 0) dateTime(startTime) else "Hali boshlanmagan"}", fontSize = 12.sp)
                Text("Tugash: ${if (finishTime > 0) dateTime(finishTime) else "Hali yakunlanmagan"}", fontSize = 12.sp)
                Button(onClick = onStart, enabled = !started, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.PlayArrow, null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (started) "Mashg‘ulot davom etmoqda" else "Mashg‘ulotni boshlash")
                }
                Button(
                    onClick = onFinish,
                    enabled = started,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(Icons.Default.Flag, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Mashg‘ulotni tugatish va suratga olish")
                }
                if (photoPath.isNotBlank() && File(photoPath).exists()) {
                    val imageBitmap = remember(photoPath, refresh) {
                        BitmapFactory.decodeFile(photoPath)?.asImageBitmap()
                    }
                    if (imageBitmap != null) {
                        Text("Saqlangan yakuniy surat", fontWeight = FontWeight.Bold)
                        Image(
                            bitmap = imageBitmap,
                            contentDescription = "Mashg‘ulotdan keyingi surat",
                            modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(16.dp))
                        )
                    }
                } else {
                    OutlinedButton(onClick = onPhoto, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.PhotoCamera, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Kamera orqali suratga olish")
                    }
                }
            }
        }
        groups.forEach { (group, exercises) ->
            item { Text(group, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) }
            exercises.forEach { exercise ->
                val index = day.exercises.indexOf(exercise)
                item {
                    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("${index + 1}. ${exercise.name}", fontWeight = FontWeight.Bold)
                                    Text("${exercise.sets} set · ${exercise.reps}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { expanded = if (expanded == index) -1 else index }) {
                                    Icon(if (expanded == index) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = beforeWeights[index] ?: "",
                                    onValueChange = {
                                        beforeWeights = beforeWeights.toMutableMap().also { map -> map[index] = it }
                                        prefs.edit().putString("before_${selectedDay}_$index", it).apply()
                                    },
                                    label = { Text("Oldingi (kg)") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = afterWeights[index] ?: "",
                                    onValueChange = {
                                        afterWeights = afterWeights.toMutableMap().also { map -> map[index] = it }
                                        prefs.edit().putString("after_${selectedDay}_$index", it).apply()
                                    },
                                    label = { Text("Keyingi (kg)") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                            }
                            if (expanded == index) {
                                Box(
                                    Modifier.fillMaxWidth().height(112.dp).clip(RoundedCornerShape(14.dp))
                                        .background(Brush.linearGradient(listOf(Color(0xFF123B67), Color(0xFF563B8D), Color(0xFF147E91)))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.FitnessCenter, null, tint = Color.White, modifier = Modifier.size(34.dp))
                                        Text("Mashq harakati: ${exercise.name}", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text("Trenajyor: ${exercise.machine}", fontWeight = FontWeight.SemiBold)
                                Text("Bajarish tavsifi: ${exercise.description}")
                                Text("Texnika eslatmasi: ${exercise.formTip}", color = MaterialTheme.colorScheme.primary)
                                Text(
                                    "Vaznni faqat texnikani buzmasdan boshqara oladigan darajada tanlang. Og‘riq bo‘lsa to‘xtang.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f)
                                )
                            }
                        }
                    }
                }
            }
        }
        item { Text("Mashq soni: ${day.exercises.size}", fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun ProfileScreen(prefs: android.content.SharedPreferences, dark: Boolean, onTheme: (Boolean) -> Unit) {
    var name by remember { mutableStateOf(prefs.getString("profile_name", "") ?: "") }
    var age by remember { mutableStateOf(prefs.getString("profile_age", "") ?: "") }
    var height by remember { mutableStateOf(prefs.getString("profile_height", "") ?: "") }
    var weight by remember { mutableStateOf(prefs.getString("profile_weight", "") ?: "") }
    var saved by remember { mutableStateOf(false) }

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Profil", fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("Ma’lumotlaringni qurilmangda saqla.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f))
        }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                OutlinedTextField(name, { name = it }, label = { Text("Ism") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(age, { age = it }, label = { Text("Yosh") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(height, { height = it }, label = { Text("Bo‘y (cm)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(weight, { weight = it }, label = { Text("Vazn (kg)") }, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    prefs.edit()
                        .putString("profile_name", name)
                        .putString("profile_age", age)
                        .putString("profile_height", height)
                        .putString("profile_weight", weight)
                        .apply()
                    saved = true
                }, modifier = Modifier.fillMaxWidth()) { Text("Profilni saqlash") }
                if (saved) Text("Ma’lumotlar saqlandi", color = MaterialTheme.colorScheme.primary)
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Ko‘rinish", fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Kunduzgi / kechki mavzu", Modifier.weight(1f))
                    Switch(checked = dark, onCheckedChange = onTheme)
                }
            }
        }
        item {
            Text(
                "Maxfiylik: profil, qaydlar va suratlar hozircha faqat shu qurilmada saqlanadi. Ilovani o‘chirishdan oldin kerakli rasmlarni zaxiralang.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f)
            )
        }
    }
}

private fun dateTime(time: Long): String =
    SimpleDateFormat("dd.MM.yyyy · HH:mm", Locale.getDefault()).format(Date(time))

private fun formatDuration(ms: Long): String {
    val totalSeconds = (ms.coerceAtLeast(0L) / 1000L)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) "${hours} soat ${minutes} daqiqa" else "$minutes daqiqa $seconds soniya"
}
