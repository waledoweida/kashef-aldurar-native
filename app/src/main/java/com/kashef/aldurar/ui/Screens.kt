package com.kashef.aldurar.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kashef.aldurar.R
import com.kashef.aldurar.core.AppData
import com.kashef.aldurar.core.CITIES
import com.kashef.aldurar.core.LocationHelper
import com.kashef.aldurar.core.METHODS
import com.kashef.aldurar.core.PRAYER_KEYS
import com.kashef.aldurar.core.PRAYER_NAMES
import com.kashef.aldurar.core.SettingsStore
import com.kashef.aldurar.core.Surah
import com.kashef.aldurar.core.ZakatCalc
import com.kashef.aldurar.core.ZakatInput
import java.util.Calendar

@Composable
fun SplashScreen(onStart: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KashefHeaderBrush),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LogoMark(120.dp)
            Spacer(Modifier.height(20.dp))
            Text("كاشف الدرر", style = MaterialTheme.typography.displaySmall, color = Color.White)
            Spacer(Modifier.height(6.dp))
            Text(
                "أذكار .. طمأنينة .. وقرب من الله",
                style = MaterialTheme.typography.bodyMedium,
                color = KashefGoldLight
            )
            Spacer(Modifier.height(28.dp))
            GoldDivider()
            Spacer(Modifier.height(28.dp))
            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(containerColor = KashefGold, contentColor = KashefGreenDeep),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text("ابدأ الآن", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "مواقيت الصلاة • المصحف • الأذكار • الزكاة",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun PrayerScreen(store: SettingsStore, onBack: () -> Unit) {
    val context = LocalContext.current
    var refreshing by remember { mutableStateOf(false) }
    var gpsMessage by remember { mutableStateOf<String?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.values.any { it }) {
            refreshing = true
            LocationHelper.requestCurrent(context) { fix ->
                refreshing = false
                if (fix != null) {
                    val nearest = LocationHelper.nearestCity(fix.latitude, fix.longitude)
                    store.saveGpsFix(fix.latitude, fix.longitude, nearest.name)
                    gpsMessage = "تم تحديد موقعك: ${nearest.name}"
                } else {
                    gpsMessage = "مقدرتش أجيب الموقع، جرّب تاني أو اختار مدينة يدوي"
                }
            }
        } else {
            gpsMessage = "من غير صلاحية الموقع هيفضل التوقيت على المدينة المختارة يدوي"
        }
    }

    val calendar = Calendar.getInstance()
    val times = timesFor(store, calendar)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
        item { KashefTopBar(title = "مواقيت الصلاة", subtitle = store.activeCity.name, onBack = onBack) }
        item {
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
                AppCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(painterResource(R.drawable.ic_mosque))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (store.useGps && store.hasGpsFix) "التوقيت تلقائي بالموقع" else "التوقيت يدوي",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                if (store.useGps && store.hasGpsFix)
                                    "خط العرض ${"%.3f".format(store.gpsLat)} — خط الطول ${"%.3f".format(store.gpsLng)}"
                                else
                                    store.activeCity.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = store.useGps,
                            onCheckedChange = { on ->
                                if (on) {
                                    if (LocationHelper.hasPermission(context)) {
                                        store.enableGps()
                                        refreshing = true
                                        LocationHelper.requestCurrent(context) { fix ->
                                            refreshing = false
                                            if (fix != null) {
                                                val nearest = LocationHelper.nearestCity(fix.latitude, fix.longitude)
                                                store.saveGpsFix(fix.latitude, fix.longitude, nearest.name)
                                            }
                                        }
                                    } else {
                                        permissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                } else {
                                    store.disableGps()
                                }
                            }
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (LocationHelper.hasPermission(context)) {
                                refreshing = true
                                LocationHelper.requestCurrent(context) { fix ->
                                    refreshing = false
                                    if (fix != null) {
                                        val nearest = LocationHelper.nearestCity(fix.latitude, fix.longitude)
                                        store.saveGpsFix(fix.latitude, fix.longitude, nearest.name)
                                        gpsMessage = "تم تحديد موقعك: ${nearest.name}"
                                    } else {
                                        gpsMessage = "مقدرتش أجيب الموقع، جرّب تاني"
                                    }
                                }
                            } else {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = KashefGreen, contentColor = Color.White),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (refreshing) "بيحدد موقعك…" else "حدّد موقعي الآن")
                    }
                    gpsMessage?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item {
            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                SectionTitle("مواقيت اليوم")
                AppCard {
                    for (key in PRAYER_KEYS) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painterResource(
                                    when (key) {
                                        "fajr", "sunrise" -> R.drawable.ic_sun
                                        "dhuhr" -> R.drawable.ic_sun
                                        "asr" -> R.drawable.ic_sun
                                        "maghrib" -> R.drawable.ic_moon
                                        else -> R.drawable.ic_moon
                                    }
                                ),
                                contentDescription = null,
                                tint = KashefGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(PRAYER_NAMES[key] ?: key, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.weight(1f))
                            Text(
                                formatHour(times.hourOf(key)),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                SectionTitle("المدينة (يدوي)")
            }
        }
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CITIES) { city ->
                    FilterChip(
                        selected = !store.useGps && store.cityId == city.id,
                        onClick = {
                            store.disableGps()
                            store.setCity(city.id)
                        },
                        label = { Text(city.name, fontSize = 12.sp) }
                    )
                }
            }
        }
        item {
            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                SectionTitle("طريقة الحساب")
            }
        }
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(METHODS) { method ->
                    FilterChip(
                        selected = store.methodId == method.id,
                        onClick = { store.setMethod(method.id) },
                        label = { Text(method.name, fontSize = 12.sp) }
                    )
                }
            }
        }
        item {
            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                SectionTitle("خيارات")
                AppCard {
                    SettingRow("العصر على مذهب الحنفي", store.asrHanafi) { store.applyAsrHanafi(it) }
                    SettingRow("تنبيه الأذان", store.adhanEnabled) { store.applyAdhanEnabled(it) }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "الأذان بيتظبط على المواقيت المحسوبة على جهازك. جرّبه على موبايلك، لأن التنبيهات في الخلفية مش ممكن تتجرب من غير جهاز.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SettingRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun QuranScreen(store: SettingsStore, onBack: () -> Unit) {
    val context = LocalContext.current
    val surahs = remember { AppData.quran(context) }
    var query by remember { mutableStateOf("") }
    var opened by remember { mutableStateOf<Surah?>(null) }
    val current = opened
    if (current != null) {
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
            item { KashefTopBar(title = current.name, subtitle = "${current.count} آية — ${arabicType(current.type)}", onBack = { opened = null }) }
            itemsIndexed(current.ayahs) { index, ayah ->
                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                    AppCard {
                        Text(
                            ayah,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = AmiriFont,
                                fontSize = 22.sp,
                                lineHeight = 46.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "آية ${index + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = KashefGold
                        )
                    }
                }
            }
        }
        return
    }
    val filtered = remember(query) {
        if (query.isBlank()) surahs
        else surahs.filter { it.name.contains(query) || it.en.contains(query, ignoreCase = true) }
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item { KashefTopBar(title = "المصحف", subtitle = "114 سورة — الرسم العثماني", onBack = onBack) }
        item {
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("ابحث باسم السورة") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    singleLine = true
                )
            }
        }
        items(filtered) { surah ->
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 5.dp)) {
                AppCard(onClick = { opened = surah }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${surah.n}", style = MaterialTheme.typography.labelMedium, color = KashefGold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(surah.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${surah.count} آية — ${arabicType(surah.type)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SalawatScreen(store: SettingsStore, onBack: () -> Unit) {
    val context = LocalContext.current
    val formulas = remember { AppData.salawat(context) }
    val selected = formulas.firstOrNull { it.id == store.formulaId } ?: formulas.firstOrNull()
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
        item { KashefTopBar(title = "الصلاة على النبي", subtitle = "عدّادك محفوظ على جهازك", onBack = onBack) }
        item {
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(KashefHeaderBrush)
                        .padding(22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${store.totalSalawat}",
                            style = MaterialTheme.typography.displaySmall,
                            color = KashefGold
                        )
                        Text("إجمالي صلواتك", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.8f))
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = { store.addSalawat(1) },
                            colors = ButtonDefaults.buttonColors(containerColor = KashefGold, contentColor = KashefGreenDeep),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text("صلّ على النبي", fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "النهاردة ${store.todayCount()} — الهدف ${store.dailyGoal}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                    }
                }
                SectionTitle("الصيغة المختارة")
                AppCard {
                    Text(selected?.text ?: "", style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        selected?.source ?: "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SectionTitle("صيغ أخرى")
            }
        }
        items(formulas) { formula ->
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 5.dp)) {
                AppCard(onClick = { store.setFormula(formula.id) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (formula.id == store.formulaId) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = KashefGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            Text(formula.note, style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                if (formula.text.length > 120) formula.text.substring(0, 120) + "…" else formula.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ZakatScreen(onBack: () -> Unit) {
    var cash by remember { mutableStateOf("") }
    var trade by remember { mutableStateOf("") }
    var owed by remember { mutableStateOf("") }
    var debts by remember { mutableStateOf("") }
    var goldGrams by remember { mutableStateOf("") }
    var goldPrice by remember { mutableStateOf("") }
    var silverGrams by remember { mutableStateOf("") }
    var silverPrice by remember { mutableStateOf("") }
    val result = ZakatCalc.compute(
        ZakatInput(
            cash = toNumber(cash),
            trade = toNumber(trade),
            owed = toNumber(owed),
            debts = toNumber(debts),
            goldGrams = toNumber(goldGrams),
            goldPrice = toNumber(goldPrice),
            silverGrams = toNumber(silverGrams),
            silverPrice = toNumber(silverPrice)
        )
    )
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
        item { KashefTopBar(title = "حاسبة الزكاة", subtitle = "2.5% لو المال بلغ النصاب", onBack = onBack) }
        item {
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                AppCard {
                    MoneyField("نقد ومدخرات", cash) { cash = it }
                    MoneyField("بضاعة وأسهم", trade) { trade = it }
                    MoneyField("فلوس ليك عند الناس", owed) { owed = it }
                    MoneyField("ديون عليك", debts) { debts = it }
                }
                Spacer(Modifier.height(10.dp))
                AppCard {
                    MoneyField("جرامات الذهب", goldGrams) { goldGrams = it }
                    MoneyField("سعر جرام الذهب", goldPrice) { goldPrice = it }
                    MoneyField("جرامات الفضة", silverGrams) { silverGrams = it }
                    MoneyField("سعر جرام الفضة", silverPrice) { silverPrice = it }
                }
                Spacer(Modifier.height(10.dp))
                AppCard {
                    Text("إجمالي الأصول: ${money(result.assets)}", style = MaterialTheme.typography.bodyMedium)
                    Text("الصافي بعد الديون: ${money(result.net)}", style = MaterialTheme.typography.bodyMedium)
                    Text("النصاب: ${money(result.nisab)}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        if (result.reachedNisab) "الزكاة المستحقة: ${money(result.due)}" else "المال لم يبلغ النصاب",
                        style = MaterialTheme.typography.titleMedium,
                        color = KashefGold
                    )
                }
            }
        }
    }
}

@Composable
private fun MoneyField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        singleLine = true
    )
}

fun toNumber(text: String): Double {
    val cleaned = text.filter { it.isDigit() || it == '.' }
    return cleaned.toDoubleOrNull() ?: 0.0
}

fun money(value: Double): String {
    val rounded = Math.round(value * 100.0) / 100.0
    return "$rounded جنيه"
}

@Composable
fun MoreScreen(store: SettingsStore, onOpen: (String) -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
        item { KashefTopBar(title = "المزيد", subtitle = "الإعدادات والمصادر") }
        item {
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
                AppCard(onClick = { onOpen("prayer") }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(painterResource(R.drawable.ic_mosque))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("مواقيت الصلاة والإعدادات", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${store.activeCity.name} — ${store.method.name}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                AppCard(onClick = { onOpen("salawat") }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(painterResource(R.drawable.ic_star))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("الصلاة على النبي", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "الإجمالي ${store.totalSalawat}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                AppCard(onClick = { onOpen("zakat") }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(painterResource(R.drawable.ic_book))
                        Spacer(Modifier.width(12.dp))
                        Text("حاسبة الزكاة", style = MaterialTheme.typography.titleMedium)
                    }
                }
                SectionTitle("المظهر")
                AppCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("تلقائي" to 0, "فاتح" to 1, "داكن" to 2).forEach { (label, mode) ->
                            FilterChip(
                                selected = store.themeMode == mode,
                                onClick = { store.applyThemeMode(mode) },
                                label = { Text(label, fontSize = 12.sp) }
                            )
                        }
                    }
                }
                SectionTitle("عن التطبيق")
                AppCard {
                    Text("كاشف الدرر — الإصدار 1.1", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "تطبيق أندرويد أصلي (Kotlin + Compose). مواقيت الصلاة تُحسب داخل التطبيق بدون إنترنت، والتاريخ الهجري تحويل حسابي تقريبي.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(10.dp))
                AppCard {
                    Text("المصادر", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "القرآن: نص تنزيل العثماني عبر alquran.cloud\nالأذكار: حصن المسلم\nالأذان: تسجيل CC0 من ويكيميديا كومنز\nالخط: Cairo بترخيص OFL",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun LockScreen(message: String, imageUrl: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KashefHeaderBrush),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(28.dp)
        ) {
            LogoMark(96.dp)
            Spacer(Modifier.height(20.dp))
            Text(
                if (message.isBlank()) "التطبيق متوقف مؤقتًا" else message,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Text(
                if (imageUrl.isBlank()) "هيفتح تاني لما المالك يفعّله." else imageUrl,
                style = MaterialTheme.typography.labelSmall,
                color = KashefGoldLight,
                textAlign = TextAlign.Center
            )
        }
    }
}

fun arabicType(type: String): String =
    if (type.contains("Mecc", ignoreCase = true)) "مكية" else "مدنية"
