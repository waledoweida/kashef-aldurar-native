package com.kashef.aldurar.core

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Small settings + counters store on top of SharedPreferences. */
class SettingsStore private constructor(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("kashef", Context.MODE_PRIVATE)

    var cityId by mutableStateOf(prefs.getString(KEY_CITY, "dishna") ?: "dishna")
    var methodId by mutableStateOf(prefs.getString(KEY_METHOD, "egyptian") ?: "egyptian")
    var asrHanafi by mutableStateOf(prefs.getBoolean(KEY_ASR, false))
    var adhanEnabled by mutableStateOf(prefs.getBoolean(KEY_ADHAN, true))
    var formulaId by mutableStateOf(prefs.getInt(KEY_FORMULA, 1))
    var dailyGoal by mutableStateOf(prefs.getInt(KEY_GOAL, 100))
    var totalSalawat by mutableStateOf(prefs.getLong(KEY_TOTAL, 0L))
    var useGps by mutableStateOf(prefs.getBoolean(KEY_GPS, true))
    var gpsLat by mutableStateOf(prefs.getFloat(KEY_LAT, 0f).toDouble())
    var gpsLng by mutableStateOf(prefs.getFloat(KEY_LNG, 0f).toDouble())
    var gpsPlace by mutableStateOf(prefs.getString(KEY_PLACE, "") ?: "")
    var themeMode by mutableStateOf(prefs.getInt(KEY_THEME, 0))
    var favorites by mutableStateOf(prefs.getStringSet(KEY_FAV, emptySet()) ?: emptySet())

    val city: City get() = CITIES.firstOrNull { it.id == cityId } ?: CITIES.first()

    val hasGpsFix: Boolean get() = gpsLat != 0.0 && gpsLng != 0.0

    val activeCity: City
        get() = if (useGps && hasGpsFix) {
            LocationHelper.gpsCity(gpsLat, gpsLng, gpsPlace)
        } else {
            city
        }
    val method: Method get() = METHODS.firstOrNull { it.id == methodId } ?: METHODS.first()

    fun setCity(id: String) {
        cityId = id
        prefs.edit().putString(KEY_CITY, id).apply()
    }

    fun setMethod(id: String) {
        methodId = id
        prefs.edit().putString(KEY_METHOD, id).apply()
    }

    fun applyAsrHanafi(value: Boolean) {
        asrHanafi = value
        prefs.edit().putBoolean(KEY_ASR, value).apply()
    }

    fun applyAdhanEnabled(value: Boolean) {
        adhanEnabled = value
        prefs.edit().putBoolean(KEY_ADHAN, value).apply()
    }

    fun setFormula(id: Int) {
        formulaId = id
        prefs.edit().putInt(KEY_FORMULA, id).apply()
    }

    fun applyDailyGoal(value: Int) {
        dailyGoal = value
        prefs.edit().putInt(KEY_GOAL, value).apply()
    }

    fun addSalawat(count: Int) {
        val total = totalSalawat + count
        totalSalawat = total
        val today = dayKey()
        val todayCount = if (prefs.getString(KEY_TODAY_KEY, "") == today) prefs.getInt(KEY_TODAY, 0) else 0
        prefs.edit()
            .putLong(KEY_TOTAL, total)
            .putString(KEY_TODAY_KEY, today)
            .putInt(KEY_TODAY, todayCount + count)
            .apply()
    }

    fun todayCount(): Int {
        return if (prefs.getString(KEY_TODAY_KEY, "") == dayKey()) prefs.getInt(KEY_TODAY, 0) else 0
    }

    fun resetToday() {
        prefs.edit().putString(KEY_TODAY_KEY, dayKey()).putInt(KEY_TODAY, 0).apply()
    }

    fun zikrCount(sectionId: String, index: Int): Int =
        prefs.getInt("zikr.$sectionId.$index", 0)

    fun bumpZikr(sectionId: String, index: Int) {
        val key = "zikr.$sectionId.$index"
        prefs.edit().putInt(key, prefs.getInt(key, 0) + 1).apply()
    }

    fun resetZikr(sectionId: String, index: Int) {
        prefs.edit().putInt("zikr.$sectionId.$index", 0).apply()
    }

    private fun dayKey(): String {
        val now = java.util.Calendar.getInstance()
        val y = now.get(java.util.Calendar.YEAR)
        val m = now.get(java.util.Calendar.MONTH) + 1
        val d = now.get(java.util.Calendar.DAY_OF_MONTH)
        return "$y-$m-$d"
    }

    companion object {
        private const val KEY_CITY = "city"
        private const val KEY_METHOD = "method"
        private const val KEY_ASR = "asr_hanafi"
        private const val KEY_ADHAN = "adhan_enabled"
        private const val KEY_FORMULA = "formula"
        private const val KEY_GOAL = "daily_goal"
        private const val KEY_TOTAL = "total_salawat"
        private const val KEY_TODAY = "today_salawat"
        private const val KEY_TODAY_KEY = "today_key"
        private const val KEY_GPS = "gps_enabled"
        private const val KEY_LAT = "gps_lat"
        private const val KEY_LNG = "gps_lng"
        private const val KEY_PLACE = "gps_place"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_FAV = "favorites"

        @Volatile
        private var instance: SettingsStore? = null

        fun get(context: Context): SettingsStore =
            instance ?: synchronized(this) {
                instance ?: SettingsStore(context).also { instance = it }
            }
    }

    fun saveGpsFix(lat: Double, lng: Double, place: String) {
        gpsLat = lat
        gpsLng = lng
        gpsPlace = place
        useGps = true
        prefs.edit()
            .putFloat(KEY_LAT, lat.toFloat())
            .putFloat(KEY_LNG, lng.toFloat())
            .putString(KEY_PLACE, place)
            .putBoolean(KEY_GPS, true)
            .apply()
    }

    fun enableGps() {
        useGps = true
        prefs.edit().putBoolean(KEY_GPS, true).apply()
    }

    fun disableGps() {
        useGps = false
        prefs.edit().putBoolean(KEY_GPS, false).apply()
    }

    fun applyThemeMode(mode: Int) {
        themeMode = mode
        prefs.edit().putInt(KEY_THEME, mode).apply()
    }

    fun isFavorite(key: String): Boolean = favorites.contains(key)

    fun toggleFavorite(key: String) {
        val next = favorites.toMutableSet()
        if (!next.add(key)) next.remove(key)
        favorites = next
        prefs.edit().putStringSet(KEY_FAV, next).apply()
    }
}
