package com.example.engine

import com.batoulapps.adhan2.CalculationMethod
import com.batoulapps.adhan2.CalculationParameters
import com.batoulapps.adhan2.Coordinates
import com.batoulapps.adhan2.PrayerAdjustments
import com.batoulapps.adhan2.PrayerTimes
import com.batoulapps.adhan2.Qibla
import com.batoulapps.adhan2.SunnahTimes
import com.batoulapps.adhan2.data.DateComponents
import com.batoulapps.adhan2.HighLatitudeRule
import com.batoulapps.adhan2.Madhab
import com.example.domain.model.AsrMadhabOption
import com.example.domain.model.DailyPrayerSchedule
import com.example.domain.model.HighLatOption
import com.example.domain.model.PrayerCalcMethod
import com.example.domain.model.PrayerKey
import com.example.domain.model.PrayerTimeEntry
import com.example.domain.seed.CitiesAndNamesSeed
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

data class PrayerAdjustmentConfig(
    val fajr: Int = 0,
    val sunrise: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0
)

/**
 * 100% Offline Prayer Times Engine powered by com.batoulapps.adhan:adhan2:0.0.7.
 * Supports Umm al-Qura (+30 min Ramadan Isha auto-adjustment via Umm Al-Qura Hijri),
 * 11 major calculation methods, Shafi/Hanafi Asr madhab, HighLatitudeRule,
 * per-prayer manual minute offsets (including Sunrise), city-accurate IANA TimeZone AM/PM formatting,
 * and SunnahTimes (Duha, Midnight, Last Third).
 */
class PrayerTimeEngine(private val hijriEngine: HijriCalendarEngine) {

    fun computeSchedule(
        cityNameAr: String,
        latitude: Double,
        longitude: Double,
        method: PrayerCalcMethod,
        madhab: AsrMadhabOption,
        highLatitude: HighLatOption,
        adjustments: PrayerAdjustmentConfig,
        hijriOffsetDays: Int = 0,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = CitiesAndNamesSeed.resolveZoneId(
            cityId = CitiesAndNamesSeed.cities.firstOrNull {
                kotlin.math.abs(it.latitude - latitude) < 0.05 &&
                    kotlin.math.abs(it.longitude - longitude) < 0.05
            }?.id ?: "",
            countryCode = "",
            longitude = longitude
        ),
        date: LocalDate = Instant.ofEpochMilli(nowMillis).atZone(zoneId).toLocalDate()
    ): DailyPrayerSchedule {
        val coordinates = Coordinates(latitude, longitude)
        val isRamadan = hijriEngine.isRamadan(date, hijriOffsetDays)
        val isUmmAlQuraRamadan = method == PrayerCalcMethod.UMM_AL_QURA && isRamadan

        val params = buildParameters(
            method = method,
            madhab = madhab,
            highLatitude = highLatitude,
            adjustments = adjustments,
            isUmmAlQuraRamadan = isUmmAlQuraRamadan
        )

        val dateComponents = DateComponents(date.year, date.monthValue, date.dayOfMonth)
        val times = PrayerTimes(coordinates, dateComponents, params)
        val sunnah = SunnahTimes(times)

        fun fmt(epochMs: Long): String {
            val zdt = Instant.ofEpochMilli(epochMs).atZone(zoneId)
            val hour24 = zdt.hour
            val minute = zdt.minute
            val suffix = if (hour24 < 12) "ص" else "م"
            val hour12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            val timeStr = String.format(Locale.US, "%02d:%02d", hour12, minute)
            return "${ArabicTextGuard.toArabicDigits(timeStr)} $suffix"
        }

        val fajrMs = times.fajr.toEpochMilliseconds()
        val sunriseMs = times.sunrise.toEpochMilliseconds()
        val dhuhrMs = times.dhuhr.toEpochMilliseconds()
        val asrMs = times.asr.toEpochMilliseconds()
        val maghribMs = times.maghrib.toEpochMilliseconds()
        val ishaMs = times.isha.toEpochMilliseconds()

        // Duha starts ~15 minutes after sunrise
        val duhaMs = sunriseMs + 15 * 60_000L
        val midnightMs = sunnah.middleOfTheNight.toEpochMilliseconds()
        val lastThirdMs = sunnah.lastThirdOfTheNight.toEpochMilliseconds()

        val rawList = listOf(
            PrayerTimeEntry(PrayerKey.FAJR, fajrMs, fmt(fajrMs), isObligatory = true),
            PrayerTimeEntry(PrayerKey.SUNRISE, sunriseMs, fmt(sunriseMs), isObligatory = false),
            PrayerTimeEntry(PrayerKey.DHUHR, dhuhrMs, fmt(dhuhrMs), isObligatory = true),
            PrayerTimeEntry(PrayerKey.ASR, asrMs, fmt(asrMs), isObligatory = true),
            PrayerTimeEntry(PrayerKey.MAGHRIB, maghribMs, fmt(maghribMs), isObligatory = true),
            PrayerTimeEntry(PrayerKey.ISHA, ishaMs, fmt(ishaMs), isObligatory = true)
        )

        val upcomingToday = rawList.firstOrNull { it.isObligatory && it.epochMillis > nowMillis }
        val nextPrayer = if (upcomingToday != null) {
            upcomingToday.copy(isNext = true)
        } else {
            // Compute tomorrow's Fajr
            val tomorrow = date.plusDays(1)
            val tomRamadan = method == PrayerCalcMethod.UMM_AL_QURA && hijriEngine.isRamadan(tomorrow, hijriOffsetDays)
            val tomParams = buildParameters(method, madhab, highLatitude, adjustments, tomRamadan)
            val tomTimes = PrayerTimes(coordinates, DateComponents(tomorrow.year, tomorrow.monthValue, tomorrow.dayOfMonth), tomParams)
            val tomFajrMs = tomTimes.fajr.toEpochMilliseconds()
            PrayerTimeEntry(PrayerKey.FAJR, tomFajrMs, fmt(tomFajrMs), isNext = true, isObligatory = true)
        }

        val markedList = rawList.map { entry ->
            entry.copy(isNext = upcomingToday != null && entry.prayer == upcomingToday.prayer)
        }

        val diffSec = ((nextPrayer.epochMillis - nowMillis) / 1000L).coerceAtLeast(0L)
        val hours = diffSec / 3600L
        val mins = (diffSec % 3600L) / 60L
        val secs = diffSec % 60L
        val countdown = String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)

        val qiblaBearing = Qibla(coordinates).direction

        return DailyPrayerSchedule(
            cityNameAr = cityNameAr,
            methodNameAr = method.labelAr,
            isRamadanUmmAlQuraAdjusted = isUmmAlQuraRamadan,
            prayers = markedList,
            nextPrayer = nextPrayer,
            countdownText = ArabicTextGuard.toArabicDigits(countdown),
            duhaStartFormatted = fmt(duhaMs),
            midnightFormatted = fmt(midnightMs),
            lastThirdFormatted = fmt(lastThirdMs),
            qiblaDirectionDegrees = qiblaBearing
        )
    }

    private fun buildParameters(
        method: PrayerCalcMethod,
        madhab: AsrMadhabOption,
        highLatitude: HighLatOption,
        adjustments: PrayerAdjustmentConfig,
        isUmmAlQuraRamadan: Boolean
    ): CalculationParameters {
        val base = when (method) {
            PrayerCalcMethod.UMM_AL_QURA -> CalculationMethod.UMM_AL_QURA.parameters
            PrayerCalcMethod.MWL -> CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters
            PrayerCalcMethod.EGYPTIAN -> CalculationMethod.EGYPTIAN.parameters
            PrayerCalcMethod.KARACHI -> CalculationMethod.KARACHI.parameters
            PrayerCalcMethod.ISNA -> CalculationMethod.NORTH_AMERICA.parameters
            PrayerCalcMethod.KUWAIT -> CalculationMethod.KUWAIT.parameters
            PrayerCalcMethod.QATAR -> CalculationMethod.QATAR.parameters
            PrayerCalcMethod.DUBAI -> CalculationMethod.DUBAI.parameters
            PrayerCalcMethod.TURKEY -> CalculationMethod.TURKEY.parameters
            PrayerCalcMethod.MALAYSIA -> CalculationMethod.SINGAPORE.parameters.copy(fajrAngle = 20.0, ishaAngle = 18.0)
            PrayerCalcMethod.INDONESIA -> CalculationMethod.SINGAPORE.parameters.copy(fajrAngle = 20.0, ishaAngle = 18.0)
        }

        val adhanMadhab = if (madhab == AsrMadhabOption.HANAFI) Madhab.HANAFI else Madhab.SHAFI
        val adhanHighLat = when (highLatitude) {
            HighLatOption.MIDDLE_OF_NIGHT -> HighLatitudeRule.MIDDLE_OF_THE_NIGHT
            HighLatOption.SEVENTH_OF_NIGHT -> HighLatitudeRule.SEVENTH_OF_THE_NIGHT
            HighLatOption.TWILIGHT_ANGLE -> HighLatitudeRule.TWILIGHT_ANGLE
        }

        val extraRamadanIsha = if (isUmmAlQuraRamadan) 30 else 0
        val prayerAdj = PrayerAdjustments(
            fajr = adjustments.fajr,
            sunrise = adjustments.sunrise,
            dhuhr = adjustments.dhuhr,
            asr = adjustments.asr,
            maghrib = adjustments.maghrib,
            isha = adjustments.isha + extraRamadanIsha
        )

        return base.copy(
            madhab = adhanMadhab,
            highLatitudeRule = adhanHighLat,
            prayerAdjustments = prayerAdj
        )
    }
}
