// ملاحظة: السطر الأول لازم يكون اسم الـ package بتاع مشروعك بالظبط.
// لو اسم مشروعك مختلف، غيّر السطر ده بس، أو سيب السطر الأصلي اللي كان في ملفك واحذف السطر ده.
package com.example.islamicapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                // اتجاه الشاشة من اليمين لليسار
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    IslamicApp()
                }
            }
        }
    }
}

// ---------------------------------------------------------------
// الشاشة الرئيسية + شريط التنقل
// ---------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IslamicApp() {
    var tab by rememberSaveable { mutableStateOf(0) }
    val titles = listOf("المسبحة", "الأذكار", "المواقيت")
    val icons: List<ImageVector> = listOf(Icons.Default.Favorite, Icons.Default.Star, Icons.Default.Home)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("تطبيقي الإسلامي") })
        },
        bottomBar = {
            NavigationBar {
                titles.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = { Icon(icons[index], contentDescription = title) },
                        label = { Text(title) }
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when (tab) {
                0 -> TasbihScreen()
                1 -> AdhkarScreen()
                else -> PrayerScreen()
            }
        }
    }
}

// ---------------------------------------------------------------
// 1) المسبحة الإلكترونية
// ---------------------------------------------------------------
@Composable
fun TasbihScreen() {
    val target = 33
    var count by rememberSaveable { mutableStateOf(0) }
    var rounds by rememberSaveable { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "عدد الدورات: $rounds", fontSize = 18.sp)
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "$count / $target", fontSize = 64.sp)
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = {
                count += 1
                if (count >= target) {
                    count = 0
                    rounds += 1
                }
            },
            modifier = Modifier.size(180.dp)
        ) {
            Text(text = "سبّح", fontSize = 28.sp)
        }
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedButton(
            onClick = {
                count = 0
                rounds = 0
            }
        ) {
            Text("إعادة ضبط")
        }
    }
}

// ---------------------------------------------------------------
// 2) الأذكار (عبارات ذكر قصيرة ومعروفة)
// ---------------------------------------------------------------
val adhkarList = listOf(
    "سبحان الله وبحمده، سبحان الله العظيم",
    "لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير",
    "أستغفر الله العظيم وأتوب إليه",
    "لا حول ولا قوة إلا بالله",
    "سبحان الله، والحمد لله، ولا إله إلا الله، والله أكبر",
    "اللهم صلّ وسلّم على نبينا محمد"
)

@Composable
fun AdhkarScreen() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(adhkarList) { dhikr ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = dhikr,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                )
            }
        }
    }
}

// ---------------------------------------------------------------
// 3) مواقيت الصلاة (من Aladhan API)
// ---------------------------------------------------------------
data class City(val arabicName: String, val city: String, val country: String)

data class PrayerData(val hijriDate: String, val times: List<Pair<String, String>>)

val cities = listOf(
    City("القاهرة", "Cairo", "Egypt"),
    City("الإسكندرية", "Alexandria", "Egypt"),
    City("الزقازيق", "Zagazig", "Egypt"),
    City("أسوان", "Aswan", "Egypt"),
    City("مكة", "Makkah", "Saudi Arabia"),
    City("المدينة", "Madinah", "Saudi Arabia")
)

// دالة بتجيب المواقيت من الإنترنت (بتشتغل في الخلفية)
fun fetchPrayer(city: City): PrayerData? {
    return try {
        val c = URLEncoder.encode(city.city, "UTF-8")
        val co = URLEncoder.encode(city.country, "UTF-8")
        // method=5 هي طريقة الهيئة المصرية العامة للمساحة
        val url = URL("https://api.aladhan.com/v1/timingsByCity?city=$c&country=$co&method=5")
        val conn = url.openConnection() as HttpURLConnection
        conn.connectTimeout = 10000
        conn.readTimeout = 10000
        val text = conn.inputStream.bufferedReader().use { it.readText() }
        conn.disconnect()

        val data = JSONObject(text).getJSONObject("data")
        val timings = data.getJSONObject("timings")
        val hijri = data.getJSONObject("date").getJSONObject("hijri")
        val hijriText = hijri.getString("day") + " " +
                hijri.getJSONObject("month").getString("ar") + " " +
                hijri.getString("year") + " هـ"

        val names = listOf(
            "Fajr" to "الفجر",
            "Sunrise" to "الشروق",
            "Dhuhr" to "الظهر",
            "Asr" to "العصر",
            "Maghrib" to "المغرب",
            "Isha" to "العشاء"
        )
        val times = names.map { (key, arabic) ->
            arabic to timings.getString(key).substringBefore(" ")
        }
        PrayerData(hijriText, times)
    } catch (e: Exception) {
        null
    }
}

@Composable
fun PrayerScreen() {
    var selected by rememberSaveable { mutableStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var prayerData by remember { mutableStateOf<PrayerData?>(null) }

    LaunchedEffect(selected) {
        loading = true
        prayerData = withContext(Dispatchers.IO) { fetchPrayer(cities[selected]) }
        loading = false
    }

    val d = prayerData

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            cities.forEachIndexed { index, c ->
                if (index == selected) {
                    Button(onClick = { selected = index }) { Text(c.arabicName) }
                } else {
                    OutlinedButton(onClick = { selected = index }) { Text(c.arabicName) }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when {
            loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            d == null -> {
                Text(
                    text = "تعذر تحميل المواقيت، تأكد من اتصال الإنترنت ثم اختر المدينة مرة أخرى",
                    fontSize = 16.sp
                )
            }
            else -> {
                Text(text = "التاريخ الهجري: ${d.hijriDate}", fontSize = 18.sp)
                Spacer(modifier = Modifier.height(12.dp))
                d.times.forEach { (name, time) ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = name, fontSize = 20.sp)
                            Text(text = time, fontSize = 20.sp)
                        }
                    }
                }
            }
        }
    }
}
