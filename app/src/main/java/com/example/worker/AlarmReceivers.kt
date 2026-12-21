package com.example.worker

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.data.db.AppDatabase
import com.example.data.prefs.PreferencesRepository
import com.example.data.repository.DhikrRepository
import com.example.service.DhikrAudioService
import com.example.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Fires on single-shot AlarmManager trigger:
 * - Deduplicates via eventId in SharedPreferences
 * - Posts notification with quick action buttons
 * - Starts mediaPlayback foreground service if audible
 * - Immediately schedules the next single-shot alarm
 */
class ReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        val eventId = intent.getStringExtra(ExactAlarmScheduler.EXTRA_EVENT_ID) ?: "evt_${System.currentTimeMillis()}"

        val dedupPrefs = appContext.getSharedPreferences("dhikr_alarm_dedup", Context.MODE_PRIVATE)
        if (dedupPrefs.getString("last_event_id", null) == eventId) {
            pendingResult.finish()
            return
        }
        dedupPrefs.edit().putString("last_event_id", eventId).apply()

        val title = intent.getStringExtra(ExactAlarmScheduler.EXTRA_TITLE) ?: "تذكير ذَكِّر"
        val body = intent.getStringExtra(ExactAlarmScheduler.EXTRA_BODY) ?: "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ ﷺ"
        val spoken = intent.getStringExtra(ExactAlarmScheduler.EXTRA_SPOKEN_TEXT) ?: body
        val toneKey = intent.getStringExtra(ExactAlarmScheduler.EXTRA_TONE_KEY) ?: "tone_madinah_chime"
        val customPath = intent.getStringExtra(ExactAlarmScheduler.EXTRA_CUSTOM_AUDIO_PATH)
        val isPrayer = intent.getBooleanExtra(ExactAlarmScheduler.EXTRA_IS_PRAYER, false)
        val prayerBit = intent.getIntExtra(ExactAlarmScheduler.EXTRA_PRAYER_BIT, -1)
        val silentBanner = intent.getBooleanExtra(ExactAlarmScheduler.EXTRA_SILENT_BANNER, false)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = PreferencesRepository(appContext).getSnapshot()
                NotificationManagerHelper.showReminderNotification(
                    context = appContext,
                    notificationId = (eventId.hashCode() and 0x7FFF) + 1000,
                    title = title,
                    body = body,
                    isPrayer = isPrayer,
                    prayerBit = prayerBit,
                    silentBannerOnly = silentBanner,
                    channelVersion = prefs.soundChannelVersion,
                    toneKey = toneKey
                )

                if (!silentBanner) {
                    val svcIntent = Intent(appContext, DhikrAudioService::class.java).apply {
                        action = DhikrAudioService.ACTION_PLAY
                        putExtra(DhikrAudioService.EXTRA_TITLE, title)
                        putExtra(DhikrAudioService.EXTRA_SUBTITLE, body)
                        putExtra(DhikrAudioService.EXTRA_TONE_KEY, toneKey)
                        putExtra(DhikrAudioService.EXTRA_CUSTOM_PATH, customPath)
                        putExtra(DhikrAudioService.EXTRA_SPOKEN_TEXT, spoken)
                        putExtra(DhikrAudioService.EXTRA_RESPECT_SILENT, prefs.respectSilentMode)
                        putExtra(DhikrAudioService.EXTRA_SPEECH_RATE, prefs.speechRate)
                    }
                    try {
                        ContextCompat.startForegroundService(appContext, svcIntent)
                    } catch (_: Exception) {
                        // Safe guard if system restricts background FGS start
                    }
                }

                ExactAlarmScheduler.scheduleNextSingleShot(appContext)
                WidgetUpdater.updateAllWidgets(appContext)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

/**
 * Handles quick action buttons directly from notifications without opening the app:
 * - "صلّيت على النبي ﷺ (+1)" -> updates Room + all Glance widgets
 * - "تمّت الصلاة ✅" -> records prayer completion bit in Room + updates Glance widgets
 * - "إيقاف الصوت" -> stops DhikrAudioService cleanly
 */
class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        val notifId = intent.getIntExtra(NotificationManagerHelper.EXTRA_NOTIFICATION_ID, -1)
        when (intent.action) {
            NotificationManagerHelper.ACTION_STOP_AUDIO -> {
                appContext.stopService(Intent(appContext, DhikrAudioService::class.java))
                if (notifId > 0) NotificationManagerCompat.from(appContext).cancel(notifId)
            }
            NotificationManagerHelper.ACTION_SALAWAT_PLUS_ONE -> {
                val pr = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val repo = DhikrRepository(appContext, AppDatabase.getInstance(appContext))
                        repo.recordDailyActivity(addSalawat = 1)
                        WidgetUpdater.updateAllWidgets(appContext)
                        if (notifId > 0) NotificationManagerCompat.from(appContext).cancel(notifId)
                    } finally {
                        pr.finish()
                    }
                }
            }
            NotificationManagerHelper.ACTION_PRAYER_DONE -> {
                val bit = intent.getIntExtra(NotificationManagerHelper.EXTRA_PRAYER_BIT, -1)
                val pr = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        if (bit in 0..4) {
                            val repo = DhikrRepository(appContext, AppDatabase.getInstance(appContext))
                            repo.markPrayerCompletedBit(bit)
                            WidgetUpdater.updateAllWidgets(appContext)
                        }
                        if (notifId > 0) NotificationManagerCompat.from(appContext).cancel(notifId)
                    } finally {
                        pr.finish()
                    }
                }
            }
        }
    }
}

/**
 * Reschedules the single-shot alarm on BOOT_COMPLETED, TIME_SET, TIMEZONE_CHANGED,
 * MY_PACKAGE_REPLACED, and ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED.
 * Strictly NEVER starts DhikrAudioService from BOOT_COMPLETED (Android 14-17 compliance).
 */
class BootAndTimeChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val allowed = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED
        )
        if (action !in allowed) return
        val pr = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                ExactAlarmScheduler.scheduleNextSingleShot(appContext)
                WidgetUpdater.updateAllWidgets(appContext)
            } finally {
                pr.finish()
            }
        }
    }
}
