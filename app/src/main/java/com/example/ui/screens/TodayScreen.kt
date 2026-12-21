package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.AdaptiveMode
import com.example.domain.model.MainTab
import com.example.domain.model.SalawatFormula
import com.example.domain.model.ShareCardPayload
import com.example.domain.seed.AdhkarAndRuqyahSeed
import com.example.engine.ArabicTextGuard
import com.example.ui.components.AppleFitnessRingsCanvas
import com.example.ui.components.IosCollapsingTopBar
import com.example.ui.components.IosHairlineDivider
import com.example.ui.components.IosIconBadge
import com.example.ui.components.IosInsetGroupedCard
import com.example.ui.components.NinetyDayConsistencyGrid
import com.example.ui.components.TapticEngine
import com.example.ui.theme.LocalDhikrColors
import com.example.ui.theme.LocalReadingScale
import com.example.ui.theme.LocalShowDiacritics
import com.example.ui.theme.LocalUseAmiri
import com.example.ui.theme.vocalizedArabicStyle
import com.example.ui.viewmodel.DhikrAppViewModel
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    viewModel: DhikrAppViewModel,
    hasNotificationPermission: Boolean,
    onRequestNotificationPermission: () -> Unit
) {
    val colors = LocalDhikrColors.current
    val readingScale = LocalReadingScale.current
    val useAmiri = LocalUseAmiri.current
    val showDiacritics = LocalShowDiacritics.current
    val view = LocalView.current

    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val hijri by viewModel.hijriDate.collectAsStateWithLifecycle()
    val schedule by viewModel.prayerSchedule.collectAsStateWithLifecycle()
    val logs by viewModel.recentDailyLogs.collectAsStateWithLifecycle()
    val qadaFasting by viewModel.qadaFasting.collectAsStateWithLifecycle()
    val dailyKhawater by viewModel.dailyKhawater.collectAsStateWithLifecycle()

    val listState = rememberLazyListState()
    val isCollapsed by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 70 } }

    var showAdaptiveSheet by remember { mutableStateOf(false) }
    var showRetroactiveSheet by remember { mutableStateOf(false) }

    val todayIso = remember { LocalDate.now().toString() }
    val todayLog = logs.firstOrNull { it.dateIso == todayIso }
    val salawatCount = todayLog?.salawatCount ?: 0
    val adhkarDone = todayLog?.adhkarCompleted ?: 0
    val quranPages = todayLog?.quranPagesRead ?: 0
    val streak = remember(logs) { viewModel.computeCurrentStreak(logs) }

    val hour = remember { LocalTime.now().hour }
    val greeting = when (hour) {
        in 4..11 -> "صباح الخير والبركة"
        in 12..16 -> "طاب يومك بذكر الله"
        in 17..20 -> "مساء الطمأنينة والسكينة"
        else -> "ليلة هادئة ومباركة"
    }
    val isGoldenFriday = remember { viewModel.isGoldenFridayWindow() }

    val dayOfYear = remember { LocalDate.now().dayOfYear }
    val dailyVerse = AdhkarAndRuqyahSeed.dailyWisdomVerses[dayOfYear % AdhkarAndRuqyahSeed.dailyWisdomVerses.size]
    val dailyHadith = AdhkarAndRuqyahSeed.dailyWisdomHadiths[dayOfYear % AdhkarAndRuqyahSeed.dailyWisdomHadiths.size]

    Column(modifier = Modifier.fillMaxSize().background(colors.background)) {
        IosCollapsingTopBar(title = "اليوم", collapsed = isCollapsed)
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(top = 12.dp, bottom = 100.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Large iOS Title + Greeting + Hijri & Gregorian + Quick Adaptive Mode Pill
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = hijri.formattedAr,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.accent
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = colors.cardBackground,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        val nextScale = if (prefs.fontScale >= 1.35f) 1.0f else (prefs.fontScale + 0.15f)
                                        viewModel.setFontScale(nextScale)
                                    }
                                    .testTag("quick_font_scale_pill")
                            ) {
                                Text(
                                    text = "حجم الخط أ+",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.gold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = colors.cardBackground,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { showAdaptiveSheet = true }
                                    .testTag("adaptive_mode_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = when (prefs.adaptiveMode) {
                                            AdaptiveMode.SENIORS -> Icons.Rounded.AccessibilityNew
                                            AdaptiveMode.HAID_NIFAS -> Icons.Rounded.Spa
                                            AdaptiveMode.TRAVELER -> Icons.Rounded.Flight
                                            AdaptiveMode.STANDARD -> Icons.Rounded.Tune
                                        },
                                        contentDescription = "تبديل وضع القراءة",
                                        tint = colors.accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = when (prefs.adaptiveMode) {
                                            AdaptiveMode.STANDARD -> "الأوضاع"
                                            AdaptiveMode.SENIORS -> "الخط الكبير"
                                            AdaptiveMode.HAID_NIFAS -> "العذر الشرعي"
                                            AdaptiveMode.TRAVELER -> "وضع السفر"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.primaryText
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "اليوم",
                        style = MaterialTheme.typography.displaySmall,
                        color = colors.primaryText
                    )
                    Text(
                        text = "$greeting  •  ${hijri.gregorianFormattedAr}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText
                    )

                    // Virtuous Days Auto-Badges
                    if (hijri.virtuousBadges.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            hijri.virtuousBadges.forEach { badge ->
                                Surface(
                                    shape = CircleShape,
                                    color = if (badge.isGolden) colors.gold.copy(alpha = 0.18f) else colors.accent.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = "✦ ${badge.titleAr}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (badge.isGolden) colors.gold else colors.accent,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Notification Permission polite banner if denied
            if (!hasNotificationPermission) {
                item {
                    IosInsetGroupedCard {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IosIconBadge(Icons.Rounded.NotificationsActive, colors.gold)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("تفعيل إشعارات الصلاة والذكر", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                                Text("اسمح بالإشعارات لتصلك تنبيهات الأذان والصلاة على النبي ﷺ.", style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                            }
                            TextButton(
                                onClick = onRequestNotificationPermission,
                                modifier = Modifier.testTag("grant_notif_btn")
                            ) {
                                Text("تفعيل", color = colors.accent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // SENIORS SIMPLE MODE: 4 Giant High-Contrast Accessible Cards
            if (prefs.adaptiveMode == AdaptiveMode.SENIORS) {
                item {
                    SeniorsSimpleDashboard(
                        nextPrayerLabel = "${schedule.nextPrayer.prayer.nameAr} • ${schedule.nextPrayer.formattedTime}",
                        onOpenSurah = { viewModel.jumpToSurah(it) },
                        onOpenQuran = { viewModel.selectTab(MainTab.QURAN) },
                        onOpenAdhkar = { viewModel.selectTab(MainTab.ADHKAR) },
                        onOpenPrayer = { viewModel.selectTab(MainTab.PRAYER_TOOLS) },
                        onExitSeniors = { viewModel.setAdaptiveMode(AdaptiveMode.STANDARD) }
                    )
                }
            } else {
                // HAID & NIFAS MODE CARD + QADA RAMADAN TRACKER
                if (prefs.adaptiveMode == AdaptiveMode.HAID_NIFAS) {
                    item {
                        HaidNifasContextualCard(
                            totalMissed = qadaFasting.totalDaysMissed,
                            completed = qadaFasting.daysCompleted,
                            onAddMissed = { viewModel.updateQadaFasting(missedDelta = 1) },
                            onSubMissed = { viewModel.updateQadaFasting(missedDelta = -1) },
                            onAddCompleted = { viewModel.updateQadaFasting(completedDelta = 1) },
                            onOpenMorningAdhkar = { viewModel.jumpToAdhkarCategory(AdhkarAndRuqyahSeed.CAT_MORNING) },
                            onOpenQuran = { viewModel.selectTab(MainTab.QURAN) }
                        )
                    }
                }

                // TRAVELER MODE FIQH CARD
                if (prefs.adaptiveMode == AdaptiveMode.TRAVELER) {
                    item {
                        TravelerFiqhCard(
                            cityName = prefs.cityNameAr,
                            onChangeCity = { viewModel.selectTab(MainTab.PRAYER_TOOLS) }
                        )
                    }
                }

                // APPLE LIVE ACTIVITY NEXT PRAYER CARD
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { viewModel.selectTab(MainTab.PRAYER_TOOLS) }
                            .testTag("live_prayer_card"),
                        shape = RoundedCornerShape(22.dp),
                        color = colors.cardBackground
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            colors.accent.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                                            colors.cardBackground
                                        )
                                    )
                                )
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    IosIconBadge(Icons.Rounded.Mosque, colors.accent)
                                    Column {
                                        Text(
                                            text = "الصلاة القادمة • ${schedule.cityNameAr}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.secondaryText
                                        )
                                        Text(
                                            text = "${schedule.nextPrayer.prayer.nameAr} (${schedule.nextPrayer.formattedTime})",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = colors.primaryText
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("متبقّي", style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
                                    Text(
                                        text = schedule.countdownText,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.accent
                                    )
                                }
                            }

                            IosHairlineDivider(startIndent = 0.dp)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                SunnahTimeChip("الضحى", schedule.duhaStartFormatted)
                                SunnahTimeChip("منتصف الليل", schedule.midnightFormatted)
                                SunnahTimeChip("الثلث الأخير", schedule.lastThirdFormatted)
                            }
                        }
                    }
                }

                // 3 CALM APPLE FITNESS RINGS + RETROACTIVE EDIT + 90-DAY GRID
                item {
                    IosInsetGroupedCard(
                        title = "إنجازك اليومي والالتزام",
                        footer = if (prefs.adaptiveMode == AdaptiveMode.HAID_NIFAS) {
                            "سلسلتك محفوظة ومجمّدة بلطف طوال أيام العذر الشرعي (${ArabicTextGuard.toArabicDigits(streak)} يوماً)."
                        } else {
                            "السلسلة الحالية: ${ArabicTextGuard.toArabicDigits(streak)} يوماً — الاستمرار الهادئ أحب إلى الله."
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                AppleFitnessRingsCanvas(
                                    quranProgress = quranPages.toFloat() / prefs.dailyQuranPagesGoal.coerceAtLeast(1),
                                    adhkarProgress = adhkarDone.toFloat() / 8f,
                                    salawatProgress = salawatCount.toFloat() / prefs.dailySalawatGoal.coerceAtLeast(1)
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    RingLegendRow("الورد القرآني", "${ArabicTextGuard.toArabicDigits(quranPages)} / ${ArabicTextGuard.toArabicDigits(prefs.dailyQuranPagesGoal)} ص", colors.green)
                                    RingLegendRow("الأذكار اليومية", "${ArabicTextGuard.toArabicDigits(adhkarDone)} / ٨", colors.blue)
                                    RingLegendRow("الصلاة على النبي ﷺ", "${ArabicTextGuard.toArabicDigits(salawatCount)} / ${ArabicTextGuard.toArabicDigits(prefs.dailySalawatGoal)}", colors.gold)
                                }
                            }

                            IosHairlineDivider(startIndent = 0.dp)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("خريطة الالتزام (آخر ٩٠ يوماً)", style = MaterialTheme.typography.labelLarge, color = colors.secondaryText)
                                TextButton(
                                    onClick = { showRetroactiveSheet = true },
                                    modifier = Modifier.testTag("retroactive_edit_btn")
                                ) {
                                    Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(16.dp), tint = colors.accent)
                                    Spacer(Modifier.width(4.dp))
                                    Text("تعديل أمس وقبل أمس", style = MaterialTheme.typography.labelMedium, color = colors.accent)
                                }
                            }
                            NinetyDayConsistencyGrid(logs = logs)
                        }
                    }
                }

                // SMART CONTEXTUAL TIME CARD + AUTOMATIC GOLDEN FRIDAY CARD
                item {
                    if (isGoldenFriday) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = colors.cardBackground
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(colors.gold.copy(alpha = 0.24f), colors.cardBackground)
                                        )
                                    )
                                    .border(1.dp, colors.gold.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = colors.gold)
                                    Text("نور الجمعة وسننها المباركة", style = MaterialTheme.typography.titleMedium, color = colors.gold)
                                }
                                Text(
                                    text = "الاغتسال والتطيّب والتبكير، قراءة سورة الكهف، تحرّي ساعة الاستجابة آخر العصر، والإكثار من الصلاة على النبي ﷺ.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.primaryText
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = { viewModel.jumpToSurah(18) },
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.gold),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.testTag("friday_kahf_btn")
                                    ) {
                                        Text("قراءة سورة الكهف", color = Color.Black, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.incrementSalawat(10) },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("+١٠ صلوات ﷺ", color = colors.gold)
                                    }
                                }
                            }
                        }
                    } else {
                        val (ctxTitle, ctxSub, targetCat) = when (hour) {
                            in 4..11 -> Triple("ورد الصباح الآن", "حصّن يومك بأذكار الصباح المأثورة", AdhkarAndRuqyahSeed.CAT_MORNING)
                            in 12..19 -> Triple("ورد المساء الآن", "اختم نهارك بالسكينة وأذكار المساء", AdhkarAndRuqyahSeed.CAT_EVENING)
                            else -> Triple("أذكار النوم", "نم على طمأنينة وحفظ وذكر لله", AdhkarAndRuqyahSeed.CAT_SLEEP)
                        }
                        IosInsetGroupedCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.jumpToAdhkarCategory(targetCat) }
                                    .padding(16.dp)
                                    .testTag("contextual_dhikr_card"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                IosIconBadge(Icons.Rounded.AutoStories, colors.blue)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ctxTitle, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                                    Text(ctxSub, style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                                }
                                Text("ابدأ", style = MaterialTheme.typography.labelLarge, color = colors.accent)
                            }
                        }
                    }
                }

                // ONE-TAP SALAWAT COUNTER CARD
                item {
                    IosInsetGroupedCard(title = "الصلاة على النبي ﷺ") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val willHitGoal = salawatCount + 1 == prefs.dailySalawatGoal
                                    if (willHitGoal) TapticEngine.confirm(view) else TapticEngine.tick(view)
                                    viewModel.incrementSalawat(1)
                                }
                                .padding(18.dp)
                                .testTag("salawat_tap_card"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = ArabicTextGuard.formatArabicDisplay(prefs.salawatFormula.textAr, showDiacritics),
                                style = vocalizedArabicStyle(useAmiri, readingScale, baseSp = 19f, bold = true),
                                color = colors.primaryText,
                                textAlign = TextAlign.Center
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = ArabicTextGuard.toArabicDigits(salawatCount),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = colors.gold
                                )
                                Text(
                                    text = "  /  ${ArabicTextGuard.toArabicDigits(prefs.dailySalawatGoal)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.secondaryText
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                            ) {
                                SalawatFormula.entries.forEach { formula ->
                                    val sel = formula == prefs.salawatFormula
                                    Surface(
                                        shape = CircleShape,
                                        color = if (sel) colors.gold.copy(alpha = 0.22f) else colors.tertiaryBackground,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable {
                                                TapticEngine.segment(view)
                                                viewModel.setSalawatFormula(formula)
                                            }
                                    ) {
                                        Text(
                                            text = formula.titleAr,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (sel) colors.gold else colors.secondaryText,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "المس البطاقة في أي مكان للعدّ (+١)",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.secondaryText
                            )
                        }
                    }
                }

                // DAILY RENEWED KHAWATER CARD ("خواطر إيمانية وقرآنية")
                dailyKhawater?.let { khawater ->
                    item {
                        IosInsetGroupedCard(title = "خواطر إيمانية وقرآنية • خاطرة اليوم") {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "✦ ${khawater.titleAr}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.gold
                                    )
                                    TextButton(
                                        onClick = { viewModel.jumpToKhawater() },
                                        modifier = Modifier.testTag("browse_all_khawater_btn")
                                    ) {
                                        Text("تصفح كل الخواطر", color = colors.accent, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                if (khawater.quoteAr.isNotBlank()) {
                                    Text(
                                        text = ArabicTextGuard.formatArabicDisplay(khawater.quoteAr, showDiacritics),
                                        style = vocalizedArabicStyle(useAmiri, readingScale, baseSp = 20f, bold = true),
                                        color = colors.accent
                                    )
                                }
                                Text(
                                    text = ArabicTextGuard.formatArabicDisplay(khawater.bodyAr, showDiacritics),
                                    style = vocalizedArabicStyle(useAmiri, readingScale, baseSp = 19f, bold = false),
                                    color = colors.primaryText
                                )
                                Text(
                                    text = "— ${khawater.sourceAr}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.gold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { viewModel.playKhawaterAudio(khawater) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                                        modifier = Modifier.testTag("today_khawater_listen_btn")
                                    ) {
                                        Text("استماع", fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val shareBody = if (khawater.quoteAr.isNotBlank()) {
                                                "${khawater.quoteAr}\n\n${khawater.bodyAr}"
                                            } else {
                                                khawater.bodyAr
                                            }
                                            viewModel.openShareStudio(
                                                ShareCardPayload(khawater.titleAr, shareBody, khawater.sourceAr)
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.testTag("today_khawater_share_btn")
                                    ) {
                                        Text("مشاركة كبطاقة أنيقة", color = colors.primaryText)
                                    }
                                }
                            }
                        }
                    }
                }

                // DAILY VERSE & DAILY AUTHENTIC HADITH WITH SHARE STUDIO
                item {
                    DailyWisdomCard(
                        title = dailyVerse.titleAr,
                        body = dailyVerse.bodyAr,
                        source = dailyVerse.sourceAr,
                        benefit = dailyVerse.benefitAr,
                        accent = colors.green,
                        onShare = {
                            viewModel.openShareStudio(
                                ShareCardPayload(dailyVerse.titleAr, dailyVerse.bodyAr, dailyVerse.sourceAr)
                            )
                        }
                    )
                }

                item {
                    DailyWisdomCard(
                        title = dailyHadith.titleAr,
                        body = dailyHadith.bodyAr,
                        source = dailyHadith.sourceAr,
                        benefit = dailyHadith.benefitAr,
                        accent = colors.blue,
                        onShare = {
                            viewModel.openShareStudio(
                                ShareCardPayload(dailyHadith.titleAr, dailyHadith.bodyAr, dailyHadith.sourceAr)
                            )
                        }
                    )
                }
            }
        }
    }

    // Adaptive Modes Bottom Sheet
    if (showAdaptiveSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAdaptiveSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.cardBackground
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp).navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("أوضاع القراءة والتيسير", style = MaterialTheme.typography.titleLarge, color = colors.primaryText)
                AdaptiveMode.entries.forEach { mode ->
                    val selected = prefs.adaptiveMode == mode
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                TapticEngine.confirm(view)
                                viewModel.setAdaptiveMode(mode)
                                showAdaptiveSheet = false
                            }
                            .testTag("adaptive_opt_${mode.key}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) colors.accent.copy(alpha = 0.16f) else colors.tertiaryBackground
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mode.labelAr, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                                Text(mode.subtitleAr, style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                            }
                            if (selected) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "مفعّل", tint = colors.accent)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }

    // Retroactive Yesterday & Day-Before Log Editor Sheet
    if (showRetroactiveSheet) {
        val yesterdayIso = remember { LocalDate.now().minusDays(1).toString() }
        val dayBeforeIso = remember { LocalDate.now().minusDays(2).toString() }
        var pickedOffset by remember { mutableIntStateOf(1) }
        val targetIso = if (pickedOffset == 1) yesterdayIso else dayBeforeIso
        val existing = logs.firstOrNull { it.dateIso == targetIso }
        var qPages by remember(targetIso) { mutableIntStateOf(existing?.quranPagesRead ?: 0) }
        var aDone by remember(targetIso) { mutableIntStateOf(existing?.adhkarCompleted ?: 0) }
        var sCount by remember(targetIso) { mutableIntStateOf(existing?.salawatCount ?: 0) }

        ModalBottomSheet(
            onDismissRequest = { showRetroactiveSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.cardBackground
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp).navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("تسجيل المهام بأثر رجعي", style = MaterialTheme.typography.titleLarge, color = colors.primaryText)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { pickedOffset = 1 },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (pickedOffset == 1) colors.accent.copy(alpha = 0.16f) else Color.Transparent
                        )
                    ) { Text("أمس ($yesterdayIso)", color = colors.primaryText) }
                    OutlinedButton(
                        onClick = { pickedOffset = 2 },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (pickedOffset == 2) colors.accent.copy(alpha = 0.16f) else Color.Transparent
                        )
                    ) { Text("قبل أمس ($dayBeforeIso)", color = colors.primaryText) }
                }

                StepperRow("صفحات القرآن", qPages, onDec = { qPages = (qPages - 1).coerceAtLeast(0) }, onInc = { qPages += 1 })
                StepperRow("أذكار منجزة", aDone, onDec = { aDone = (aDone - 1).coerceAtLeast(0) }, onInc = { aDone += 1 })
                StepperRow("الصلاة على النبي ﷺ", sCount, onDec = { sCount = (sCount - 10).coerceAtLeast(0) }, onInc = { sCount += 10 })

                Button(
                    onClick = {
                        viewModel.updateRetroactiveDay(targetIso, qPages, aDone, sCount)
                        showRetroactiveSheet = false
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                ) {
                    Text("حفظ التعديل", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun SeniorsSimpleDashboard(
    nextPrayerLabel: String,
    onOpenSurah: (Int) -> Unit,
    onOpenQuran: () -> Unit,
    onOpenAdhkar: () -> Unit,
    onOpenPrayer: () -> Unit,
    onExitSeniors: () -> Unit
) {
    val colors = LocalDhikrColors.current
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 4 Giant Accessible Cards
        SeniorsGiantCard("المصحف الشريف", "اضغط لقراءة القرآن الكريم بخط كبير وواضح", Icons.Rounded.MenuBook, colors.green, onOpenQuran)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(18 to "الكهف", 36 to "يس", 67 to "الملك").forEach { (num, name) ->
                Button(
                    onClick = { onOpenSurah(num) },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.cardBackground)
                ) {
                    Text("سورة $name", color = colors.primaryText, fontWeight = FontWeight.Bold)
                }
            }
        }
        SeniorsGiantCard("الأذكار اليومية", "أذكار الصباح والمساء والنوم بخط مريح", Icons.Rounded.AutoStories, colors.blue, onOpenAdhkar)
        SeniorsGiantCard("مواقيت الصلاة", "القادمة: $nextPrayerLabel", Icons.Rounded.Mosque, colors.gold, onOpenPrayer)
        SeniorsGiantCard("اتجاه القبلة", "بوصلة واضحة لتحديد اتجاه الكعبة المشرفة", Icons.Rounded.Explore, colors.purple, onOpenPrayer)

        OutlinedButton(
            onClick = onExitSeniors,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("العودة إلى الوضع القياسي", color = colors.accent)
        }
    }
}

@Composable
private fun SeniorsGiantCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    val colors = LocalDhikrColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .semantics { contentDescription = "$title، $subtitle" },
        shape = RoundedCornerShape(22.dp),
        color = colors.cardBackground
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(tint),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = colors.primaryText)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.secondaryText)
            }
        }
    }
}

@Composable
private fun HaidNifasContextualCard(
    totalMissed: Int,
    completed: Int,
    onAddMissed: () -> Unit,
    onSubMissed: () -> Unit,
    onAddCompleted: () -> Unit,
    onOpenMorningAdhkar: () -> Unit,
    onOpenQuran: () -> Unit
) {
    val colors = LocalDhikrColors.current
    val remaining = (totalMissed - completed).coerceAtLeast(0)
    IosInsetGroupedCard(title = "وضع العذر الشرعي • الطاعات المشروعة والقضاء") {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "تم إيقاف تنبيهات الصلاة وتجميد سلاسل الإنجاز دون تصفير، وإخفاء أذكار دبر الصلوات. يمكنك المداومة على أذكار الصباح والمساء والنوم والدعاء والصدقة والتفسير وقراءة القرآن من شاشة الهاتف دون مس المصحف الورقي.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.primaryText
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onOpenMorningAdhkar, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = colors.purple)) {
                    Text("أذكارك المشروعة")
                }
                OutlinedButton(onClick = onOpenQuran, shape = RoundedCornerShape(12.dp)) {
                    Text("قراءة وتفسير", color = colors.primaryText)
                }
            }
            IosHairlineDivider(startIndent = 0.dp)
            Text("متتبع قضاء صيام رمضان (القضاء للصيام لا للصلاة)", style = MaterialTheme.typography.titleMedium, color = colors.gold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("أيام الإفطار: ${ArabicTextGuard.toArabicDigits(totalMissed)} • المتبقي للقضاء: ${ArabicTextGuard.toArabicDigits(remaining)}", style = MaterialTheme.typography.bodyMedium, color = colors.primaryText)
                Row {
                    IconButton(onClick = onSubMissed) { Icon(Icons.Rounded.Remove, contentDescription = "إنقاص", tint = colors.secondaryText) }
                    IconButton(onClick = onAddMissed) { Icon(Icons.Rounded.Add, contentDescription = "إضافة يوم", tint = colors.gold) }
                }
            }
            if (remaining > 0) {
                Button(
                    onClick = onAddCompleted,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.green)
                ) {
                    Text("سجّلت قضاء يوم واحد (+١)", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TravelerFiqhCard(cityName: String, onChangeCity: () -> Unit) {
    val colors = LocalDhikrColors.current
    IosInsetGroupedCard(title = "وضع السفر • فقه القصر والجمع") {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("• مسافة السفر: نحو ٨٠–٨٣ كم أو ما يُعدّ سفراً في العرف.", style = MaterialTheme.typography.bodyMedium, color = colors.primaryText)
            Text("• القصر: تُقصر الصلاة الرباعية (الظهر، العصر، العشاء) ركعتين، وتبقى الفجر ركعتين والمغرب ثلاثاً.", style = MaterialTheme.typography.bodyMedium, color = colors.primaryText)
            Text("• الجمع: يجوز جمع التقديم أو التأخير بين (الظهر والعصر) وبين (المغرب والعشاء).", style = MaterialTheme.typography.bodyMedium, color = colors.primaryText)
            Text("• تنبيه مهم: يجب الإتمام (٤ ركعات) عند الصلاة خلف إمام مقيم.", style = MaterialTheme.typography.bodyMedium, color = colors.gold)
            Button(
                onClick = onChangeCity,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.blue)
            ) {
                Text("تحديث مواقيت الوجهة (الحالية: $cityName)")
            }
        }
    }
}

@Composable
private fun SunnahTimeChip(label: String, time: String) {
    val colors = LocalDhikrColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
        Text(time, style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
    }
}

@Composable
private fun RingLegendRow(label: String, value: String, color: Color) {
    val colors = LocalDhikrColors.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.bodySmall, color = colors.secondaryText, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
    }
}

@Composable
private fun DailyWisdomCard(
    title: String,
    body: String,
    source: String,
    benefit: String,
    accent: Color,
    onShare: () -> Unit
) {
    val colors = LocalDhikrColors.current
    val scale = LocalReadingScale.current
    val useAmiri = LocalUseAmiri.current
    IosInsetGroupedCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = accent)
                IconButton(onClick = onShare, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.Share, contentDescription = "مشاركة كبطاقة فخمة", tint = colors.secondaryText, modifier = Modifier.size(18.dp))
                }
            }
            Text(
                text = body,
                style = vocalizedArabicStyle(useAmiri, scale, baseSp = 20f, bold = false),
                color = colors.primaryText
            )
            Text(benefit, style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
            Text("— $source", style = MaterialTheme.typography.labelSmall, color = accent)
        }
    }
}

@Composable
private fun StepperRow(label: String, value: Int, onDec: () -> Unit, onInc: () -> Unit) {
    val colors = LocalDhikrColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = colors.primaryText)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconButton(onClick = onDec) { Icon(Icons.Rounded.Remove, contentDescription = "إنقاص", tint = colors.secondaryText) }
            Text(ArabicTextGuard.toArabicDigits(value), style = MaterialTheme.typography.titleMedium, color = colors.accent)
            IconButton(onClick = onInc) { Icon(Icons.Rounded.Add, contentDescription = "زيادة", tint = colors.accent) }
        }
    }
}
