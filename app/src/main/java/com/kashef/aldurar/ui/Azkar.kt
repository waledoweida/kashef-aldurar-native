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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kashef.aldurar.R
import com.kashef.aldurar.core.AppData
import com.kashef.aldurar.core.AzkarSection
import com.kashef.aldurar.core.SettingsStore
import com.kashef.aldurar.core.Zikr

private fun sectionIcon(id: String): Int = when (id) {
    "morning" -> R.drawable.ic_sun
    "prayer" -> R.drawable.ic_mosque
    "sleep" -> R.drawable.ic_moon
    "daily" -> R.drawable.ic_mosque
    else -> R.drawable.ic_book
}

@Composable
fun AzkarSectionsScreen(store: SettingsStore, onOpenSection: (String) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val sections = remember { AppData.azkar(context) }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            KashefTopBar(title = "الأذكار", subtitle = "حصن المسلم", onBack = onBack)
        }
        items(sections) { section ->
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                AppCard(onClick = { onOpenSection(section.id) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(painterResource(sectionIcon(section.id)))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(section.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                section.note,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "${section.items.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = KashefGold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AzkarDetailScreen(store: SettingsStore, sectionId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val sections = remember { AppData.azkar(context) }
    val section: AzkarSection? = sections.firstOrNull { it.id == sectionId }
    if (section == null) {
        Column(Modifier.fillMaxSize()) {
            KashefTopBar(title = "الأذكار", onBack = onBack)
            Text("القسم غير موجود", modifier = Modifier.padding(18.dp))
        }
        return
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            KashefTopBar(title = section.title, subtitle = section.note, onBack = onBack)
        }
        items(section.items.size) { index ->
            val zikr = section.items[index]
            val count = store.zikrCount(section.id, index)
            val key = "azkar:${section.id}:$index"
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                ZikrCard(
                    zikr = zikr,
                    count = count,
                    favorite = store.isFavorite(key),
                    onCount = { store.bumpZikr(section.id, index) },
                    onReset = { store.resetZikr(section.id, index) },
                    onFavorite = { store.toggleFavorite(key) }
                )
            }
        }
    }
}

@Composable
private fun ZikrCard(
    zikr: Zikr,
    count: Int,
    favorite: Boolean,
    onCount: () -> Unit,
    onReset: () -> Unit,
    onFavorite: () -> Unit
) {
    val progress = if (zikr.repeat > 0) (count.toFloat() / zikr.repeat).coerceIn(0f, 1f) else 0f
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "التكرار ${zikr.repeat}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onFavorite) {
                Icon(
                    if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "مفضلة",
                    tint = if (favorite) KashefGold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            zikr.text,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = AmiriFont,
                fontSize = 21.sp,
                lineHeight = 42.sp
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        if (zikr.from.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                zikr.from,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = KashefGold,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = onCount,
                colors = ButtonDefaults.buttonColors(containerColor = KashefGreen, contentColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("سبّح — $count من ${zikr.repeat}", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            IconButton(onClick = onReset) {
                Icon(Icons.Filled.Refresh, contentDescription = "تصفير", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun SearchScreen(store: SettingsStore, onOpen: (String) -> Unit) {
    val context = LocalContext.current
    val sections = remember { AppData.azkar(context) }
    var query by remember { mutableStateOf("") }
    val results = remember(query) {
        if (query.trim().length < 2) emptyList()
        else sections.flatMap { section ->
            section.items.mapIndexed { index, zikr ->
                Triple(section, index, zikr)
            }
        }.filter { it.third.text.contains(query.trim()) }.take(40)
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item { KashefTopBar(title = "البحث", subtitle = "ابحث عن ذكر أو دعاء") }
        item {
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("ابحث عن ذكر أو دعاء…") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                if (query.trim().length >= 2) {
                    Text(
                        "${results.size} نتيجة",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        items(results.size) { i ->
            val (section, index, zikr) = results[i]
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                AppCard(onClick = { onOpen("azkar:${section.id}") }) {
                    Text(section.title, style = MaterialTheme.typography.labelSmall, color = KashefGold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (zikr.text.length > 140) zikr.text.substring(0, 140) + "…" else zikr.text,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun FavoritesScreen(store: SettingsStore, onOpen: (String) -> Unit) {
    val context = LocalContext.current
    val sections = remember { AppData.azkar(context) }
    val favorites = store.favorites.toList()
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item { KashefTopBar(title = "المفضلة", subtitle = "أذكارك المحفوظة") }
        if (favorites.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.FavoriteBorder, contentDescription = null, tint = KashefGold)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("لسه مفيش حاجة في المفضلة", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "اضغط على القلب في أي ذكر لحفظه هنا",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        items(favorites.size) { i ->
            val parts = favorites[i].split(":")
            if (parts.size == 3) {
                val section = sections.firstOrNull { it.id == parts[1] }
                val index = parts[2].toIntOrNull() ?: -1
                val zikr = section?.items?.getOrNull(index)
                if (section != null && zikr != null) {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                        AppCard(onClick = { onOpen("azkar:${section.id}") }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.Favorite,
                                    contentDescription = null,
                                    tint = KashefGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(section.title, style = MaterialTheme.typography.labelSmall, color = KashefGold)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                if (zikr.text.length > 160) zikr.text.substring(0, 160) + "…" else zikr.text,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(10.dp))
            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                Text(
                    "المفضلة محفوظة على جهازك.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
