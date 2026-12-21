package com.example.engine

import com.example.domain.model.ZakatInput
import com.example.domain.model.ZakatResult

/**
 * Comprehensive 100% Offline Zakat Calculator:
 * - Cash, Gold (85g Nisab), Silver (595g Nisab), Trade Goods, Stocks, Deductible Debts
 * - Crops (10% rain-fed / 5% irrigated)
 * - Livestock (Sheep/Goats Nisab starting at 40)
 * - Supports Hijri lunar rate (2.5%) and Gregorian solar rate (2.5777%)
 */
object ZakatCalculatorEngine {

    const val GOLD_NISAB_GRAMS = 85.0
    const val SILVER_NISAB_GRAMS = 595.0
    const val HIJRI_RATE = 0.025
    const val GREGORIAN_RATE = 0.025777

    fun calculate(input: ZakatInput): ZakatResult {
        val goldValue = (input.goldGrams24k.coerceAtLeast(0.0)) * input.goldPricePerGram.coerceAtLeast(0.0)
        val silverValue = (input.silverGrams.coerceAtLeast(0.0)) * input.silverPricePerGram.coerceAtLeast(0.0)
        val totalWealth = (
            input.cashAmount.coerceAtLeast(0.0) +
                goldValue +
                silverValue +
                input.tradeGoodsValue.coerceAtLeast(0.0) +
                input.stocksValue.coerceAtLeast(0.0) -
                input.debtsDeductible.coerceAtLeast(0.0)
            ).coerceAtLeast(0.0)

        val goldNisab = GOLD_NISAB_GRAMS * input.goldPricePerGram.coerceAtLeast(0.0)
        val silverNisab = SILVER_NISAB_GRAMS * input.silverPricePerGram.coerceAtLeast(0.0)
        val meetsNisab = goldNisab > 0.0 && totalWealth >= goldNisab

        val rate = if (input.useHijriYearRate) HIJRI_RATE else GREGORIAN_RATE
        val rateLabel = if (input.useHijriYearRate) "2.5% (السنة الهجرية)" else "2.5777% (السنة الميلادية)"
        val wealthZakat = if (meetsNisab) totalWealth * rate else 0.0

        val cropRate = if (input.cropRainIrrigated) 0.10 else 0.05
        val cropZakat = input.cropValue.coerceAtLeast(0.0) * cropRate

        val sheep = input.livestockSheepCount.coerceAtLeast(0)
        val livestockText = when {
            sheep < 40 -> "لا زكاة في الغنم دون ٤٠ شاة"
            sheep <= 120 -> "شاة واحدة (٤٠ إلى ١٢٠)"
            sheep <= 200 -> "شاتان (١٢١ إلى ٢٠٠)"
            sheep <= 399 -> "٣ شياه (٢٠١ إلى ٣٩٩)"
            else -> "${ArabicTextGuard.toArabicDigits(sheep / 100)} شياه (في كل مائة شاة)"
        }

        return ZakatResult(
            totalZakatableWealth = totalWealth,
            goldNisabValue = goldNisab,
            silverNisabValue = silverNisab,
            meetsGoldNisab = meetsNisab,
            wealthZakatDue = wealthZakat,
            cropZakatDue = cropZakat,
            livestockZakatText = livestockText,
            totalCashDue = wealthZakat + cropZakat,
            rateLabel = rateLabel
        )
    }
}
