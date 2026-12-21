package com.example.engine

import android.content.Context
import com.example.domain.model.HijriDateInfo
import com.example.domain.model.VirtuousDayBadge
import org.json.JSONObject
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Deterministic 100% offline Umm Al-Qura Hijri Calendar Engine (1440H - 1500H).
 * Uses binary search over assets/data/umm_alqura_1440_1500.json with sentinel month 1501-01
 * so month lengths (29/30) are always computed dynamically via ChronoUnit.DAYS.between.
 */
class HijriCalendarEngine(context: Context? = null) {

    private data class MonthAnchor(
        val year: Int,
        val month: Int,
        val gregorianStart: LocalDate
    )

    private val anchors: List<MonthAnchor> by lazy { loadAnchors(context) }

    private val hijriMonthsAr = arrayOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val gregorianMonthsAr = arrayOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    private val daysOfWeekAr = mapOf(
        DayOfWeek.SATURDAY to "السبت",
        DayOfWeek.SUNDAY to "الأحد",
        DayOfWeek.MONDAY to "الإثنين",
        DayOfWeek.TUESDAY to "الثلاثاء",
        DayOfWeek.WEDNESDAY to "الأربعاء",
        DayOfWeek.THURSDAY to "الخميس",
        DayOfWeek.FRIDAY to "الجمعة"
    )

    private fun loadAnchors(context: Context?): List<MonthAnchor> {
        if (context == null) return emptyList()
        return try {
            val raw = context.assets.open("data/umm_alqura_1440_1500.json").bufferedReader().use { it.readText() }
            val arr = JSONObject(raw).getJSONArray("months")
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        MonthAnchor(
                            year = obj.getInt("y"),
                            month = obj.getInt("m"),
                            gregorianStart = LocalDate.parse(obj.getString("g"))
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun getHijriDate(gregorianDate: LocalDate = LocalDate.now(), manualOffsetDays: Int = 0): HijriDateInfo {
        val effectiveGreg = gregorianDate.plusDays(manualOffsetDays.toLong())
        val list = anchors
        if (list.size < 2) {
            val gFmt = formatGregorianAr(gregorianDate)
            return HijriDateInfo(1447, 1, 1, "محرم", 30, "١ محرم ١٤٤٧ هـ", gFmt, emptyList())
        }

        // Binary search for greatest anchor <= effectiveGreg (excluding final sentinel)
        var low = 0
        var high = list.size - 2
        var idx = 0
        while (low <= high) {
            val mid = (low + high) ushr 1
            if (!list[mid].gregorianStart.isAfter(effectiveGreg)) {
                idx = mid
                low = mid + 1
            } else {
                high = mid - 1
            }
        }

        val current = list[idx]
        val next = list[idx + 1]
        val monthLength = ChronoUnit.DAYS.between(current.gregorianStart, next.gregorianStart)
            .toInt()
            .coerceIn(29, 30)
        val dayOfMonth = (ChronoUnit.DAYS.between(current.gregorianStart, effectiveGreg).toInt() + 1)
            .coerceIn(1, monthLength)

        val monthName = hijriMonthsAr.getOrElse(current.month - 1) { "محرم" }
        val dayOfWeek = daysOfWeekAr[gregorianDate.dayOfWeek].orEmpty()
        val formattedHijri = "$dayOfWeek، ${ArabicTextGuard.toArabicDigits(dayOfMonth)} $monthName ${ArabicTextGuard.toArabicDigits(current.year)} هـ"
        val formattedGreg = formatGregorianAr(gregorianDate)

        val badges = computeVirtuousBadges(
            gregorianDate = gregorianDate,
            hijriMonth = current.month,
            hijriDay = dayOfMonth
        )

        return HijriDateInfo(
            year = current.year,
            month = current.month,
            day = dayOfMonth,
            monthNameAr = monthName,
            monthLength = monthLength,
            formattedAr = formattedHijri,
            gregorianFormattedAr = formattedGreg,
            virtuousBadges = badges
        )
    }

    fun isRamadan(gregorianDate: LocalDate = LocalDate.now(), manualOffsetDays: Int = 0): Boolean {
        return getHijriDate(gregorianDate, manualOffsetDays).month == 9
    }

    /**
     * Computes next annual Zakat Hawl Gregorian date from a Hijri (year+1, month, day),
     * safely handling day 30 in 29-day lunar months via day.coerceAtMost(monthLength).
     */
    fun getNextHawlDate(startYear: Int, startMonth: Int, startDay: Int): Pair<LocalDate, String>? {
        val targetYear = startYear + 1
        val idx = anchors.indexOfFirst { it.year == targetYear && it.month == startMonth }
        if (idx < 0 || idx + 1 >= anchors.size) return null
        val anchor = anchors[idx]
        val nextAnchor = anchors[idx + 1]
        val monthLen = ChronoUnit.DAYS.between(anchor.gregorianStart, nextAnchor.gregorianStart)
            .toInt()
            .coerceIn(29, 30)
        val safeDay = startDay.coerceAtMost(monthLen)
        val gregDate = anchor.gregorianStart.plusDays((safeDay - 1).toLong())
        val monthName = hijriMonthsAr.getOrElse(startMonth - 1) { "" }
        val hijriLabel = "${ArabicTextGuard.toArabicDigits(safeDay)} $monthName ${ArabicTextGuard.toArabicDigits(targetYear)} هـ"
        return gregDate to hijriLabel
    }

    private fun formatGregorianAr(date: LocalDate): String {
        val m = gregorianMonthsAr.getOrElse(date.monthValue - 1) { "" }
        return "${ArabicTextGuard.toArabicDigits(date.dayOfMonth)} $m ${ArabicTextGuard.toArabicDigits(date.year)} م"
    }

    private fun computeVirtuousBadges(
        gregorianDate: LocalDate,
        hijriMonth: Int,
        hijriDay: Int
    ): List<VirtuousDayBadge> {
        val result = mutableListOf<VirtuousDayBadge>()
        if (gregorianDate.dayOfWeek == DayOfWeek.FRIDAY) {
            result.add(VirtuousDayBadge("يوم الجمعة", "الإكثار من الصلاة على النبي ﷺ وسورة الكهف وساعة الاستجابة", isGolden = true))
        }
        if (gregorianDate.dayOfWeek == DayOfWeek.MONDAY || gregorianDate.dayOfWeek == DayOfWeek.THURSDAY) {
            result.add(VirtuousDayBadge("سنة صيام الإثنين والخميس", "تُعرض الأعمال فيهما على الله تعالى"))
        }
        if (hijriDay in 13..15 && hijriMonth != 9 && !(hijriMonth == 12 && hijriDay == 13)) {
            result.add(VirtuousDayBadge("الأيام البيض (${ArabicTextGuard.toArabicDigits(hijriDay)})", "صيام ثلاثة أيام من كل شهر كصيام الدهر"))
        }
        when (hijriMonth) {
            1 -> if (hijriDay in 9..10) {
                result.add(VirtuousDayBadge("تاسوعاء وعاشوراء", "صيام عاشوراء يكفّر السنة الماضية", isGolden = true))
            }
            9 -> result.add(VirtuousDayBadge("شهر رمضان المبارك", "شهر القرآن والرحمة والمغفرة", isGolden = true))
            10 -> if (hijriDay in 2..29) {
                result.add(VirtuousDayBadge("ست من شوال", "من صام رمضان ثم أتبعه ستاً من شوال كان كصيام الدهر"))
            }
            12 -> when (hijriDay) {
                in 1..8 -> result.add(VirtuousDayBadge("عشر ذي الحجة", "أعظم أيام الدنيا وأحبها إلى الله", isGolden = true))
                9 -> result.add(VirtuousDayBadge("يوم عرفة", "صيامه يكفّر سنتين: الماضية والباقية", isGolden = true))
                10 -> result.add(VirtuousDayBadge("عيد الأضحى المبارك", "يوم النحر وأعظم الأيام عند الله", isGolden = true))
            }
        }
        return result
    }
}
