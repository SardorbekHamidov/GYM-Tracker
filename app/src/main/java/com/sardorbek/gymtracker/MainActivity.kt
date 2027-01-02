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
    val prefs = remember { context.getSharedPreferences("gym_tracker_v3", Context.MODE_PRIVATE) }
    var dark by remember { mutableStateOf(prefs.getBoolean("dark", true)) }
    var tab by remember { mutableStateOf(Tab.HOME) }
    var selectedDay by remember { mutableIntStateOf(1) }
    var sessionStarted by remember { mutableStateOf(prefs.getBoolean("session_started", false)) }
    var startTime by remember { mutableLongStateOf(prefs.getLong("start_time", 0L)) }
    var finishTime by remember { mutableLongStateOf(prefs.getLong("finish_time", 0L)) }
    var photoPath by remember { mutableStateOf(prefs.getString("finish_photo", "") ?: "") }
    var refresh by remember { mutableIntStateOf(0) }

    val doneCount = remember(refresh) { (1..12).count { prefs.getBoolean("done_$it", false) } }
    val totalMs = remember(refresh) { (1..12).sumOf { prefs.getLong("duration_$it", 0L) } }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(sessionStarted) {
        while (sessionStarted) {
            now = System.currentTimeMillis()
            kotlinx.coroutines.delay(1000)
        }
    }
    val todayMs = if (sessionStarted && startTime > 0) now - startTime else prefs.getLong("duration_$selectedDay", 0L)

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val file = File(context.filesDir, "finish_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 92, it) }
            photoPath = file.absolutePath
            prefs.edit().putString("finish_photo", photoPath).apply()
            refresh++
        }
    }

    val colors = if (dark) {
        darkColorScheme(
            primary = Color(0xFF8BE9F5), secondary = Color(0xFFC4A7FF),
            background = Color(0xFF080D1B), surface = Color(0xFF17213A),
            surfaceVariant = Color(0xFF25314D), onBackground = Color(0xFFF5F7FF),
            onSurface = Color(0xFFF5F7FF), onSurfaceVariant = Color(0xFFD0D8EA),
            onPrimary = Color(0xFF07111D), outline = Color(0xFF8290AE)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF244FC4), secondary = Color(0xFF6842B8),
            background = Color(0xFFF1F5FC), surface = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFFE5ECF8), onBackground = Color(0xFF10182B),
            onSurface = Color(0xFF10182B), onSurfaceVariant = Color(0xFF35415A),
            onPrimary = Color.White, outline = Color(0xFF7D8BA5)
        )
    }

    MaterialTheme(colorScheme = colors) {
        Box(Modifier.fillMaxSize().background(
            Brush.linearGradient(
                if (dark) listOf(Color(0xFF080D1B), Color(0xFF172342), Color(0xFF21183A))
                else listOf(Color(0xFFEAF1FF), Color(0xFFF7F8FF), Color(0xFFE9E4FA))
            )
        )) {
            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        tonalElevation = 0.dp
                    ) {
                        Tab.entries.forEach { item ->
                            NavigationBarItem(
                                selected = tab == item,
                                onClick = { tab = item },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label, fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = .15f)
                                )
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
                            day = plan[selectedDay - 1],
                            selectedDay = selectedDay,
                            prefs = prefs,
                            started = sessionStarted,
                            startTime = startTime,
                            finishTime = finishTime,
                            onStart = { before ->
                                if (!sessionStarted) {
                                    startTime = System.currentTimeMillis()
                                    finishTime = 0L
                                    sessionStarted = true
                                    prefs.edit().putBoolean("session_started", true)
                                        .putLong("start_time", startTime)
                                        .putLong("finish_time", 0L)
                                        .putString("body_before_$selectedDay", before)
                                        .putString("body_after_$selectedDay", "")
                                        .apply()
                                }
                            },
                            onFinish = { after ->
                                val end = System.currentTimeMillis()
                                finishTime = end
                                val duration = if (startTime > 0) (end - startTime).coerceAtLeast(0L) else 0L
                                prefs.edit().putBoolean("session_started", false)
                                    .putLong("finish_time", end)
                                    .putLong("duration_$selectedDay", duration)
                                    .putBoolean("done_$selectedDay", true)
                                    .putString("body_after_$selectedDay", after)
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
}

@Composable
private fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(26.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = .10f)
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = .78f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp), content = content)
    }
}

@Composable
private fun HomeScreen(doneCount: Int, onDay: (Int) -> Unit, dark: Boolean, onTheme: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("GYM TRACKER", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    Text("Bugun o‘zingga sarmoya qil.", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text("12 mashg‘ulotlik dastur", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onTheme) {
                    Icon(if (dark) Icons.Default.LightMode else Icons.Default.DarkMode, "Mavzuni almashtirish")
                }
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Umumiy natija", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("$doneCount / 12", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                LinearProgressIndicator(
                    progress = { doneCount / 12f.coerceAtLeast(1f) },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = .10f)
                )
                Text("Mashg‘ulotlar bajarilishi", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
        }
        item { Text("12 kunlik reja", fontWeight = FontWeight.Bold, fontSize = 19.sp) }
        items(plan) { p ->
            Card(
                onClick = { onDay(p.day) },
                shape = RoundedCornerShape(22.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = .08f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = .82f))
            ) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = .15f)),
                        contentAlignment = Alignment.Center
                    ) { Text(p.day.toString().padStart(2, '0'), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${p.title} · ${p.exercises.size} mashq", fontWeight = FontWeight.Bold)
                        Text(p.focus, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            Text("Mashg‘ulotlaring vaqt bo‘yicha statistikasi", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item { StatCard("Umumiy mashg‘ulot vaqti", formatDuration(totalMs), Icons.Default.Timer) }
        item { StatCard("Bugungi mashg‘ulot vaqti", formatDuration(todayMs), Icons.Default.Today) }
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
                Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                Text(value, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun imageFileFor(exerciseName: String): String? {
    val n = exerciseName.lowercase(Locale.ROOT)
    return when {
        "lat pulldown" in n -> "01_Lat_Pulldown.png"
        "seated cable row" in n -> "02_Seated_Cable_Row.png"
        "reverse pec deck" in n -> "03_Reverse_Pec_Deck.png"
        "chest press" in n -> "04_Chest_Press.png"
        "pec deck" in n || "butterfly" in n -> "05_Pec_Deck.png"
        "incline" in n -> "06_Incline_Chest_Press.png"
        "leg press" in n -> "07_Leg_Press.png"
        "leg curl" in n || "leg bukish" in n -> "08_Leg_Curl.png"
        "leg extension" in n || "oyoq yozish" in n -> "09_Leg_Extension.png"
        "calf raise" in n || "boldir" in n -> "10_Calf_Raise.png"
        "shoulder press" in n || "yelka press" in n -> "11_Shoulder_Press.png"
        "lateral raise" in n -> "12_Lateral_Raise.png"
        "cable biceps curl" in n || "cable curl" in n -> "15_Cable_Curl.png"
        "preacher curl" in n || "biceps curl" in n -> "14_Biceps_Curl_Machine.png"
        "pushdown" in n -> "16_Triceps_Pushdown.png"
        "triceps" in n || "extension" in n -> "17_Triceps_Extension_Machine.png"
        "abdominal" in n || "crunch" in n -> "18_Abdominal_Crunch_Machine.png"
        "plank" in n || "dead bug" in n || "bird dog" in n || "pallof" in n -> "19_Core_Plank.png"
        "yo‘lak" in n || "yurish" in n || "treadmill" in n -> "20_Treadmill.png"
        "velosiped" in n || "velotrenajyor" in n || "bike" in n -> "21_Stationary_Bike.png"
        else -> null
    }
}

@Composable
private fun ExerciseAssetImage(fileName: String?, modifier: Modifier = Modifier) {
    if (fileName == null) return
    val context = LocalContext.current
    val bitmap = remember(fileName) {
        runCatching {
            context.assets.open("GYM_Tracker_Mashqlar_Rasmlari/$fileName").use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
        }.getOrNull()
    }
    if (bitmap != null) {
        Image(bitmap = bitmap, contentDescription = fileName.substringBeforeLast('.').replace('_', ' '),
            modifier = modifier.clip(RoundedCornerShape(16.dp)))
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
    onStart: (String) -> Unit,
    onFinish: (String) -> Unit,
    onPhoto: () -> Unit,
    photoPath: String,
    refresh: Int
) {
    var expanded by remember(selectedDay) { mutableIntStateOf(-1) }
    var bodyBefore by remember(selectedDay, refresh) { mutableStateOf(prefs.getString("body_before_$selectedDay", "") ?: "") }
    var bodyAfter by remember(selectedDay, refresh) { mutableStateOf(prefs.getString("body_after_$selectedDay", "") ?: "") }
    var afterInput by remember(selectedDay, refresh) { mutableStateOf(bodyAfter) }
    var activeExercise by remember(selectedDay) { mutableIntStateOf(-1) }
    var exerciseStart by remember(selectedDay) { mutableLongStateOf(0L) }
    var exerciseElapsed by remember(selectedDay) { mutableLongStateOf(0L) }
    var restSeconds by remember(selectedDay) { mutableIntStateOf(0) }
    var completedSets by remember(selectedDay) { mutableStateOf(mutableMapOf<Int, Int>()) }
    var clock by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(activeExercise, restSeconds) {
        while (activeExercise >= 0 || restSeconds > 0) {
            clock = System.currentTimeMillis()
            kotlinx.coroutines.delay(1000)
            if (restSeconds > 0) restSeconds -= 1
        }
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
                OutlinedTextField(
                    value = bodyBefore,
                    onValueChange = { bodyBefore = it },
                    label = { Text("Mashg‘ulotdan oldingi vazn (kg)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                if (!started) {
                    Button(onClick = { onStart(bodyBefore.trim()) }, enabled = bodyBefore.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(6.dp)); Text("Mashg‘ulotni boshlash")
                    }
                } else {
                    Text("Mashg‘ulot davom etmoqda", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("Boshlangan: ${if (startTime > 0) dateTime(startTime) else "—"}")
                    OutlinedTextField(
                        value = afterInput,
                        onValueChange = { afterInput = it },
                        label = { Text("Mashg‘ulotdan keyingi vazn (kg)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Button(
                        onClick = { onFinish(afterInput.trim()) },
                        enabled = afterInput.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Flag, null); Spacer(Modifier.width(6.dp)); Text("Mashg‘ulotni tugatish")
                    }
                }
                if (finishTime > 0) {
                    Text("Tugash: ${dateTime(finishTime)}")
                    val before = bodyBefore.toDoubleOrNull()
                    val after = afterInput.toDoubleOrNull()
                    if (before != null && after != null) {
                        val diff = after - before
                        Text(
                            "O‘lchovlar farqi: ${if (diff > 0) "+" else ""}${"%.2f".format(Locale.getDefault(), diff)} kg",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Bu qisqa muddatli o‘lchov farqi; u yog‘ miqdori o‘zgarishini anglatmaydi.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (photoPath.isNotBlank() && File(photoPath).exists()) {
                    val imageBitmap = remember(photoPath, refresh) { BitmapFactory.decodeFile(photoPath)?.asImageBitmap() }
                    if (imageBitmap != null) {
                        Text("Saqlangan yakuniy surat", fontWeight = FontWeight.Bold)
                        Image(imageBitmap, "Mashg‘ulotdan keyingi surat", Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(16.dp)))
                    }
                } else {
                    OutlinedButton(onClick = onPhoto, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.PhotoCamera, null); Spacer(Modifier.width(6.dp)); Text("Kamera orqali suratga olish")
                    }
                }
            }
        }
        groups.forEach { (group, exercises) ->
            item { Text(group, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) }
            exercises.forEach { exercise ->
                val index = day.exercises.indexOf(exercise)
                item {
                    GlassCard(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("${index + 1}. ${exercise.name}", fontWeight = FontWeight.Bold)
                                Text("${exercise.sets} set · ${exercise.reps}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { expanded = if (expanded == index) -1 else index }) {
                                Icon(if (expanded == index) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null)
                            }
                        }
                        if (expanded == index) {
                            ExerciseAssetImage(imageFileFor(exercise.name), Modifier.fillMaxWidth().height(190.dp))
                            Text("Trenajyor: ${exercise.machine}", fontWeight = FontWeight.SemiBold)
                            Text("Bajarish: ${exercise.description}")
                            Text("Texnika: ${exercise.formTip}", color = MaterialTheme.colorScheme.primary)
                            Text("Og‘riq yoki noqulaylik bo‘lsa mashqni to‘xtating; texnikani murabbiy bilan tekshiring.",
                                fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = .10f))
                            Text("Mashq sekundomeri", fontWeight = FontWeight.Bold)
                            Text(
                                formatDuration(if (activeExercise == index && exerciseStart > 0) clock - exerciseStart else exerciseElapsed),
                                fontSize = 23.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        activeExercise = index
                                        exerciseStart = System.currentTimeMillis()
                                    },
                                    enabled = started && activeExercise != index && restSeconds == 0
                                ) { Text("Boshlash") }
                                OutlinedButton(
                                    onClick = {
                                        if (activeExercise == index) {
                                            exerciseElapsed += (System.currentTimeMillis() - exerciseStart).coerceAtLeast(0L)
                                            activeExercise = -1
                                            exerciseStart = 0L
                                        }
                                    },
                                    enabled = activeExercise == index
                                ) { Text("Tugatish") }
                            }
                            Text("Bajarilgan set: ${completedSets[index] ?: 0} / ${exercise.sets}")
                            if (restSeconds > 0) {
                                Text("Dam olish: ${restSeconds / 60}:${(restSeconds % 60).toString().padStart(2, '0')}",
                                    color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            }
                            Button(
                                onClick = {
                                    val next = (completedSets[index] ?: 0) + 1
                                    completedSets = completedSets.toMutableMap().also { it[index] = next.coerceAtMost(exercise.sets) }
                                    restSeconds = 90
                                },
                                enabled = started && activeExercise != index && restSeconds == 0 && (completedSets[index] ?: 0) < exercise.sets
                            ) { Text("Setni tugatish · 90 soniya dam") }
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
            Text("Profil ma’lumotlari qurilmada saqlanadi.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                OutlinedTextField(name, { name = it }, label = { Text("Ism") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(age, { age = it }, label = { Text("Yosh") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(height, { height = it }, label = { Text("Bo‘y (cm)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(weight, { weight = it }, label = { Text("Vazn (kg)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Button(onClick = {
                    prefs.edit().putString("profile_name", name).putString("profile_age", age)
                        .putString("profile_height", height).putString("profile_weight", weight).apply()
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
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Google akkaunt", fontWeight = FontWeight.Bold)
                Text("Google orqali kirish Firebase loyihasi va google-services.json qo‘shilgach yoqiladi.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Hozircha profil ma’lumotlari qurilmada saqlanadi.", fontSize = 12.sp)
            }
        }
        item {
            Text("Maxfiylik: profil, qaydlar va suratlar hozircha faqat shu qurilmada saqlanadi.",
                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
