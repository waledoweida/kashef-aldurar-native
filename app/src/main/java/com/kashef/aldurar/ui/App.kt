package com.kashef.aldurar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kashef.aldurar.core.Hijri
import com.kashef.aldurar.core.PRAYER_KEYS
import com.kashef.aldurar.core.PRAYER_NAMES
import com.kashef.aldurar.core.PrayerCalc
import com.kashef.aldurar.core.PrayerTimes
import com.kashef.aldurar.core.SettingsStore
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun KashefApp(store: SettingsStore) {
    var route by remember { mutableStateOf("home") }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Surface(modifier = Modifier.fillMaxSize(), color = KashefCream) {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    when (route) {
                        "prayer" -> PrayerScreen(store) { route = "home" }
                        "quran" -> QuranScreen(store) { route = "home" }
                        "salawat" -> SalawatScreen(store) { route = "home" }
                        "azkar" -> AzkarScreen(store) { route = "home" }
                        "zakat" -> ZakatScreen { route = "home" }
                        "more" -> MoreScreen(store) { route = "home" }
                        else -> HomeScreen(store) { route = it }
                    }
                }
                BottomBar(route) { route = it }
            }
        }
    }
}

@Composable
fun KashefHeader(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(KashefGreen)
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Text(text = title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        if (subtitle.isNotEmpty()) {
            Text(text = subtitle, color = KashefGoldLight, fontSize = 13.sp)
        }
    }
}

@Composable
fun SectionCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) { content() }
    }
}

@Composable
fun Tile(title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = KashefInk)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = subtitle, fontSize = 12.sp, color = KashefInkSoft)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onClick) { Text("فتح") }
        }
    }
}

@Composable
fun BottomBar(current: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().background(KashefGreenLight).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BarItem("الرئيسية", current == "home") { onSelect("home") }
        BarItem("المصحف", current == "quran") { onSelect("quran") }
        BarItem("الأذكار", current == "azkar") { onSelect("azkar") }
        BarItem("المزيد", current == "more") { onSelect("more") }
    }
}

@Composable
private fun BarItem(label: String, active: Boolean, onClick: () -> Unit) {
    Text(
        text = label,
        color = if (active) KashefGoldLight else Color.White,
        fontSize = 14.sp,
        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
        modifier = Modifier.padding(horizontal = 8.dp).clickable { onClick() }
    )
}

fun timesFor(store: SettingsStore, cal: Calendar): PrayerTimes = PrayerCalc.times(
    store.city,
    cal.get(Calendar.YEAR),
    cal.get(Calendar.MONTH) + 1,
    cal.get(Calendar.DAY_OF_MONTH),
    store.method,
    store.asrHanafi
)

fun formatHour(hours: Double): String {
    val total = Math.round(hours * 60.0).toInt()
    var h = (total / 60) % 24
    val m = total % 60
    val suffix = if (h < 12) "ص" else "م"
    var h12 = h % 12
    if (h12 == 0) h12 = 12
    val mm = if (m < 10) "0$m" else "$m"
    return "$h12:$mm $suffix"
}

@Composable
fun HomeScreen(store: SettingsStore, onRoute: (String) -> Unit) {
    val cal = remember { Calendar.getInstance() }
    val times = remember(store.cityId, store.methodId, store.asrHanafi) { timesFor(store, cal) }
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            now = System.currentTimeMillis()
        }
    }
    val nextKey = nextPrayerKey(times, now)
    val nextAt = prayerMillis(times, nextKey, now)
    val remaining = ((nextAt - now) / 1000L).coerceAtLeast(0L)
    val hh = remaining / 3600
    val mm = (remaining % 3600) / 60
    val ss = remaining % 60

    KashefHeader(
        title = "كاشف الدرر",
        subtitle = Hijri.label(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
    )
    SectionCard {
        Text("الصلاة الجاية", fontSize = 12.sp, color = KashefInkSoft)
        Text(PRAYER_NAMES[nextKey] ?: "", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = KashefInk)
        Text(formatHour(times.hourOf(nextKey)), fontSize = 15.sp, color = KashefGold)
        Spacer(modifier = Modifier.height(6.dp))
        Text("فاضل $hh س $mm د $ss ث", fontSize = 13.sp, color = KashefInkSoft)
    }
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
        Column(modifier = Modifier.weight(1f)) {
            Tile("المواقيت والأذان", "مواقيت دقيقة بدون إنترنت") { onRoute("prayer") }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Tile("المصحف", "114 سورة بالرسم العثماني") { onRoute("quran") }
        }
    }
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
        Column(modifier = Modifier.weight(1f)) {
            Tile("الصلاة على النبي", "عدّاد ومليونية") { onRoute("salawat") }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Tile("الأذكار", "صباح ومساء ونوم") { onRoute("azkar") }
        }
    }
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
        Column(modifier = Modifier.weight(1f)) {
            Tile("حاسبة الزكاة", "زكاة المال والذهب") { onRoute("zakat") }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Tile("المزيد", "إعدادات ومصادر") { onRoute("more") }
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
}

fun nextPrayerKey(times: PrayerTimes, nowMillis: Long): String {
    val keys = listOf("fajr", "dhuhr", "asr", "maghrib", "isha")
    for (key in keys) {
        if (prayerMillis(times, key, nowMillis) > nowMillis) return key
    }
    return "fajr"
}

fun prayerMillis(times: PrayerTimes, key: String, nowMillis: Long): Long {
    val cal = Calendar.getInstance()
    cal.timeInMillis = nowMillis
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    val start = cal.timeInMillis
    var at = start + (times.hourOf(key) * 3600.0 * 1000.0).toLong()
    if (at < nowMillis - 24 * 3600 * 1000L) at += 24 * 3600 * 1000L
    if (at < nowMillis && key == "fajr") at += 24 * 3600 * 1000L
    return at
}

@Composable
fun PrayerScreen(store: SettingsStore, onBack: () -> Unit) {
    val cal = remember { Calendar.getInstance() }
    val times = remember(store.cityId, store.methodId, store.asrHanafi) { timesFor(store, cal) }
    KashefHeader(title = "المواقيت والأذان", subtitle = store.city.name)
    SectionCard {
        for (key in PRAYER_KEYS) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(PRAYER_NAMES[key] ?: key, fontSize = 16.sp, color = KashefInk)
                Text(formatHour(times.hourOf(key)), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = KashefGreen)
            }
        }
    }
    SectionCard {
        Text("المدينة", fontSize = 13.sp, color = KashefInkSoft)
        Text(store.city.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = {
            val index = com.kashef.aldurar.core.CITIES.indexOfFirst { it.id == store.cityId }
            val next = com.kashef.aldurar.core.CITIES[(index + 1) % com.kashef.aldurar.core.CITIES.size]
            store.setCity(next.id)
        }) { Text("تغيير المدينة") }
        Spacer(modifier = Modifier.height(10.dp))
        Text("طريقة الحساب", fontSize = 13.sp, color = KashefInkSoft)
        Text(store.method.name, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = {
            val index = com.kashef.aldurar.core.METHODS.indexOfFirst { it.id == store.methodId }
            val next = com.kashef.aldurar.core.METHODS[(index + 1) % com.kashef.aldurar.core.METHODS.size]
            store.setMethod(next.id)
        }) { Text("تغيير الطريقة") }
        Spacer(modifier = Modifier.height(10.dp))
        Text("مذهب العصر: " + if (store.asrHanafi) "حنفي" else "الجمهور", fontSize = 14.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Button(onClick = { store.applyAsrHanafi(!store.asrHanafi) }) { Text("تبديل مذهب العصر") }
    }
    SectionCard {
        Text("الأذان", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text("تشغيل الأذان وقت الصلاة", fontSize = 13.sp, color = KashefInkSoft)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { store.applyAdhanEnabled(!store.adhanEnabled) }) {
            Text(if (store.adhanEnabled) "الأذان مفعّل — اضغط للإيقاف" else "الأذان متوقف — اضغط للتشغيل")
        }
    }
    SectionCard {
        OutlinedButton(onClick = onBack) { Text("رجوع") }
    }
    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
fun LockScreen(message: String, imageUrl: String) {
    Column(
        modifier = Modifier.fillMaxSize().background(KashefGreen),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (message.isNotEmpty()) message else "التطبيق متوقف مؤقتًا",
            color = Color.White,
            fontSize = 18.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(24.dp)
        )
        if (imageUrl.isNotEmpty()) {
            Text(imageUrl, color = KashefGoldLight, fontSize = 11.sp, textAlign = TextAlign.Center)
        }
    }
}
