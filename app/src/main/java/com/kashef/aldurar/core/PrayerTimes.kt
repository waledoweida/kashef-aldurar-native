package com.kashef.aldurar.core

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class Method(
    val id: String,
    val name: String,
    val fajr: Double,
    val isha: Double,
    val ishaMinutes: Int? = null,
    val maghribMinutes: Int? = null
)

data class City(val id: String, val name: String, val lat: Double, val lng: Double, val tz: Double)

data class PrayerTimes(
    val fajr: Double,
    val sunrise: Double,
    val dhuhr: Double,
    val asr: Double,
    val maghrib: Double,
    val isha: Double
) {
    fun hourOf(key: String): Double = when (key) {
        "fajr" -> fajr
        "sunrise" -> sunrise
        "dhuhr" -> dhuhr
        "asr" -> asr
        "maghrib" -> maghrib
        else -> isha
    }
}

object PrayerCalc {
    private const val DEG = PI / 180.0

    private fun sinD(d: Double) = sin(d * DEG)
    private fun cosD(d: Double) = cos(d * DEG)
    private fun tanD(d: Double) = tan(d * DEG)
    private fun asinD(x: Double) = asin(x) / DEG
    private fun acosD(x: Double) = acos(x) / DEG
    private fun atan2D(y: Double, x: Double) = atan2(y, x) / DEG
    private fun fixAngle(a: Double) = ((a % 360.0) + 360.0) % 360.0
    private fun fixHour(h: Double) = ((h % 24.0) + 24.0) % 24.0

    fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinD(g) + 0.02 * sinD(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = fixHour(atan2D(cosD(e) * sinD(l), cosD(l)) / 15.0)
        val decl = asinD(sinD(e) * sinD(l))
        val eqt = q / 15.0 - ra
        return Pair(decl, fixHour(eqt + 12.0) - 12.0)
    }

    /** Prayer times for one day, as decimal hours in the city's local time. */
    fun times(
        city: City,
        year: Int,
        month: Int,
        day: Int,
        method: Method,
        asrHanafi: Boolean = false,
        elevation: Double = 0.0
    ): PrayerTimes {
        val jd = julianDay(year, month, day) - city.lng / (15.0 * 24.0)
        val pos = sunPosition(jd)
        val decl = pos.first
        val eqt = pos.second
        val noon = fixHour(12.0 - eqt - city.lng / 15.0 + city.tz)

        fun t(angle: Double): Double? {
            val num = -sinD(angle) - sinD(city.lat) * sinD(decl)
            val den = cosD(city.lat) * cosD(decl)
            val c = num / den
            if (c > 1.0 || c < -1.0) return null
            return acosD(c) / 15.0
        }

        val asrFactor = if (asrHanafi) 2.0 else 1.0
        val asrAngle = -atan(1.0 / (asrFactor + tanD(abs(city.lat - decl)))) / DEG
        val sunriseT = t(0.833 + elevation * 0.0347)
        val fajrT = t(method.fajr)
        val ishaT = if (method.ishaMinutes != null) null else t(method.isha)

        val sunrise = if (sunriseT == null) noon - 6.0 else noon - sunriseT
        val maghribT = sunriseT ?: 6.0
        val maghrib = noon + maghribT + (method.maghribMinutes ?: 0) / 60.0

        return PrayerTimes(
            fajr = if (fajrT == null) noon - 7.0 else noon - fajrT,
            sunrise = sunrise,
            dhuhr = noon + 1.0 / 60.0,
            asr = noon + (t(asrAngle) ?: 3.5),
            maghrib = maghrib,
            isha = if (ishaT == null) maghrib + (method.ishaMinutes ?: 90) / 60.0 else noon + ishaT
        )
    }
}

val METHODS: List<Method> = listOf(
    Method("egyptian", "الهيئة المصرية العامة للمساحة", 19.5, 17.5),
    Method("mwl", "رابطة العالم الإسلامي", 18.0, 17.0),
    Method("umm_al_qura", "أم القرى (مكة المكرمة)", 18.5, 0.0, ishaMinutes = 90),
    Method("karachi", "جامعة العلوم الإسلامية بكراتشي", 18.0, 18.0),
    Method("isna", "أمريكا الشمالية (ISNA)", 15.0, 15.0),
    Method("dubai", "الإمارات", 18.2, 18.2),
    Method("kuwait", "الكويت", 18.0, 17.5),
    Method("qatar", "قطر", 18.0, 0.0, ishaMinutes = 90),
    Method("turkey", "تركيا", 18.0, 17.0),
    Method("singapore", "سنغافورة", 20.0, 18.0)
)

val CITIES: List<City> = listOf(
    City("dishna", "دشنا (قنا)", 26.1261, 32.7564, 2.0),
    City("qena", "قنا", 26.1551, 32.716, 2.0),
    City("cairo", "القاهرة", 30.0444, 31.2357, 2.0),
    City("giza", "الجيزة", 30.0131, 31.2089, 2.0),
    City("alexandria", "الإسكندرية", 31.2001, 29.9187, 2.0),
    City("luxor", "الأقصر", 25.6872, 32.6396, 2.0),
    City("aswan", "أسوان", 24.0889, 32.8998, 2.0),
    City("sohag", "سوهاج", 26.5591, 31.6957, 2.0),
    City("asyut", "أسيوط", 27.1809, 31.1837, 2.0),
    City("minya", "المنيا", 28.1099, 30.7503, 2.0),
    City("beni_suef", "بني سويف", 29.0661, 31.0994, 2.0),
    City("fayoum", "الفيوم", 29.3084, 30.8428, 2.0),
    City("ismailia", "الإسماعيلية", 30.6043, 32.2715, 2.0),
    City("suez", "السويس", 29.9668, 32.5498, 2.0),
    City("port_said", "بورسعيد", 31.2653, 32.3019, 2.0),
    City("mansoura", "المنصورة", 31.0409, 31.3785, 2.0),
    City("tanta", "طنطا", 30.7865, 31.0004, 2.0),
    City("zagazig", "الزقازيق", 30.5877, 31.502, 2.0),
    City("damanhour", "دمنهور", 31.0341, 30.4682, 2.0),
    City("kafr_el_sheikh", "كفر الشيخ", 31.1107, 30.9388, 2.0),
    City("damietta", "دمياط", 31.4165, 31.8133, 2.0),
    City("shebin", "شبين الكوم", 30.5541, 31.009, 2.0),
    City("hurghada", "الغردقة", 27.2579, 33.8116, 2.0),
    City("sharm", "شرم الشيخ", 27.9158, 34.3299, 2.0),
    City("marsa_matrouh", "مرسى مطروح", 31.3543, 27.2373, 2.0),
    City("mecca", "مكة المكرمة", 21.4225, 39.8262, 3.0),
    City("medina", "المدينة المنورة", 24.4672, 39.6111, 3.0),
    City("riyadh", "الرياض", 24.7136, 46.6753, 3.0),
    City("jeddah", "جدة", 21.4858, 39.1925, 3.0),
    City("dubai", "دبي", 25.2048, 55.2708, 4.0),
    City("kuwait_city", "الكويت", 29.3759, 47.9774, 3.0),
    City("doha", "الدوحة", 25.2854, 51.531, 3.0),
    City("amman", "عمّان", 31.9454, 35.9284, 3.0),
    City("istanbul", "إسطنبول", 41.0082, 28.9784, 3.0)
)

val PRAYER_KEYS = listOf("fajr", "sunrise", "dhuhr", "asr", "maghrib", "isha")
val PRAYER_NAMES = mapOf(
    "fajr" to "الفجر",
    "sunrise" to "الشروق",
    "dhuhr" to "الظهر",
    "asr" to "العصر",
    "maghrib" to "المغرب",
    "isha" to "العشاء"
)
