package com.kashef.aldurar.core

import android.content.Context
import org.json.JSONArray

data class Surah(
    val n: Int,
    val name: String,
    val en: String,
    val type: String,
    val count: Int,
    val ayahs: List<String>
)

data class Zikr(val text: String, val repeat: Int, val from: String)

data class AzkarSection(
    val id: String,
    val title: String,
    val note: String,
    val items: List<Zikr>
)

data class SalawatFormula(
    val id: Int,
    val text: String,
    val note: String,
    val source: String
)

/** Reads the bundled JSON data from assets. Everything works offline. */
object AppData {
    @Volatile
    private var quranCache: List<Surah>? = null
    @Volatile
    private var azkarCache: List<AzkarSection>? = null
    @Volatile
    private var salawatCache: List<SalawatFormula>? = null

    private fun assetNames(context: Context, dir: String): List<String> {
        val names = context.assets.list(dir)?.toList() ?: emptyList()
        return names.filter { it.endsWith(".json") }.sorted()
    }

    private fun read(context: Context, path: String): String =
        context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }

    fun quran(context: Context): List<Surah> {
        quranCache?.let { return it }
        val out = ArrayList<Surah>(114)
        for (name in assetNames(context, "quran")) {
            val array = JSONArray(read(context, "quran/$name"))
            for (i in 0 until array.length()) {
                val o = array.getJSONObject(i)
                val ayahs = ArrayList<String>()
                val arr = o.getJSONArray("ayahs")
                for (a in 0 until arr.length()) ayahs.add(arr.getString(a))
                out.add(
                    Surah(
                        n = o.getInt("n"),
                        name = o.getString("name"),
                        en = o.optString("en", ""),
                        type = o.optString("type", ""),
                        count = o.optInt("count", ayahs.size),
                        ayahs = ayahs
                    )
                )
            }
        }
        out.sortBy { it.n }
        quranCache = out
        return out
    }

    fun azkar(context: Context): List<AzkarSection> {
        azkarCache?.let { return it }
        val out = ArrayList<AzkarSection>()
        for (name in assetNames(context, "azkar")) {
            val o = org.json.JSONObject(read(context, "azkar/$name"))
            val items = ArrayList<Zikr>()
            val arr = o.getJSONArray("items")
            for (i in 0 until arr.length()) {
                val z = arr.getJSONObject(i)
                items.add(
                    Zikr(
                        text = z.getString("text"),
                        repeat = z.optInt("repeat", 1),
                        from = z.optString("from", "")
                    )
                )
            }
            out.add(
                AzkarSection(
                    id = o.getString("id"),
                    title = o.getString("title"),
                    note = o.optString("note", ""),
                    items = items
                )
            )
        }
        azkarCache = out
        return out
    }

    fun salawat(context: Context): List<SalawatFormula> {
        salawatCache?.let { return it }
        val array = JSONArray(read(context, "salawat.json"))
        val out = ArrayList<SalawatFormula>()
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            out.add(
                SalawatFormula(
                    id = o.getInt("id"),
                    text = o.getString("text"),
                    note = o.optString("note", ""),
                    source = o.optString("source", "")
                )
            )
        }
        salawatCache = out
        return out
    }
}
