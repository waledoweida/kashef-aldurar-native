package com.kashef.aldurar.ui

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import com.kashef.aldurar.R
import com.kashef.aldurar.core.Hijri
import com.kashef.aldurar.core.LocationHelper
import com.kashef.aldurar.core.PRAYER_KEYS
import com.kashef.aldurar.core.PRAYER_NAMES
import com.kashef.aldurar.core.PrayerCalc
import com.kashef.aldurar.core.PrayerTimes
import com.kashef.aldurar.core.SettingsStore
import java.util.Calendar

fun formatHour(hour: Double): String {
    var hh = hour.toInt()
    var mm = Math.round((hour - hh) * 60).toInt()
    if (mm == 60) {
        mm = 0
        hh += 1
    }
    val suffix = if (hh < 12) "ص" else "م"
    var display = hh % 12
    if (display == 0) display = 12
    return "$display:${if (mm < 10) "0$mm" else "$mm"} $suffix"
}

fun timesFor(store: SettingsStore, calendar: Calendar = Calendar.getInstance()): PrayerTimes =
    PrayerCalc.times(
        store.activeCity,
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH) + 1,
        calendar.get(Calendar.DAY_OF_MONTH),
        store.method,
        store.asrHanafi
    )

fun nextPrayerKey(times: PrayerTimes, now: Calendar): String {
    val hour = now.get(Calendar.HOUR_OF_DAY) + now.get(Calendar.MINUTE) / 60.0
    for (key in PRAYER_KEYS) {
        if (times.hourOf(key) > hour) return key
    }
    return "fajr"
}

fun prayerMillis(hour: Double, now: Calendar): Long {
    val target = Calendar.getInstance()
    target.timeInMillis = now.timeInMillis
    target.set(Calendar.HOUR_OF_DAY, hour.toInt())
    target.set(Calendar.MINUTE, Math.round((hour - hour.toInt()) * 60).toInt())
    target.set(Calendar.SECOND, 0)
    if (target.timeInMillis <= now.timeInMillis) target.add(Calendar.DAY_OF_MONTH, 1)
    return target.timeInMillis
}

private fun pad2(value: Long): String = if (value < 10) "0$value" else "$value"

private data class HomeTile(val title: String, val subtitle: String, val route: String, val icon: Int)

private val homeTiles = listOf(
    HomeTile("أذكار الصباح", "ابدأ يومك بذكر الله", "azkar:morning", R.drawable.ic_sun),
    HomeTile("أذكار المساء", "راحة لقلبك", "azkar:morning", R.drawable.ic_moon),
    HomeTile("أذكار الصلاة", "من الأذان إلى ما بعد السلام", "azkar:prayer", R.drawable.ic_mosque),
    HomeTile("أذكار النوم", "قبل النوم وعند الاستيقاظ", "azkar:sleep", R.drawable.ic_moon),
    HomeTile("أدعية عامة", "دعاء الهم والسفر وغيرها", "azkar:duas", R.drawable.ic_book),
    HomeTile("المصحف", "114 سورة كاملة", "quran", R.drawable.ic_book)
)

@Composable
fun HomeScreen(store: SettingsStore, onOpen: (String) -> Unit) {
    val context = LocalContext.current
    var now by remember { mutableStateOf(Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Calendar.getInstance()
            kotlinx.coroutines.delay(1000)
        }
    }
    LaunchedEffect(store.useGps) {
        if (store.useGps && !store.hasGpsFix && LocationHelper.hasPermission(context)) {
            LocationHelper.requestCurrent(context) { fix ->
                if (fix != null) {
                    store.saveGpsFix(
                        fix.latitude,
                        fix.longitude,
                        LocationHelper.nearestCity(fix.latitude, fix.longitude).name
                    )
                }
            }
        }
    }

    val times = timesFor(store, now)
    val nextKey = nextPrayerKey(times, now)
    val remainSeconds = ((prayerMillis(times.hourOf(nextKey), now) - now.timeInMillis) / 1000).coerceAtLeast(0)
    val countdown = "${remainSeconds / 3600}:${pad2((remainSeconds % 3600) / 60)}:${pad2(remainSeconds % 60)}"
    val hijri = Hijri.label(now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1, now.get(Calendar.DAY_OF_MONTH))

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(KashefHeaderBrush)
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LogoMark(46.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("كاشف الدرر", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                        Text(hijri, style = MaterialTheme.typography.labelMedium, color = KashefGoldLight)
                    }
                    IconButton(onClick = { onOpen("prayer") }) {
                        Icon(Icons.Filled.Settings, contentDescription = "الإعدادات", tint = Color.White)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = KashefGreenDeep.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(KashefGold))
                            Spacer(Modifier.width(8.dp))
                            Text("الصلاة القادمة", style = MaterialTheme.typography.labelMedium, color = KashefGoldLight)
                            Spacer(Modifier.weight(1f))
                            Icon(
                                Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = KashefGoldLight,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                store.activeCity.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = KashefGoldLight
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                PRAYER_NAMES[nextKey] ?: nextKey,
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                formatHour(times.hourOf(nextKey)),
                                style = MaterialTheme.typography.titleMedium,
                                color = KashefGoldLight,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            Spacer(Modifier.weight(1f))
                            Text(
                                countdown,
                                style = MaterialTheme.typography.titleLarge,
                                color = KashefGold,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                    }
                }
            }
        }
        item {
            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                SectionTitle("المواقيت اليوم") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            Icons.Filled.Refresh,
                            contentDescription = null,
                            tint = KashefGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (store.useGps && store.hasGpsFix) "GPS" else "يدوي",
                            style = MaterialTheme.typography.labelSmall,
                            color = KashefGold
                        )
                    }
                }
                AppCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        for (key in PRAYER_KEYS) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    PRAYER_NAMES[key] ?: key,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (key == nextKey) KashefGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (key == nextKey) FontWeight.Bold else FontWeight.Normal
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    formatHour(times.hourOf(key)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
                SectionTitle("الأذكار والأدعية")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    CategoryTile(
                        title = homeTiles[0].title,
                        subtitle = homeTiles[0].subtitle,
                        icon = painterResource(homeTiles[0].icon),
                        onClick = { onOpen(homeTiles[0].route) },
                        modifier = Modifier.weight(1f)
                    )
                    CategoryTile(
                        title = homeTiles[1].title,
                        subtitle = homeTiles[1].subtitle,
                        icon = painterResource(homeTiles[1].icon),
                        onClick = { onOpen(homeTiles[1].route) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    CategoryTile(
                        title = homeTiles[2].title,
                        subtitle = homeTiles[2].subtitle,
                        icon = painterResource(homeTiles[2].icon),
                        onClick = { onOpen(homeTiles[2].route) },
                        modifier = Modifier.weight(1f)
                    )
                    CategoryTile(
                        title = homeTiles[3].title,
                        subtitle = homeTiles[3].subtitle,
                        icon = painterResource(homeTiles[3].icon),
                        onClick = { onOpen(homeTiles[3].route) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    CategoryTile(
                        title = homeTiles[4].title,
                        subtitle = homeTiles[4].subtitle,
                        icon = painterResource(homeTiles[4].icon),
                        onClick = { onOpen(homeTiles[4].route) },
                        modifier = Modifier.weight(1f)
                    )
                    CategoryTile(
                        title = homeTiles[5].title,
                        subtitle = homeTiles[5].subtitle,
                        icon = painterResource(homeTiles[5].icon),
                        onClick = { onOpen(homeTiles[5].route) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(18.dp))
                AppCard(onClick = { onOpen("salawat") }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(painterResource(R.drawable.ic_star))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("الصلاة على النبي", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "النهاردة ${store.todayCount()} — الإجمالي ${store.totalSalawat}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Filled.Star, contentDescription = null, tint = KashefGold, modifier = Modifier.size(22.dp))
                    }
                }
                Spacer(Modifier.height(12.dp))
                AppCard(onClick = { onOpen("zakat") }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(painterResource(R.drawable.ic_book))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("حاسبة الزكاة", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "نصاب الذهب والفضة — 2.5%",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
