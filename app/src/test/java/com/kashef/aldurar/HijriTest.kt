package com.kashef.aldurar

import com.kashef.aldurar.core.Hijri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HijriTest {
    @Test
    fun knownDateIsJumadaAlAkhira() {
        val (day, month, year) = Hijri.fromGregorian(2026, 12, 5)
        assertEquals(1448, year)
        assertEquals(6, month)
        assertTrue(day in 20..28)
    }

    @Test
    fun ramadan2026() {
        val (_, month, year) = Hijri.fromGregorian(2026, 3, 1)
        assertTrue(year == 1447 || year == 1448)
        assertTrue(month in 8..10)
    }
}
