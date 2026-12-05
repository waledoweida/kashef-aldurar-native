package com.kashef.aldurar.core

data class ZakatInput(
    val cash: Double = 0.0,
    val trade: Double = 0.0,
    val owed: Double = 0.0,
    val debts: Double = 0.0,
    val goldGrams: Double = 0.0,
    val goldPrice: Double = 0.0,
    val silverGrams: Double = 0.0,
    val silverPrice: Double = 0.0
)

data class ZakatResult(
    val assets: Double,
    val net: Double,
    val nisab: Double,
    val due: Double,
    val reachedNisab: Boolean
)

object ZakatCalc {
    const val NISAB_GOLD_GRAMS = 85.0
    const val NISAB_SILVER_GRAMS = 595.0
    const val RATE = 0.025

    fun compute(input: ZakatInput): ZakatResult {
        val goldValue = input.goldGrams * input.goldPrice
        val silverValue = input.silverGrams * input.silverPrice
        val assets = input.cash + goldValue + silverValue + input.trade + input.owed
        val net = assets - input.debts
        val nisab = when {
            input.goldPrice > 0.0 -> NISAB_GOLD_GRAMS * input.goldPrice
            input.silverPrice > 0.0 -> NISAB_SILVER_GRAMS * input.silverPrice
            else -> 0.0
        }
        val reached = nisab > 0.0 && net >= nisab
        return ZakatResult(
            assets = assets,
            net = net,
            nisab = nisab,
            due = if (reached) net * RATE else 0.0,
            reachedNisab = reached
        )
    }
}
