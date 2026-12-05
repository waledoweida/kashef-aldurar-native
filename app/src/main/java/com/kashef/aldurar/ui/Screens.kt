package com.kashef.aldurar.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kashef.aldurar.core.AppData
import com.kashef.aldurar.core.SettingsStore
import com.kashef.aldurar.core.Surah
import com.kashef.aldurar.core.ZakatCalc
import com.kashef.aldurar.core.ZakatInput

@Composable
fun QuranScreen(store: SettingsStore, onBack: () -> Unit) {
    val context = LocalContext.current
    val surahs = remember { AppData.quran(context) }
    var query by remember { mutableStateOf("") }
    var opened by remember { mutableStateOf<Surah?>(null) }

    val current = opened
    if (current != null) {
        KashefHeader(title = current.name, subtitle = "${current.count} آية — ${current.type}")
        for ((index, ayah) in current.ayahs.withIndex()) {
            SectionCard {
                Text("${index + 1}. $ayah", fontSize = 20.sp, color = KashefInk)
            }
        }
        SectionCard { OutlinedButton(onClick = { opened = null }) { Text("رجوع للسور") } }
        return
    }

    KashefHeader(title = "المصحف", subtitle = "114 سورة — الرسم العثماني")
    SectionCard {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("ابحث باسم السورة") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }
    val filtered = remember(query) {
        if (query.isBlank()) surahs
        else surahs.filter { it.name.contains(query) || it.en.contains(query, ignoreCase = true) }
    }
    LazyColumn(modifier = Modifier.fillMaxWidth().height(520.dp)) {
        items(filtered) { surah ->
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${surah.n}. ${surah.name}", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("${surah.count}", fontSize = 13.sp, color = KashefInkSoft)
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(onClick = { opened = surah }) { Text("فتح") }
            }
        }
    }
    SectionCard { OutlinedButton(onClick = onBack) { Text("رجوع") } }
}

@Composable
fun SalawatScreen(store: SettingsStore, onBack: () -> Unit) {
    val context = LocalContext.current
    val formulas = remember { AppData.salawat(context) }
    val selected = formulas.firstOrNull { it.id == store.formulaId } ?: formulas.firstOrNull()
    var tick by remember { mutableStateOf(0) }

    KashefHeader(title = "الصلاة على النبي", subtitle = "مليونية — عدّادك يفضل معاك")
    SectionCard {
        Text("الصيغة المختارة", fontSize = 13.sp, color = KashefInkSoft)
        Text(selected?.note ?: "", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(selected?.text ?: "", fontSize = 18.sp, color = KashefInk)
        Spacer(modifier = Modifier.height(8.dp))
        Text(selected?.source ?: "", fontSize = 11.sp, color = KashefInkSoft)
    }
    SectionCard {
        Text("النهاردة: ${store.todayCount()}    الإجمالي: ${store.totalSalawat}", fontSize = 15.sp)
        Spacer(modifier = Modifier.height(10.dp))
        Button(onClick = {
            store.addSalawat(1)
            tick += 1
        }) { Text("صلّى الله عليه وسلم — +1") }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = { store.resetToday() }) { Text("تصفير عدّاد اليوم") }
    }
    SectionCard {
        Text("الصيغ", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        for (formula in formulas) {
            OutlinedButton(onClick = { store.setFormula(formula.id) }) {
                Text("${formula.id}. ${formula.note}")
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
    SectionCard { OutlinedButton(onClick = onBack) { Text("رجوع") } }
}

@Composable
fun AzkarScreen(store: SettingsStore, onBack: () -> Unit) {
    val context = LocalContext.current
    val sections = remember { AppData.azkar(context) }
    var openedId by remember { mutableStateOf<String?>(null) }

    val section = sections.firstOrNull { it.id == openedId }
    if (section != null) {
        KashefHeader(title = section.title, subtitle = section.note)
        for ((index, zikr) in section.items.withIndex()) {
            val count = store.zikrCount(section.id, index)
            SectionCard {
                Text(zikr.text, fontSize = 17.sp, color = KashefInk)
                Spacer(modifier = Modifier.height(6.dp))
                Text("التكرار: ${zikr.repeat} — عدّادك: $count", fontSize = 12.sp, color = KashefInkSoft)
                Spacer(modifier = Modifier.height(6.dp))
                Button(onClick = { store.bumpZikr(section.id, index) }) { Text("تسبيح +1") }
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(onClick = { store.resetZikr(section.id, index) }) { Text("تصفير") }
            }
        }
        SectionCard { OutlinedButton(onClick = { openedId = null }) { Text("رجوع للأقسام") } }
        return
    }

    KashefHeader(title = "الأذكار", subtitle = "حصن المسلم")
    for (item in sections) {
        SectionCard {
            Text(item.title, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text("${item.items.size} ذكر", fontSize = 12.sp, color = KashefInkSoft)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(onClick = { openedId = item.id }) { Text("فتح") }
        }
    }
    SectionCard { OutlinedButton(onClick = onBack) { Text("رجوع") } }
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

    val input = ZakatInput(
        cash = toNumber(cash),
        trade = toNumber(trade),
        owed = toNumber(owed),
        debts = toNumber(debts),
        goldGrams = toNumber(goldGrams),
        goldPrice = toNumber(goldPrice),
        silverGrams = toNumber(silverGrams),
        silverPrice = toNumber(silverPrice)
    )
    val result = ZakatCalc.compute(input)

    KashefHeader(title = "حاسبة الزكاة", subtitle = "2.5% لو المال بلغ النصاب")
    SectionCard {
        Field("نقد ومدخرات", cash) { cash = it }
        Field("بضاعة وأسهم", trade) { trade = it }
        Field("فلوس ليك عند الناس", owed) { owed = it }
        Field("ديون عليك", debts) { debts = it }
        Field("جرامات الذهب", goldGrams) { goldGrams = it }
        Field("سعر جرام الذهب", goldPrice) { goldPrice = it }
        Field("جرامات الفضة", silverGrams) { silverGrams = it }
        Field("سعر جرام الفضة", silverPrice) { silverPrice = it }
    }
    SectionCard {
        Text("إجمالي الأصول: ${money(result.assets)}", fontSize = 15.sp)
        Text("الصافي بعد الديون: ${money(result.net)}", fontSize = 15.sp)
        Text("النصاب: ${money(result.nisab)}", fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            if (result.reachedNisab) "الزكاة المستحقة: ${money(result.due)}"
            else "المال لم يبلغ النصاب بعد",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
    SectionCard { OutlinedButton(onClick = onBack) { Text("رجوع") } }
}

@Composable
private fun Field(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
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
fun MoreScreen(store: SettingsStore, onBack: () -> Unit) {
    KashefHeader(title = "المزيد", subtitle = "كاشف الدرر")
    SectionCard {
        Text("الإصدار", fontSize = 13.sp, color = KashefInkSoft)
        Text("1.0 — نسخة أندرويد أصلية (Kotlin + Compose)", fontSize = 14.sp)
    }
    SectionCard {
        Text("مصادر البيانات", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Text("القرآن: نص تنزيل العثماني (tanzil.net) عبر alquran.cloud", fontSize = 13.sp)
        Text("الأذكار: حصن المسلم", fontSize = 13.sp)
        Text("مواقيت الصلاة: حساب فلكي داخل التطبيق", fontSize = 13.sp)
        Text("الأذان: تسجيل CC0 من ويكيميديا كومنز", fontSize = 13.sp)
        Text("التاريخ الهجري: تحويل حسابي تقريبي", fontSize = 13.sp)
    }
    SectionCard {
        Text("الإعدادات", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Text("المدينة: ${store.city.name}", fontSize = 14.sp)
        Text("طريقة الحساب: ${store.method.name}", fontSize = 14.sp)
        Text("الهدف اليومي: ${store.dailyGoal}", fontSize = 14.sp)
    }
    SectionCard { OutlinedButton(onClick = onBack) { Text("رجوع") } }
}
