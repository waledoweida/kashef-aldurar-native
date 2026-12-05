package com.kashef.aldurar.core

import kotlin.math.floor

object Hijri {
    private val MONTHS = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    /** Approximate Hijri date (arithmetic conversion; the real date can differ by a day). */
    fun fromGregorian(year: Int, month: Int, day: Int): Triple<Int, Int, Int> {
        val jd = floor(PrayerCalc.julianDay(year, month, day) + 0.5).toLong()
        var l = jd - 1948440 + 10632
        val n = (l - 1) / 10631
        l = l - 10631 * n + 354
        val j = floor((10985.0 - l) / 5316) * floor((50.0 * l) / 17719) +
            floor(l / 5670.0) * floor((43.0 * l) / 15238)
        l = l - floor((30 - j) / 15) * floor((17719 * j) / 50) -
            floor(j / 16.0) * floor((15238 * j) / 43) + 29
        val m = floor((24.0 * l) / 709).toInt()
        val d = (l - floor((709.0 * m) / 24)).toInt()
        val y = (30 * n + j - 30).toInt()
        return Triple(d, m, y)
    }

    fun label(year: Int, month: Int, day: Int): String {
        val (d, m, y) = fromGregorian(year, month, day)
        val monthName = MONTHS.getOrElse(m - 1) { "" }
        return "$d $monthName $y هـ"
    }
}
