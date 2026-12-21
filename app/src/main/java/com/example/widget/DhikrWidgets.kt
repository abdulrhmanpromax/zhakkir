package com.example.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.data.db.AppDatabase
import com.example.data.prefs.PreferencesRepository
import com.example.data.repository.DhikrRepository
import com.example.engine.ArabicTextGuard
import com.example.engine.HijriCalendarEngine
import com.example.engine.PrayerTimeEngine
import java.time.LocalDate
import java.time.LocalTime

/**
 * Widget 1: Next Prayer Time + Deterministic Umm Al-Qura Hijri Date.
 */
class NextPrayerWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = PreferencesRepository(context).getSnapshot()
        val hijriEngine = HijriCalendarEngine(context)
        val hijri = hijriEngine.getHijriDate(manualOffsetDays = prefs.hijriOffsetDays)
        val cityZone = com.example.domain.seed.CitiesAndNamesSeed.resolveZoneId(
            cityId = prefs.cityId,
            countryCode = prefs.countryCode,
            longitude = prefs.longitude
        )
        val schedule = PrayerTimeEngine(hijriEngine).computeSchedule(
            cityNameAr = prefs.cityNameAr,
            latitude = prefs.latitude,
            longitude = prefs.longitude,
            method = prefs.calcMethod,
            madhab = prefs.asrMadhab,
            highLatitude = prefs.highLatOption,
            adjustments = prefs.prayerAdjustments,
            hijriOffsetDays = prefs.hijriOffsetDays,
            zoneId = cityZone
        )

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(Color(0xFF1C1C1E))
                    .cornerRadius(20.dp)
                    .padding(14.dp)
                    .clickable(actionStartActivity<MainActivity>()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = hijri.formattedAr,
                    style = TextStyle(color = ColorProvider(Color(0xFFFF9F0A)), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                )
                Spacer(GlanceModifier.height(4.dp))
                Text(
                    text = "الصلاة القادمة: ${schedule.nextPrayer.prayer.nameAr}",
                    style = TextStyle(color = ColorProvider(Color.White), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                )
                Spacer(GlanceModifier.height(4.dp))
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "${schedule.cityNameAr}  •  ${schedule.nextPrayer.formattedTime}",
                        style = TextStyle(color = ColorProvider(Color(0xFF30D158)), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    )
                }
            }
        }
    }
}

class NextPrayerWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NextPrayerWidget()
}

/**
 * Widget 2: Interactive One-Tap Salawat (+1) Counter Widget.
 */
class IncrementSalawatWidgetAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val repo = DhikrRepository(context.applicationContext, AppDatabase.getInstance(context.applicationContext))
        repo.recordDailyActivity(addSalawat = 1)
        WidgetUpdater.updateAllWidgets(context.applicationContext)
    }
}

class SalawatCounterWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = PreferencesRepository(context).getSnapshot()
        val db = AppDatabase.getInstance(context)
        val todayLog = db.dailyLogDao().getDayOnce(LocalDate.now().toString())
        val count = todayLog?.salawatCount ?: 0

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(Color(0xFF0A1F1C))
                    .cornerRadius(20.dp)
                    .padding(14.dp)
                    .clickable(actionRunCallback<IncrementSalawatWidgetAction>()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "صلِّ على النبي ﷺ",
                    style = TextStyle(color = ColorProvider(Color(0xFFFF9F0A)), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                )
                Spacer(GlanceModifier.height(4.dp))
                Text(
                    text = ArabicTextGuard.toArabicDigits(count),
                    style = TextStyle(color = ColorProvider(Color.White), fontSize = 30.sp, fontWeight = FontWeight.Bold)
                )
                Spacer(GlanceModifier.height(2.dp))
                Text(
                    text = "الهدف ${ArabicTextGuard.toArabicDigits(prefs.dailySalawatGoal)} • المس (+١)",
                    style = TextStyle(color = ColorProvider(Color(0xFF30D158)), fontSize = 11.sp)
                )
            }
        }
    }
}

class SalawatCounterWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SalawatCounterWidget()
}

/**
 * Widget 3: Contextual Time-of-Day Dhikr Widget.
 */
class ContextualDhikrWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val hour = LocalTime.now().hour
        val (badge, text) = when (hour) {
            in 4..11 -> "أذكار الصباح" to "أَصْبَحْنَا وَأَصْبَحَ المُلْكُ لِلَّهِ، وَالحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ."
            in 12..19 -> "أذكار المساء" to "أَمْسَيْنَا وَأَمْسَى المُلْكُ لِلَّهِ، وَالحَمْدُ لِلَّهِ، أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ."
            else -> "أذكار النوم" to "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا • سُبْحَانَ اللَّهِ ٣٣، الحَمْدُ لِلَّهِ ٣٣، اللَّهُ أَكْبَرُ ٣٤."
        }

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(Color(0xFF1C1C1E))
                    .cornerRadius(20.dp)
                    .padding(14.dp)
                    .clickable(actionStartActivity<MainActivity>()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "ذَكِّر • $badge",
                    style = TextStyle(color = ColorProvider(Color(0xFF30D158)), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                )
                Spacer(GlanceModifier.height(6.dp))
                Text(
                    text = text,
                    style = TextStyle(color = ColorProvider(Color.White), fontSize = 14.sp)
                )
            }
        }
    }
}

class ContextualDhikrWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ContextualDhikrWidget()
}

object WidgetUpdater {
    suspend fun updateAllWidgets(context: Context) {
        try {
            NextPrayerWidget().updateAll(context)
            SalawatCounterWidget().updateAll(context)
            ContextualDhikrWidget().updateAll(context)
        } catch (_: Exception) {
            // Safely ignored if no widgets placed
        }
    }
}
