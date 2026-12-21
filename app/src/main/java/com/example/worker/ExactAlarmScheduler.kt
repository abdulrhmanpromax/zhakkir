package com.example.worker

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.example.MainActivity
import com.example.data.db.AppDatabase
import com.example.data.prefs.PreferencesRepository
import com.example.domain.model.AdaptiveMode
import com.example.domain.model.PrayerAlertMode
import com.example.domain.model.PrayerKey
import com.example.engine.HijriCalendarEngine
import com.example.engine.PrayerTimeEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Single-Shot Exact Alarm Engine compliant with Android 14-17 & Google Play policies:
 * - Uses SCHEDULE_EXACT_ALARM only (never USE_EXACT_ALARM).
 * - Checks alarmManager.canScheduleExactAlarms() and falls back gracefully to inexact alarm if denied.
 * - Uses AlarmManager.setAlarmClock() for ONLY the single nearest upcoming event, then chains the next on trigger.
 */
object ExactAlarmScheduler {

    private const val SINGLE_SHOT_REQUEST_CODE = 44001
    private const val TEST_TWO_MIN_REQUEST_CODE = 44099

    const val EXTRA_EVENT_ID = "extra_event_id"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_SPOKEN_TEXT = "extra_spoken_text"
    const val EXTRA_TONE_KEY = "extra_tone_key"
    const val EXTRA_CUSTOM_AUDIO_PATH = "extra_custom_audio_path"
    const val EXTRA_IS_PRAYER = "extra_is_prayer"
    const val EXTRA_PRAYER_BIT = "extra_prayer_bit"
    const val EXTRA_SILENT_BANNER = "extra_silent_banner"

    data class ScheduledCandidate(
        val triggerAtMillis: Long,
        val eventId: String,
        val title: String,
        val body: String,
        val spokenText: String,
        val toneKey: String,
        val customAudioPath: String?,
        val isPrayer: Boolean,
        val prayerBit: Int,
        val silentBannerOnly: Boolean
    )

    fun canScheduleExactAlarms(context: Context): Boolean {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            am.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun buildExactAlarmSettingsIntent(context: Context): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }

    suspend fun scheduleNextSingleShot(context: Context) = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val prefs = PreferencesRepository(appContext).getSnapshot()
        val db = AppDatabase.getInstance(appContext)
        val rules = db.reminderDao().getAllOnce()
        val hijri = HijriCalendarEngine(appContext)
        val prayerEngine = PrayerTimeEngine(hijri)

        val now = System.currentTimeMillis()
        val nowDateTime = LocalDateTime.now()
        val zone = ZoneId.systemDefault()
        val candidates = mutableListOf<ScheduledCandidate>()

        // 1. Obligatory Prayer Alerts (suppressed automatically in Haid & Nifas mode)
        if (prefs.adaptiveMode != AdaptiveMode.HAID_NIFAS) {
            val cityZone = com.example.domain.seed.CitiesAndNamesSeed.resolveZoneId(
                cityId = prefs.cityId,
                countryCode = prefs.countryCode,
                longitude = prefs.longitude
            )
            val todaySchedule = prayerEngine.computeSchedule(
                cityNameAr = prefs.cityNameAr,
                latitude = prefs.latitude,
                longitude = prefs.longitude,
                method = prefs.calcMethod,
                madhab = prefs.asrMadhab,
                highLatitude = prefs.highLatOption,
                adjustments = prefs.prayerAdjustments,
                hijriOffsetDays = prefs.hijriOffsetDays,
                nowMillis = now,
                zoneId = cityZone
            )
            val prayerOrder = listOf(PrayerKey.FAJR, PrayerKey.DHUHR, PrayerKey.ASR, PrayerKey.MAGHRIB, PrayerKey.ISHA)
            todaySchedule.prayers.filter { it.isObligatory }.forEach { entry ->
                val mode = prefs.prayerAlerts[entry.prayer] ?: PrayerAlertMode.ADHAN
                if (mode == PrayerAlertMode.OFF) return@forEach
                val leadMinutes = when (mode) {
                    PrayerAlertMode.PRE_15 -> 15
                    PrayerAlertMode.PRE_10 -> 10
                    PrayerAlertMode.PRE_5 -> 5
                    else -> 0
                }
                val triggerMs = entry.epochMillis - leadMinutes * 60_000L
                if (triggerMs > now + 5_000L) {
                    val bit = prayerOrder.indexOf(entry.prayer)
                    val title = if (leadMinutes > 0) {
                        "اقترب وقت صلاة ${entry.prayer.nameAr} (بعد $leadMinutes د)"
                    } else {
                        "حان الآن موعد صلاة ${entry.prayer.nameAr}"
                    }
                    val spokenAlertText = if (leadMinutes > 0) {
                        "اقْتَرَبَ وَقْتُ صَلَاةِ ${entry.prayer.nameAr}، اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ"
                    } else {
                        "اللَّهُ أَكْبَرُ اللَّهُ أَكْبَرُ، حَانَ الآنَ مَوْعِدُ صَلَاةِ ${entry.prayer.nameAr}، حَيَّ عَلَى الصَّلَاةِ، حَيَّ عَلَى الْفَلَاحِ"
                    }
                    val adhanFilePath = if (leadMinutes == 0 && mode == PrayerAlertMode.ADHAN) {
                        prefs.selectedAdhanLocalPath.takeIf { it.isNotBlank() && java.io.File(it).exists() }
                    } else {
                        null
                    }
                    candidates.add(
                        ScheduledCandidate(
                            triggerAtMillis = triggerMs,
                            eventId = "prayer_${entry.prayer.key}_${LocalDate.now(cityZone)}_$leadMinutes",
                            title = title,
                            body = "${prefs.cityNameAr} • ${entry.formattedTime}",
                            spokenText = spokenAlertText,
                            toneKey = prefs.defaultPrayerToneKey,
                            customAudioPath = adhanFilePath,
                            isPrayer = true,
                            prayerBit = bit,
                            silentBannerOnly = mode == PrayerAlertMode.SILENT_BANNER
                        )
                    )
                }
            }
        }

        // 2. Dhikr & Salawat Reminder Rules
        val isFriday = nowDateTime.dayOfWeek == DayOfWeek.FRIDAY
        rules.filter { it.isEnabled }.forEach { rule ->
            val triggerMs = if (rule.isIntervalBased) {
                val effectiveMinutes = if (rule.fridayBoost && isFriday) {
                    (rule.intervalMinutes / 2).coerceAtLeast(5)
                } else {
                    rule.intervalMinutes.coerceAtLeast(5)
                }
                var targetDt = nowDateTime.plusMinutes(effectiveMinutes.toLong())
                if (prefs.quietHoursEnabled && isInQuietHours(targetDt.hour, prefs.quietStartHour, prefs.quietEndHour)) {
                    targetDt = nextAfterQuietHours(targetDt, prefs.quietEndHour)
                }
                targetDt.atZone(zone).toInstant().toEpochMilli()
            } else {
                var targetDt = nowDateTime.withHour(rule.fixedHour.coerceIn(0, 23))
                    .withMinute(rule.fixedMinute.coerceIn(0, 59))
                    .withSecond(0)
                    .withNano(0)
                if (!targetDt.isAfter(nowDateTime)) {
                    targetDt = targetDt.plusDays(1)
                }
                if (rule.fridayOnly) {
                    while (targetDt.dayOfWeek != DayOfWeek.FRIDAY) {
                        targetDt = targetDt.plusDays(1)
                    }
                }
                targetDt.atZone(zone).toInstant().toEpochMilli()
            }

            if (triggerMs > now + 5_000L) {
                candidates.add(
                    ScheduledCandidate(
                        triggerAtMillis = triggerMs,
                        eventId = "rule_${rule.key}_${triggerMs / 60_000L}",
                        title = rule.titleAr,
                        body = rule.spokenTextAr,
                        spokenText = rule.spokenTextAr,
                        toneKey = rule.builtInToneKey,
                        customAudioPath = rule.customAudioPath,
                        isPrayer = false,
                        prayerBit = -1,
                        silentBannerOnly = rule.silentBannerOnly
                    )
                )
            }
        }

        val nearest = candidates.minByOrNull { it.triggerAtMillis }
        val am = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return@withContext
        if (nearest == null) {
            cancelScheduled(appContext, am)
            return@withContext
        }

        scheduleAlarmInternal(appContext, am, nearest, SINGLE_SHOT_REQUEST_CODE)
    }

    fun scheduleTwoMinuteLockscreenTest(context: Context, toneKey: String, customAudioPath: String?): Boolean {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        val triggerAt = System.currentTimeMillis() + 2 * 60_000L
        val candidate = ScheduledCandidate(
            triggerAtMillis = triggerAt,
            eventId = "oem_test_${triggerAt / 1000L}",
            title = "اختبار ثبات التنبيه في الخلفية ✅",
            body = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ ﷺ — وصل التنبيه بدقة والشاشة مقفلة.",
            spokenText = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
            toneKey = toneKey,
            customAudioPath = customAudioPath,
            isPrayer = false,
            prayerBit = -1,
            silentBannerOnly = false
        )
        scheduleAlarmInternal(context.applicationContext, am, candidate, TEST_TWO_MIN_REQUEST_CODE)
        return canScheduleExactAlarms(context)
    }

    private fun scheduleAlarmInternal(
        context: Context,
        am: AlarmManager,
        c: ScheduledCandidate,
        requestCode: Int
    ) {
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(EXTRA_EVENT_ID, c.eventId)
            putExtra(EXTRA_TITLE, c.title)
            putExtra(EXTRA_BODY, c.body)
            putExtra(EXTRA_SPOKEN_TEXT, c.spokenText)
            putExtra(EXTRA_TONE_KEY, c.toneKey)
            putExtra(EXTRA_CUSTOM_AUDIO_PATH, c.customAudioPath)
            putExtra(EXTRA_IS_PRAYER, c.isPrayer)
            putExtra(EXTRA_PRAYER_BIT, c.prayerBit)
            putExtra(EXTRA_SILENT_BANNER, c.silentBannerOnly)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val showIntent = PendingIntent.getActivity(
            context,
            requestCode + 1,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (canScheduleExactAlarms(context)) {
                am.setAlarmClock(AlarmManager.AlarmClockInfo(c.triggerAtMillis, showIntent), pi)
            } else {
                // Safe non-crashing inexact fallback when SCHEDULE_EXACT_ALARM is not granted
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, c.triggerAtMillis, pi)
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, c.triggerAtMillis, pi)
        }
    }

    private fun cancelScheduled(context: Context, am: AlarmManager) {
        val pi = PendingIntent.getBroadcast(
            context,
            SINGLE_SHOT_REQUEST_CODE,
            Intent(context, ReminderAlarmReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) am.cancel(pi)
    }

    private fun isInQuietHours(hour: Int, start: Int, end: Int): Boolean {
        return if (start <= end) hour in start until end else (hour >= start || hour < end)
    }

    private fun nextAfterQuietHours(dt: LocalDateTime, endHour: Int): LocalDateTime {
        var next = dt.withHour(endHour.coerceIn(0, 23)).withMinute(0).withSecond(0)
        if (!next.isAfter(dt)) next = next.plusDays(1)
        return next
    }
}
