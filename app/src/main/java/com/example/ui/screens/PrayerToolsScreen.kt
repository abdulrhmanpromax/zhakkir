package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.ReminderRuleEntity
import com.example.domain.model.AdaptiveMode
import com.example.domain.model.AdhanVoiceCatalogItem
import com.example.domain.model.BuiltInTone
import com.example.domain.model.PrayerAlertMode
import com.example.domain.model.QiblaCompassState
import com.example.domain.model.ReligiousAudioTrack
import com.example.engine.ArabicTextGuard
import com.example.engine.ReligiousAudioCatalog
import com.example.ui.components.IosCollapsingTopBar
import com.example.ui.components.IosHairlineDivider
import com.example.ui.components.IosIconBadge
import com.example.ui.components.IosInsetGroupedCard
import com.example.ui.components.IosSegmentedControl
import com.example.ui.components.IosSwitch
import com.example.ui.components.TapticEngine
import com.example.ui.theme.LocalDhikrColors
import com.example.ui.viewmodel.DhikrAppViewModel
import com.example.worker.ExactAlarmScheduler
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun PrayerToolsScreen(
    viewModel: DhikrAppViewModel,
    hasNotificationPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onRequestLocalGps: () -> Unit,
    onPickCustomAudioForRule: (ReminderRuleEntity) -> Unit,
    onRequestImportBackup: () -> Unit
) {
    val context = LocalContext.current
    val colors = LocalDhikrColors.current
    val view = LocalView.current

    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val schedule by viewModel.prayerSchedule.collectAsStateWithLifecycle()
    val qibla by viewModel.qiblaState.collectAsStateWithLifecycle()
    val reminders by viewModel.reminderRules.collectAsStateWithLifecycle()
    val downloadProgress by viewModel.audioDownloadProgress.collectAsStateWithLifecycle()

    var selectedSegment by rememberSaveable { mutableIntStateOf(0) }
    var showCitySettingsSheet by remember { mutableStateOf(false) }
    var showZakatSheet by remember { mutableStateOf(false) }
    var showNamesSheet by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    LaunchedEffect(qibla.isAligned) {
        if (qibla.isAligned && qibla.hasHardwareSensor && !qibla.isInsideMakkah && selectedSegment == 0) {
            TapticEngine.confirm(view)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        IosCollapsingTopBar(title = "الصلاة والأدوات", collapsed = true)

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(top = 12.dp, bottom = 115.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                IosSegmentedControl(
                    options = listOf("الصلاة والقبلة", "الأذان والصوتيات", "الإعدادات"),
                    selectedIndex = selectedSegment,
                    onSelect = { selectedSegment = it }
                )
            }

            when (selectedSegment) {
                0 -> {
                    // Prayer Times Card with Country <- City button
                    item {
                        IosInsetGroupedCard(
                            title = "مواقيت الصلاة • ${prefs.countryNameAr} — ${schedule.cityNameAr}",
                            footer = "${schedule.methodNameAr}${if (schedule.isRamadanUmmAlQuraAdjusted) " • مطبّق تعديل العشاء في رمضان (+٣٠ د)" else ""}"
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "الصلاة القادمة: ${schedule.nextPrayer.prayer.nameAr}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colors.accent,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "متبقي ${schedule.countdownText}",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = colors.primaryText,
                                            maxLines = 1
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    OutlinedButton(
                                        onClick = { showCitySettingsSheet = true },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("open_city_prayer_settings")
                                    ) {
                                        Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = colors.accent)
                                        Spacer(Modifier.width(4.dp))
                                        Text("الدولة والمدينة", color = colors.primaryText, maxLines = 1)
                                    }
                                }

                                if (prefs.adaptiveMode == AdaptiveMode.HAID_NIFAS) {
                                    Surface(
                                        color = colors.purple.copy(alpha = 0.16f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            "وضع العذر الشرعي مفعّل: تم كتم تنبيهات الصلاة المفروضة مؤقتاً.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.purple,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }

                                IosHairlineDivider(0.dp)

                                schedule.prayers.forEachIndexed { idx, entry ->
                                    val alertMode = prefs.prayerAlerts[entry.prayer] ?: PrayerAlertMode.ADHAN
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(if (entry.isNext) colors.accent.copy(alpha = 0.09f) else Color.Transparent)
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(9.dp)
                                                    .clip(CircleShape)
                                                    .background(if (entry.isNext) colors.accent else colors.separator)
                                            )
                                            Text(
                                                text = entry.prayer.nameAr,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (entry.isNext) colors.accent else colors.primaryText
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text(
                                                text = entry.formattedTime,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = if (entry.isNext) FontWeight.Bold else FontWeight.Medium,
                                                color = colors.primaryText
                                            )
                                            if (entry.isObligatory) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = if (alertMode == PrayerAlertMode.OFF) colors.tertiaryBackground else colors.accent.copy(alpha = 0.16f),
                                                    modifier = Modifier
                                                        .clickable {
                                                            TapticEngine.tick(view)
                                                            val nextIdx = (PrayerAlertMode.entries.indexOf(alertMode) + 1) % PrayerAlertMode.entries.size
                                                            viewModel.setPrayerAlertMode(entry.prayer, PrayerAlertMode.entries[nextIdx])
                                                        }
                                                        .testTag("prayer_alert_${entry.prayer.key}")
                                                ) {
                                                    Text(
                                                        text = alertMode.labelAr,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (alertMode == PrayerAlertMode.OFF) colors.secondaryText else colors.accent,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (idx < schedule.prayers.lastIndex) IosHairlineDivider(16.dp)
                                }

                                IosHairlineDivider(0.dp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    SunnahTimePill("الضحى", schedule.duhaStartFormatted)
                                    SunnahTimePill("منتصف الليل", schedule.midnightFormatted)
                                    SunnahTimePill("الثلث الأخير", schedule.lastThirdFormatted)
                                }
                            }
                        }
                    }

                    // Direct Manual Prayer Minute Adjustments (-30 to +30 min for all 6 prayer times)
                    item {
                        val adj = prefs.prayerAdjustments
                        val hasAnyOffset = adj.fajr != 0 || adj.sunrise != 0 || adj.dhuhr != 0 ||
                            adj.asr != 0 || adj.maghrib != 0 || adj.isha != 0
                        IosInsetGroupedCard(
                            title = "تعديل أوقات الصلاة يدوياً بالدقائق (-٣٠ إلى +٣٠ د)",
                            footer = "عدّل أي وقت بالزيادة (+) أو النقصان (-) بالدقائق ليطابق تقويم مسجدك المحلي فوراً."
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    com.example.domain.model.PrayerKey.FAJR to adj.fajr,
                                    com.example.domain.model.PrayerKey.SUNRISE to adj.sunrise,
                                    com.example.domain.model.PrayerKey.DHUHR to adj.dhuhr,
                                    com.example.domain.model.PrayerKey.ASR to adj.asr,
                                    com.example.domain.model.PrayerKey.MAGHRIB to adj.maghrib,
                                    com.example.domain.model.PrayerKey.ISHA to adj.isha
                                ).forEachIndexed { idx, (key, mins) ->
                                    val timeFormatted = schedule.prayers.firstOrNull { it.prayer == key }?.formattedTime ?: ""
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = key.nameAr,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = colors.primaryText
                                            )
                                            Text(
                                                text = "الوقت الحالي: $timeFormatted",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.secondaryText
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    TapticEngine.tick(view)
                                                    viewModel.setPrayerAdjustment(key, (mins - 1).coerceIn(-30, 30))
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .height(44.dp)
                                                    .testTag("adj_minus_${key.key}")
                                            ) {
                                                Text("-١ د", fontWeight = FontWeight.Bold)
                                            }
                                            Text(
                                                text = if (mins > 0) "+${ArabicTextGuard.toArabicDigits(mins)} د" else "${ArabicTextGuard.toArabicDigits(mins)} د",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (mins != 0) colors.accent else colors.secondaryText,
                                                modifier = Modifier.width(54.dp),
                                                textAlign = TextAlign.Center
                                            )
                                            OutlinedButton(
                                                onClick = {
                                                    TapticEngine.tick(view)
                                                    viewModel.setPrayerAdjustment(key, (mins + 1).coerceIn(-30, 30))
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .height(44.dp)
                                                    .testTag("adj_plus_${key.key}")
                                            ) {
                                                Text("+١ د", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    if (idx < 5) IosHairlineDivider(0.dp)
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { showCitySettingsSheet = true },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Text("طريقة الحساب والمذهب", maxLines = 1)
                                    }
                                    if (hasAnyOffset) {
                                        OutlinedButton(
                                            onClick = {
                                                TapticEngine.confirm(view)
                                                viewModel.resetAllPrayerAdjustments()
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("reset_all_prayer_adj_btn")
                                        ) {
                                            Text("تصفير التعديلات (٠ د)", color = colors.destructive, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Qibla Compass Card
                    item {
                        QiblaCompassCard(qibla = qibla, cityName = schedule.cityNameAr)
                    }
                }

                1 -> {
                    // Notification & Exact Alarm Permission Status Cards
                    if (!hasNotificationPermission) {
                        item {
                            IosInsetGroupedCard {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    IosIconBadge(Icons.Rounded.NotificationsOff, colors.destructive)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("إذن الإشعارات مطلوب للتنبيه", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                                        Text("اسمح بالإشعارات لتصلك مواقيت الصلاة وتذكير الصلاة على النبي ﷺ.", style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                                    }
                                    Button(
                                        onClick = onRequestNotificationPermission,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.height(48.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                                    ) { Text("تفعيل") }
                                }
                            }
                        }
                    }

                    if (!ExactAlarmScheduler.canScheduleExactAlarms(context)) {
                        item {
                            IosInsetGroupedCard {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    IosIconBadge(Icons.Rounded.Alarm, colors.gold)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("تفعيل المنبّهات الدقيقة", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                                        Text("لضبط الأذان في ثوانيه الأولى بدقة تامة دون تأخير.", style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            try {
                                                context.startActivity(ExactAlarmScheduler.buildExactAlarmSettingsIntent(context))
                                            } catch (_: Exception) {}
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) { Text("السماح") }
                                }
                            }
                        }
                    }

                    // REAL ADHAN MANAGER (Download Once -> Works Offline Forever)
                    item {
                        IosInsetGroupedCard(
                            title = "أصوات الأذان الحقيقية (تُحفظ على جهازك وتعمل بدون إنترنت)",
                            footer = "استمع لأي أذان أو احفظه على جهازك ليعمل تلقائياً عند دخول وقت الصلاة بدون إنترنت."
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ReligiousAudioCatalog.adhanVoices.forEach { voice ->
                                    val isSelected = prefs.selectedAdhanVoiceId == voice.id
                                    val pct = downloadProgress[voice.id]
                                    val isCached = pct == 100
                                    val isDownloading = pct != null && pct in 1..99

                                    AdhanVoiceRowCard(
                                        voice = voice,
                                        isSelected = isSelected,
                                        isCachedOffline = isCached,
                                        downloadPercent = pct ?: 0,
                                        isDownloading = isDownloading,
                                        onPreview = {
                                            TapticEngine.tick(view)
                                            viewModel.previewAdhanVoice(voice)
                                        },
                                        onDownload = {
                                            TapticEngine.confirm(view)
                                            viewModel.downloadAdhanVoice(voice, selectAsActive = true)
                                        },
                                        onSelectActive = {
                                            TapticEngine.confirm(view)
                                            viewModel.selectAdhanVoice(voice)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // RELIGIOUS AUDIO HUB (تلاوات المنشاوي • الرقية • أذكار الصباح والمساء)
                    item {
                        IosInsetGroupedCard(
                            title = "مكتبة الصوتيات الدينية وتلاوات المنشاوي",
                            footer = "تعمل مع المشغل المصغر العائم أسفل الشاشة مع إمكانية الحفظ للاستماع بدون إنترنت."
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ReligiousAudioCatalog.audioTracks.forEach { track ->
                                    val pct = downloadProgress[track.id]
                                    val isCached = pct == 100 || track.remoteUrls.isEmpty()
                                    val isDownloading = pct != null && pct in 1..99

                                    ReligiousAudioTrackRow(
                                        track = track,
                                        isCachedOffline = isCached,
                                        isDownloading = isDownloading,
                                        onPlay = {
                                            TapticEngine.tick(view)
                                            viewModel.playReligiousTrack(track)
                                        },
                                        onDownload = {
                                            TapticEngine.confirm(view)
                                            viewModel.downloadReligiousTrack(track)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Pure Islamic Vocal Alert Phrases (Zero Musical Chimes)
                    item {
                        IosInsetGroupedCard(
                            title = "صيغ التنبيه الشرعية الصوتية (تكبير وصلاة على النبي ﷺ وذكر)",
                            footer = "تنبيهات صوتية شرعية خالصة بالتكبير والذكر بدون أي موسيقى أو رنين."
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                BuiltInTone.entries.forEach { tone ->
                                    val selected = prefs.defaultPrayerToneKey == tone.key && prefs.selectedAdhanLocalPath.isBlank()
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) colors.accent.copy(alpha = 0.14f) else colors.tertiaryBackground,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.setDefaultPrayerTone(tone) }
                                            .testTag("tone_${tone.key}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = null,
                                                tint = if (selected) colors.accent else colors.secondaryText
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(tone.labelAr, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                                                Text(tone.subtitleAr, style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                                            }
                                            IconButton(onClick = { viewModel.previewTone(tone) }) {
                                                Icon(Icons.Rounded.PlayArrow, contentDescription = "معاينة صوتية", tint = colors.accent)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Reminder Rules with Per-Reminder Custom MP3/M4A Audio Picker
                    item {
                        IosInsetGroupedCard(
                            title = "منبّه الصلاة على النبي ﷺ والأذكار",
                            footer = "يمكنك اختيار ملف صوتي ديني من جهازك لكل منبّه، أو استخدام صوت الذكر والتكبير الشرعي، أو إشعار صامت."
                        ) {
                            reminders.forEachIndexed { idx, rule ->
                                ReminderRuleItem(
                                    rule = rule,
                                    onToggle = { enabled -> viewModel.updateReminder(rule.copy(isEnabled = enabled)) },
                                    onUpdateInterval = { mins -> viewModel.updateReminder(rule.copy(intervalMinutes = mins)) },
                                    onToggleFridayBoost = { boost -> viewModel.updateReminder(rule.copy(fridayBoost = boost)) },
                                    onToggleSilentBanner = { silent -> viewModel.updateReminder(rule.copy(silentBannerOnly = silent)) },
                                    onPickCustomAudio = { onPickCustomAudioForRule(rule) },
                                    onClearCustomAudio = { viewModel.clearCustomAudioFromReminder(rule) },
                                    onPreviewAudio = { viewModel.previewReminderAudio(rule) }
                                )
                                if (idx < reminders.lastIndex) IosHairlineDivider(16.dp)
                            }
                        }
                    }

                    // Quiet Hours Card
                    item {
                        IosInsetGroupedCard(title = "ساعات الهدوء الليلي") {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("تفعيل ساعات الهدوء", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                                        Text(
                                            "تأجيل تذكيرات الفترة الدورية من ${ArabicTextGuard.toArabicDigits(prefs.quietStartHour)}:٠٠ إلى ${ArabicTextGuard.toArabicDigits(prefs.quietEndHour)}:٠٠",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.secondaryText
                                        )
                                    }
                                    IosSwitch(
                                        checked = prefs.quietHoursEnabled,
                                        onCheckedChange = { viewModel.setQuietHours(it, prefs.quietStartHour, prefs.quietEndHour) }
                                    )
                                }
                            }
                        }
                    }

                    // OEM Survival Helper Card
                    item {
                        OemSurvivalHelperCard(onRunTwoMinuteTest = { viewModel.scheduleTwoMinuteOemTest() })
                    }

                    // Modular Islamic Tools (Zakat Calculator + 99 Names)
                    if (prefs.showZakatCalculator || prefs.showAllahNames) {
                        item {
                            IosInsetGroupedCard(title = "أدوات إسلامية نافعة") {
                                if (prefs.showZakatCalculator) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showZakatSheet = true }
                                            .padding(16.dp)
                                            .testTag("open_zakat_tool"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        IosIconBadge(Icons.Rounded.Calculate, colors.green)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("حاسبة الزكاة الشاملة ومتابعة الحول", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                                            Text("النقد، الذهب والفضة، التجارة، الأسهم، الزروع، الأنعام + تذكير أم القرى", style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                                        }
                                    }
                                }
                                if (prefs.showZakatCalculator && prefs.showAllahNames) IosHairlineDivider(58.dp)
                                if (prefs.showAllahNames) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showNamesSheet = true }
                                            .padding(16.dp)
                                            .testTag("open_allah_names_tool"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        IosIconBadge(Icons.Rounded.AutoAwesome, colors.gold)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("أسماء الله الحسنى (٩٩ اسماً)", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                                            Text("معانيها المختصرة ومشاركة بطاقات دعوية أنيقة", style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    item {
                        SettingsTabSection(
                            prefs = prefs,
                            viewModel = viewModel,
                            onRequestImportBackup = onRequestImportBackup
                        )
                    }
                }
            }
        }
    }

    if (showCitySettingsSheet) {
        CityAndPrayerSettingsSheet(
            prefs = prefs,
            viewModel = viewModel,
            onRequestLocalGps = onRequestLocalGps,
            onDismiss = { showCitySettingsSheet = false }
        )
    }

    if (showZakatSheet) {
        ZakatCalculatorSheet(
            prefs = prefs,
            viewModel = viewModel,
            onDismiss = { showZakatSheet = false }
        )
    }

    if (showNamesSheet) {
        AllahNamesSheet(
            onShare = { viewModel.openShareStudio(it) },
            onDismiss = { showNamesSheet = false }
        )
    }
}

@Composable
private fun AdhanVoiceRowCard(
    voice: AdhanVoiceCatalogItem,
    isSelected: Boolean,
    isCachedOffline: Boolean,
    downloadPercent: Int,
    isDownloading: Boolean,
    onPreview: () -> Unit,
    onDownload: () -> Unit,
    onSelectActive: () -> Unit
) {
    val colors = LocalDhikrColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) colors.accent.copy(alpha = 0.14f) else colors.tertiaryBackground,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelectActive() }
            .testTag("adhan_voice_${voice.id}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = if (isSelected) colors.accent else colors.gold
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = voice.titleAr,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.primaryText
                    )
                    Text(
                        text = "${voice.muezzinAr} • ${voice.placeAr}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.secondaryText
                    )
                    if (isCachedOffline) {
                        Text(
                            text = "محفوظ بدون إنترنت ✓",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.green
                        )
                    }
                }

                // Preview Play button
                IconButton(
                    onClick = onPreview,
                    modifier = Modifier.testTag("preview_${voice.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "استماع للأذان",
                        tint = colors.accent
                    )
                }

                // Download for Offline / Cached indicator
                if (isDownloading) {
                    CircularProgressIndicator(
                        color = colors.accent,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(24.dp)
                    )
                } else if (isCachedOffline) {
                    Icon(
                        imageVector = Icons.Rounded.CloudDone,
                        contentDescription = "محفوظ بدون إنترنت",
                        tint = colors.green,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    IconButton(
                        onClick = onDownload,
                        modifier = Modifier.testTag("download_${voice.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDownload,
                            contentDescription = "حفظ للاستماع بدون إنترنت",
                            tint = colors.gold
                        )
                    }
                }
            }

            if (isDownloading) {
                LinearProgressIndicator(
                    progress = { (downloadPercent / 100f).coerceIn(0.05f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape),
                    color = colors.accent,
                    trackColor = colors.separator
                )
            }
        }
    }
}

@Composable
private fun ReligiousAudioTrackRow(
    track: ReligiousAudioTrack,
    isCachedOffline: Boolean,
    isDownloading: Boolean,
    onPlay: () -> Unit,
    onDownload: () -> Unit
) {
    val colors = LocalDhikrColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.tertiaryBackground,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPlay() }
            .testTag("audio_track_${track.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IosIconBadge(Icons.AutoMirrored.Rounded.VolumeUp, colors.accent)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.titleAr,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.primaryText
                )
                Text(
                    text = "${track.reciterAr} • ${track.categoryAr}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.secondaryText
                )
            }
            if (isDownloading) {
                CircularProgressIndicator(
                    color = colors.accent,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(22.dp)
                )
            } else if (isCachedOffline) {
                Icon(
                    imageVector = Icons.Rounded.CloudDone,
                    contentDescription = "محفوظ بدون إنترنت",
                    tint = colors.green,
                    modifier = Modifier.size(20.dp)
                )
            } else if (track.remoteUrls.isNotEmpty()) {
                IconButton(onClick = onDownload) {
                    Icon(
                        imageVector = Icons.Rounded.CloudDownload,
                        contentDescription = "حفظ للاستماع بدون إنترنت",
                        tint = colors.gold
                    )
                }
            }
            IconButton(onClick = onPlay) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "تشغيل",
                    tint = colors.accent
                )
            }
        }
    }
}

@Composable
private fun SunnahTimePill(label: String, time: String) {
    val colors = LocalDhikrColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
        Text(time, style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
    }
}

@Composable
private fun QiblaCompassCard(
    qibla: QiblaCompassState,
    cityName: String
) {
    val colors = LocalDhikrColors.current
    val smoothDial by animateFloatAsState(
        targetValue = -qibla.headingTrueNorth,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "qiblaDial"
    )
    val needleAngle by animateFloatAsState(
        targetValue = qibla.relativeAngle,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        label = "qiblaNeedle"
    )

    val footerText = if (qibla.isInsideMakkah) {
        "الموقع الحالي داخل حدود مكة المكرمة 🕋 ($cityName) • المسافة إلى الكعبة المشرفة: ${ArabicTextGuard.toArabicDigits(qibla.distanceKmToKaaba)} كم"
    } else {
        "زاوية القبلة من الشمال الحقيقي: ${ArabicTextGuard.toArabicDigits(qibla.qiblaBearing.roundToInt())}° • المسافة إلى الكعبة المشرفة: ${ArabicTextGuard.toArabicDigits(qibla.distanceKmToKaaba)} كم ($cityName)"
    }

    IosInsetGroupedCard(
        title = "بوصلة القبلة الذكية",
        footer = footerText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!qibla.isInsideMakkah && qibla.hasHardwareSensor && (qibla.needsCalibration || qibla.magneticInterference)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.gold.copy(alpha = 0.16f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = colors.gold, modifier = Modifier.size(20.dp))
                        Text(
                            text = if (qibla.magneticInterference)
                                "تم رصد تداخل مغناطيسي — ابتعد عن المعادن وحرّك الهاتف بشكل رقم 8 لمعايرة البوصلة."
                            else
                                "حرّك الهاتف في الهواء بشكل رقم 8 لمعايرة البوصلة بدقة عالية.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.primaryText
                        )
                    }
                }
            }

            Box(
                modifier = Modifier.size(210.dp),
                contentAlignment = Alignment.Center
            ) {
                val ringColor = if (qibla.isInsideMakkah || (qibla.isAligned && qibla.hasHardwareSensor)) colors.green else colors.separator
                val accentColor = if (qibla.isInsideMakkah || (qibla.isAligned && qibla.hasHardwareSensor)) colors.green else colors.gold
                val cardBg = colors.tertiaryBackground
                val tickColor = colors.secondaryText

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension / 2f - 10.dp.toPx()

                    drawCircle(color = cardBg, radius = radius, center = center)
                    drawCircle(
                        color = ringColor,
                        radius = radius,
                        center = center,
                        style = Stroke(width = if (qibla.isInsideMakkah || qibla.isAligned) 4.dp.toPx() else 2.dp.toPx())
                    )

                    rotate(degrees = if (qibla.hasHardwareSensor && !qibla.isInsideMakkah) smoothDial else 0f, pivot = center) {
                        for (deg in 0 until 360 step 15) {
                            val rad = Math.toRadians(deg.toDouble() - 90.0)
                            val major = deg % 90 == 0
                            val inner = radius - if (major) 14.dp.toPx() else 7.dp.toPx()
                            val start = Offset(
                                center.x + (inner * cos(rad)).toFloat(),
                                center.y + (inner * sin(rad)).toFloat()
                            )
                            val end = Offset(
                                center.x + ((radius - 2.dp.toPx()) * cos(rad)).toFloat(),
                                center.y + ((radius - 2.dp.toPx()) * sin(rad)).toFloat()
                            )
                            drawLine(
                                color = if (deg == 0) colors.destructive else tickColor.copy(alpha = if (major) 0.9f else 0.4f),
                                start = start,
                                end = end,
                                strokeWidth = if (major) 2.5.dp.toPx() else 1.2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    val displayAngle = when {
                        qibla.isInsideMakkah -> 0f
                        qibla.hasHardwareSensor -> needleAngle
                        else -> qibla.qiblaBearing
                    }
                    rotate(degrees = displayAngle, pivot = center) {
                        val path = Path().apply {
                            moveTo(center.x, center.y - radius + 20.dp.toPx())
                            lineTo(center.x - 12.dp.toPx(), center.y + 12.dp.toPx())
                            lineTo(center.x, center.y + 4.dp.toPx())
                            lineTo(center.x + 12.dp.toPx(), center.y + 12.dp.toPx())
                            close()
                        }
                        drawPath(path = path, color = accentColor)
                    }

                    drawCircle(color = accentColor, radius = 6.dp.toPx(), center = center)
                }
            }

            Text(
                text = when {
                    qibla.isInsideMakkah ->
                        "أنت في مكة المكرمة 🕋 — الكعبة المشرفة هي قبلة المسلمين"
                    !qibla.hasHardwareSensor ->
                        "هذا الجهاز لا يحتوي على مستشعر بوصلة — زاوية القبلة المحسوبة لمدينتك هي ${ArabicTextGuard.toArabicDigits(qibla.qiblaBearing.roundToInt())}° من الشمال الحقيقي"
                    qibla.isAligned ->
                        "أنت الآن باتجاه القبلة تماماً ✓"
                    else ->
                        "أدر الهاتف حتى يصطف السهم الذهبي مع الأعلى (${ArabicTextGuard.toArabicDigits(qibla.relativeAngle.roundToInt())}°)"
                },
                style = MaterialTheme.typography.titleMedium,
                color = if (qibla.isInsideMakkah || (qibla.isAligned && qibla.hasHardwareSensor)) colors.green else colors.primaryText,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ReminderRuleItem(
    rule: ReminderRuleEntity,
    onToggle: (Boolean) -> Unit,
    onUpdateInterval: (Int) -> Unit,
    onToggleFridayBoost: (Boolean) -> Unit,
    onToggleSilentBanner: (Boolean) -> Unit,
    onPickCustomAudio: () -> Unit,
    onClearCustomAudio: () -> Unit,
    onPreviewAudio: () -> Unit
) {
    val colors = LocalDhikrColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                IosIconBadge(
                    Icons.Rounded.NotificationsActive,
                    if (rule.isEnabled) colors.accent else colors.secondaryText
                )
                Column {
                    Text(rule.titleAr, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                    val scheduleLabel = if (rule.isIntervalBased) {
                        "كل ${ArabicTextGuard.toArabicDigits(rule.intervalMinutes)} دقيقة"
                    } else {
                        String.format(
                            java.util.Locale.US,
                            "%02d:%02d%s",
                            rule.fixedHour,
                            rule.fixedMinute,
                            if (rule.fridayOnly) " • الجمعة" else " • يومياً"
                        )
                    }
                    Text(scheduleLabel, style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                }
            }
            IosSwitch(checked = rule.isEnabled, onCheckedChange = onToggle)
        }

        if (rule.isIntervalBased && rule.isEnabled) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf(15, 30, 60, 120, 180)) { mins ->
                    FilterChip(
                        selected = rule.intervalMinutes == mins,
                        onClick = { onUpdateInterval(mins) },
                        label = { Text("${ArabicTextGuard.toArabicDigits(mins)} د") }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("مضاعفة التذكير يوم الجمعة", style = MaterialTheme.typography.bodyMedium, color = colors.secondaryText)
                IosSwitch(checked = rule.fridayBoost, onCheckedChange = onToggleFridayBoost)
            }
        }

        if (rule.isEnabled) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("بانر صامت فقط (دون صوت)", style = MaterialTheme.typography.bodyMedium, color = colors.secondaryText)
                IosSwitch(checked = rule.silentBannerOnly, onCheckedChange = onToggleSilentBanner)
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.tertiaryBackground,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.AudioFile, contentDescription = null, tint = colors.gold, modifier = Modifier.size(18.dp))
                    Text(
                        text = rule.customAudioName ?: "الصوت: ${BuiltInTone.fromKey(rule.builtInToneKey).labelAr}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.primaryText,
                        modifier = Modifier.weight(1f),
                        maxLines = 1
                    )
                    IconButton(onClick = onPreviewAudio, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "تجربة الصوت", tint = colors.accent, modifier = Modifier.size(18.dp))
                    }
                    OutlinedButton(
                        onClick = onPickCustomAudio,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        shape = CircleShape,
                        modifier = Modifier.testTag("pick_audio_${rule.key}")
                    ) {
                        Text("إضافة صوتي", style = MaterialTheme.typography.labelSmall)
                    }
                    if (!rule.customAudioPath.isNullOrBlank()) {
                        IconButton(onClick = onClearCustomAudio, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "إزالة الصوت المخصص", tint = colors.destructive, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
