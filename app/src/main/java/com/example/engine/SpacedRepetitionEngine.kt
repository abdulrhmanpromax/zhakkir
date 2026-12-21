package com.example.engine

import kotlin.math.roundToInt

/**
 * SM-2 Spaced Repetition Engine for Quran Memorization (Sabaq / Sabqi / Manzil)
 * and Mutoon Talib al-Ilm retention scheduling.
 */
object SpacedRepetitionEngine {

    enum class MemorizationTier(val key: String, val labelAr: String, val descAr: String) {
        SABAQ("sabaq", "سَبَق (الحفظ الجديد)", "الورد الجديد المحفوظ اليوم"),
        SABQI("sabqi", "سَبْقي (المراجعة القريبة)", "مراجعة ما حُفظ خلال الأيام السبعة الماضية"),
        MANZIL("manzil", "مَنْزِل (المراجعة البعيدة)", "تثبيت المحفوظ القديم بجدولة التكرار المتباعد")
    }

    enum class RecitationMode(val key: String, val labelAr: String) {
        HIDE_ENDINGS("endings", "إخفاء أواخر الآيات"),
        HIDE_KEYWORDS("keywords", "إخفاء كلمات مفتاحية"),
        ORDER_WORDS("order", "ترتيب كلمات الآية"),
        TAP_FULL_HIDE("full", "إخفاء كامل باللمس")
    }

    data class Sm2Update(
        val repetitions: Int,
        val easeFactor: Float,
        val intervalDays: Int,
        val nextReviewEpochDay: Long,
        val tier: String
    )

    /**
     * Quality: 0..5 (2 = Hard/Again, 3 = Good, 5 = Easy/Mastered)
     */
    fun computeNext(
        currentRepetitions: Int,
        currentEaseFactor: Float,
        currentIntervalDays: Int,
        quality: Int,
        todayEpochDay: Long
    ): Sm2Update {
        val q = quality.coerceIn(0, 5)
        val newEase = (currentEaseFactor + (0.1f - (5 - q) * (0.08f + (5 - q) * 0.02f)))
            .coerceAtLeast(1.3f)

        val (nextRep, nextInterval) = if (q < 3) {
            0 to 1
        } else {
            val rep = currentRepetitions + 1
            val interval = when (rep) {
                1 -> 1
                2 -> 3
                3 -> 7
                else -> (currentIntervalDays * newEase).roundToInt().coerceAtLeast(7)
            }
            rep to interval
        }

        val tier = when {
            nextInterval <= 1 -> MemorizationTier.SABAQ.key
            nextInterval <= 7 -> MemorizationTier.SABQI.key
            else -> MemorizationTier.MANZIL.key
        }

        return Sm2Update(
            repetitions = nextRep,
            easeFactor = newEase,
            intervalDays = nextInterval,
            nextReviewEpochDay = todayEpochDay + nextInterval.toLong(),
            tier = tier
        )
    }

    fun maskAyah(text: String, mode: RecitationMode, revealed: Boolean): String {
        if (revealed) return text
        val words = text.split(" ").filter { it.isNotBlank() }
        if (words.isEmpty()) return text
        return when (mode) {
            RecitationMode.TAP_FULL_HIDE -> "••••••  (المس لإظهار الآية)  ••••••"
            RecitationMode.HIDE_ENDINGS -> {
                val keep = (words.size * 0.6).roundToInt().coerceAtLeast(1).coerceAtMost(words.size - 1)
                words.take(keep).joinToString(" ") + "  " + List(words.size - keep) { "＿＿" }.joinToString(" ")
            }
            RecitationMode.HIDE_KEYWORDS -> {
                words.mapIndexed { idx, w -> if (idx % 3 == 1 && words.size > 2) "＿＿" else w }.joinToString(" ")
            }
            RecitationMode.ORDER_WORDS -> words.shuffled().joinToString("  •  ")
        }
    }
}
