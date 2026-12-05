package com.kashef.aldurar

import com.kashef.aldurar.core.ZakatCalc
import com.kashef.aldurar.core.ZakatInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ZakatTest {
    @Test
    fun belowNisabPaysNothing() {
        val result = ZakatCalc.compute(ZakatInput(cash = 1000.0, goldPrice = 4000.0))
        assertFalse(result.reachedNisab)
        assertEquals(0.0, result.due, 0.001)
    }

    @Test
    fun aboveNisabPaysTwoAndHalfPercent() {
        // Gold nisab = 85g * 4000 = 340000
        val result = ZakatCalc.compute(ZakatInput(cash = 400000.0, goldPrice = 4000.0))
        assertTrue(result.reachedNisab)
        assertEquals(400000.0, result.net, 0.001)
        assertEquals(10000.0, result.due, 0.001)
    }

    @Test
    fun debtsAreSubtractedBeforeNisab() {
        val result = ZakatCalc.compute(ZakatInput(cash = 400000.0, debts = 50000.0, goldPrice = 4000.0))
        assertEquals(350000.0, result.net, 0.001)
        assertEquals(8750.0, result.due, 0.001)
    }

    @Test
    fun debtsBelowNisabPayNothing() {
        val result = ZakatCalc.compute(ZakatInput(cash = 400000.0, debts = 100000.0, goldPrice = 4000.0))
        assertEquals(300000.0, result.net, 0.001)
        assertFalse(result.reachedNisab)
        assertEquals(0.0, result.due, 0.001)
    }

    @Test
    fun goldAndSilverAreValued() {
        val result = ZakatCalc.compute(
            ZakatInput(goldGrams = 100.0, goldPrice = 4000.0, silverGrams = 100.0, silverPrice = 40.0)
        )
        assertEquals(404000.0, result.assets, 0.001)
        assertTrue(result.reachedNisab)
    }

    @Test
    fun silverNisabUsedWhenNoGoldPrice() {
        val result = ZakatCalc.compute(ZakatInput(cash = 30000.0, silverPrice = 50.0))
        // 595 * 50 = 29750
        assertEquals(29750.0, result.nisab, 0.001)
        assertTrue(result.reachedNisab)
    }
}
