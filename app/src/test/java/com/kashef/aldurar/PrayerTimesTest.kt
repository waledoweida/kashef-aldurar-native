package com.kashef.aldurar

import com.kashef.aldurar.core.CITIES
import com.kashef.aldurar.core.METHODS
import com.kashef.aldurar.core.PrayerCalc
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerTimesTest {
    private val dishna = CITIES.first { it.id == "dishna" }
    private val egyptian = METHODS.first { it.id == "egyptian" }

    @Test
    fun dishnaTimesMatchReference() {
        val t = PrayerCalc.times(dishna, 2026, 12, 5, egyptian, asrHanafi = false)
        // Reference values checked against api.aladhan.com (method=5) for Dishna on 2026-12-05.
        assertEquals(4.0 + 53.0 / 60.0, t.fajr, 0.05)
        assertEquals(6.0 + 22.0 / 60.0, t.sunrise, 0.05)
        assertEquals(11.0 + 40.0 / 60.0, t.dhuhr, 0.05)
        assertEquals(14.0 + 37.0 / 60.0, t.asr, 0.05)
        assertEquals(16.0 + 57.0 / 60.0, t.maghrib, 0.05)
        assertEquals(18.0 + 16.0 / 60.0, t.isha, 0.05)
    }

    @Test
    fun prayerOrderIsSane() {
        val t = PrayerCalc.times(dishna, 2026, 12, 5, egyptian)
        assertTrue(t.fajr < t.sunrise)
        assertTrue(t.sunrise < t.dhuhr)
        assertTrue(t.dhuhr < t.asr)
        assertTrue(t.asr < t.maghrib)
        assertTrue(t.maghrib < t.isha)
    }

    @Test
    fun hanafiAsrIsLater() {
        val standard = PrayerCalc.times(dishna, 2026, 12, 5, egyptian, asrHanafi = false)
        val hanafi = PrayerCalc.times(dishna, 2026, 12, 5, egyptian, asrHanafi = true)
        assertTrue(hanafi.asr > standard.asr)
    }

    @Test
    fun ummAlQuraUsesIshaMinutes() {
        val mecca = CITIES.first { it.id == "mecca" }
        val ummAlQura = METHODS.first { it.id == "umm_al_qura" }
        val t = PrayerCalc.times(mecca, 2026, 6, 1, ummAlQura)
        assertEquals(90.0 / 60.0, t.isha - t.maghrib, 0.02)
    }

    @Test
    fun everyCityProducesTimes() {
        for (city in CITIES) {
            val t = PrayerCalc.times(city, 2026, 3, 21, egyptian)
            assertTrue("city ${city.id} fajr", t.fajr > 0.0 && t.fajr < 24.0)
            assertTrue("city ${city.id} isha", t.isha > 0.0 && t.isha < 24.0)
        }
    }
}
