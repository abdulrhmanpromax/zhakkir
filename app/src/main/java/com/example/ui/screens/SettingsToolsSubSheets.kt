package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.prefs.UserPreferences
import com.example.domain.model.AccentOption
import com.example.domain.model.AdaptiveMode
import com.example.domain.model.AsrMadhabOption
import com.example.domain.model.DarkTone
import com.example.domain.model.HighLatOption
import com.example.domain.model.PrayerCalcMethod
import com.example.domain.model.PrayerKey
import com.example.domain.model.ShareCardPayload
import com.example.domain.model.ThemeMode
import com.example.domain.model.ZakatInput
import com.example.domain.seed.CitiesAndNamesSeed
import com.example.engine.ArabicTextGuard
import com.example.engine.ZakatCalculatorEngine
import com.example.ui.components.IosHairlineDivider
import com.example.ui.components.IosIconBadge
import com.example.ui.components.IosInsetGroupedCard
import com.example.ui.components.IosSegmentedControl
import com.example.ui.components.IosSlider
import com.example.ui.components.IosSwitch
import com.example.ui.components.TapticEngine
import com.example.ui.theme.LocalDhikrColors
import com.example.ui.theme.vocalizedArabicStyle
import com.example.ui.viewmodel.DhikrAppViewModel
import java.util.Locale

@Composable
fun OemSurvivalHelperCard(
    onRunTwoMinuteTest: () -> Unit
) {
    val context = LocalContext.current
    val colors = LocalDhikrColors.current
    val manufacturer = remember { Build.MANUFACTURER.orEmpty().lowercase(Locale.US) }

    val (oemTitle, oemSteps) = remember(manufacturer) {
        when {
            manufacturer.contains("xiaomi") || manufacturer.contains("redmi") || manufacturer.contains("poco") ->
                "إعدادات ثبات التنبيهات (Xiaomi / HyperOS)" to
                    "١. افتح معلومات التطبيق > التشغيل التلقائي (Autostart) وفعّله.\n٢. اختر موفر البطارية > بدون قيود (No restrictions) لضمان عمل الأذان والتذكير بالشاشة المقفلة."
            manufacturer.contains("samsung") ->
                "إعدادات ثبات التنبيهات (Samsung / One UI)" to
                    "١. افتح معلومات التطبيق > البطارية > اختر «غير مقيد» (Unrestricted).\n٢. تأكد من استثناء «ذَكِّر» من قائمة التطبيقات الساكنة في العناية بالجهاز."
            manufacturer.contains("huawei") || manufacturer.contains("honor") ->
                "إعدادات ثبات التنبيهات (Huawei / Honor)" to
                    "١. افتح معلومات التطبيق > البطارية > تشغيل التطبيق.\n٢. أوقف الإدارة التلقائية وفعّل «التشغيل التلقائي» و«التشغيل في الخلفية»."
            manufacturer.contains("oppo") || manufacturer.contains("realme") || manufacturer.contains("oneplus") ->
                "إعدادات ثبات التنبيهات (Oppo / Realme / OnePlus)" to
                    "١. افتح معلومات التطبيق > استخدام البطارية.\n٢. فعّل «السماح بالنشاط في الخلفية» و«السماح بالتشغيل التلقائي»."
            else ->
                "إعدادات ثبات التنبيهات في الخلفية" to
                    "لضمان وصول الأذان وتذكير الصلاة على النبي ﷺ بدقة أثناء قفل الشاشة، يُنصح بضبط البطارية للتطبيق على «غير مقيد» من صفحة معلومات التطبيق."
        }
    }

    IosInsetGroupedCard(title = "مساعد ثبات المنبّهات في الخلفية") {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IosIconBadge(Icons.Rounded.BatteryAlert, colors.gold)
                Text(oemTitle, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
            }
            Text(oemSteps, style = MaterialTheme.typography.bodyMedium, color = colors.secondaryText)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        // Compliant: opens standard App Details Settings (NEVER ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.parse("package:${context.packageName}")
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        try { context.startActivity(intent) } catch (_: Exception) {}
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("oem_app_settings_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("إعدادات التطبيق", color = colors.primaryText)
                }
                Button(
                    onClick = onRunTwoMinuteTest,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("oem_two_min_test_btn"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                ) {
                    Text("اختبار بعد دقيقتين", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsTabSection(
    prefs: UserPreferences,
    viewModel: DhikrAppViewModel,
    onRequestImportBackup: () -> Unit
) {
    val context = LocalContext.current
    val colors = LocalDhikrColors.current
    val view = LocalView.current
    val activeVoiceLabel by viewModel.activeArabicVoiceLabel.collectAsStateWithLifecycle()
    var showPrivacyPolicySheet by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Adaptive Modes
        IosInsetGroupedCard(
            title = "أوضاع القراءة والتيسير",
            footer = "يغيّر التطبيق أسلوب العرض والتنبيهات تلقائياً بما يناسب حالك بخصوصية تامة."
        ) {
            AdaptiveMode.entries.forEachIndexed { idx, mode ->
                val selected = prefs.adaptiveMode == mode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            TapticEngine.segment(view)
                            viewModel.setAdaptiveMode(mode)
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("adaptive_mode_${mode.key}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IosIconBadge(
                        Icons.Rounded.AccessibilityNew,
                        when (mode) {
                            AdaptiveMode.STANDARD -> colors.blue
                            AdaptiveMode.SENIORS -> colors.green
                            AdaptiveMode.HAID_NIFAS -> colors.purple
                            AdaptiveMode.TRAVELER -> colors.gold
                        }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mode.labelAr, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                        Text(mode.subtitleAr, style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                    }
                    if (selected) {
                        Icon(Icons.Rounded.Check, contentDescription = "مفعّل", tint = colors.accent)
                    }
                }
                if (idx < AdaptiveMode.entries.lastIndex) IosHairlineDivider(58.dp)
            }
        }

        // 2. Appearance & Typography
        IosInsetGroupedCard(title = "المظهر والخطوط") {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IosIconBadge(Icons.Rounded.DarkMode, colors.purple)
                    Text("الوضع اللوني", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                }
                IosSegmentedControl(
                    options = ThemeMode.entries.map { it.labelAr },
                    selectedIndex = ThemeMode.entries.indexOf(prefs.themeMode),
                    onSelect = { viewModel.setThemeMode(ThemeMode.entries[it]) }
                )

                Text("درجة الفحمي (للوضع الداكن):", style = MaterialTheme.typography.labelLarge, color = colors.secondaryText)
                IosSegmentedControl(
                    options = DarkTone.entries.map { it.labelAr },
                    selectedIndex = DarkTone.entries.indexOf(prefs.darkTone),
                    onSelect = { viewModel.setDarkTone(DarkTone.entries[it]) }
                )

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IosIconBadge(Icons.Rounded.Palette, colors.accent)
                    Text("اللون التفاعلي:", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AccentOption.entries.forEach { opt ->
                        val c = Color(if (colors.isDark) opt.darkHex else opt.lightHex)
                        val selected = prefs.accentOption == opt
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable {
                                    TapticEngine.tick(view)
                                    viewModel.setAccent(opt)
                                }
                                .padding(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .then(if (selected) Modifier.border(2.5.dp, colors.primaryText, CircleShape) else Modifier),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(opt.labelAr, style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
                        }
                    }
                }

                IosHairlineDivider(0.dp)

                // Font Scale with live vocalized preview
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IosIconBadge(Icons.Rounded.FormatSize, colors.blue)
                        Text("حجم الخط", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                    }
                    Text("${ArabicTextGuard.toArabicDigits((prefs.fontScale * 100).toInt())}%", style = MaterialTheme.typography.labelLarge, color = colors.accent)
                }
                IosSlider(
                    value = prefs.fontScale,
                    onValueChange = { viewModel.setFontScale(it) },
                    valueRange = 0.85f..1.65f
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.tertiaryBackground,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = ArabicTextGuard.formatArabicDisplay("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ • اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ", prefs.showDiacritics),
                        style = vocalizedArabicStyle(prefs.useAmiriReadingFont, prefs.fontScale, 19f),
                        color = colors.primaryText,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("خط أميري النسخي للقرآن والأذكار", style = MaterialTheme.typography.bodyLarge, color = colors.primaryText)
                        Text("مريح للعين ومضبوط مع التشكيل الكامل", style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                    }
                    IosSwitch(checked = prefs.useAmiriReadingFont, onCheckedChange = viewModel::setUseAmiri)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("إظهار التشكيل في الأذكار والمتون", style = MaterialTheme.typography.bodyLarge, color = colors.primaryText)
                        Text("التشكيل القرآني محفوظ دائماً", style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                    }
                    IosSwitch(checked = prefs.showDiacritics, onCheckedChange = viewModel::setShowDiacritics)
                }
            }
        }

        // 2B. Offline Real Audio Playback
        IosInsetGroupedCard(
            title = "القراءة الصوتية • بدون إنترنت",
            footer = "جميع تسجيلات الأذكار، الخواطر، القاعدة النورانية، الأحاديث، والمتون مدمجة بصوت واضح يعمل بدون إنترنت."
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "وضع الاستماع:",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.secondaryText
                        )
                        Text(
                            text = activeVoiceLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.accent
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            TapticEngine.tick(view)
                            viewModel.speakArabic("اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ")
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("preview_arabic_male_voice_btn")
                    ) {
                        Text("تجربة الصوت", color = colors.primaryText, maxLines = 1)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("سرعة القراءة الصوتية", style = MaterialTheme.typography.bodyLarge, color = colors.primaryText)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0.85f to "0.85×", 1.0f to "1×", 1.25f to "1.25×").forEach { (spd, label) ->
                            val isSel = kotlin.math.abs(prefs.speechRate - spd) < 0.08f
                            FilterChip(
                                selected = isSel,
                                onClick = {
                                    TapticEngine.tick(view)
                                    viewModel.setSpeechRate(spd)
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        }

        // 3. Calendar & Daily Goals
        IosInsetGroupedCard(title = "التقويم والأهداف اليومية") {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IosIconBadge(Icons.Rounded.CalendarMonth, colors.gold)
                        Column {
                            Text("تعديل التاريخ الهجري", style = MaterialTheme.typography.bodyLarge, color = colors.primaryText)
                            Text("تصحيح الرؤية الشرعية (±٢ يوم)", style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { viewModel.setHijriOffset((prefs.hijriOffsetDays - 1).coerceIn(-2, 2)) },
                            shape = CircleShape
                        ) { Text("-") }
                        Text(
                            text = if (prefs.hijriOffsetDays > 0) "+${prefs.hijriOffsetDays}" else "${prefs.hijriOffsetDays}",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.accent
                        )
                        OutlinedButton(
                            onClick = { viewModel.setHijriOffset((prefs.hijriOffsetDays + 1).coerceIn(-2, 2)) },
                            shape = CircleShape
                        ) { Text("+") }
                    }
                }

                IosHairlineDivider(0.dp)

                Text("هدف الصلاة على النبي ﷺ اليومي:", style = MaterialTheme.typography.labelLarge, color = colors.secondaryText)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf(50, 100, 300, 500, 1000)) { goal ->
                        FilterChip(
                            selected = prefs.dailySalawatGoal == goal,
                            onClick = { viewModel.setDailySalawatGoal(goal) },
                            label = { Text(ArabicTextGuard.toArabicDigits(goal)) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("احترام الوضع الصامت للهاتف", style = MaterialTheme.typography.bodyLarge, color = colors.primaryText)
                        Text("عدم إصدار صوت عند كتم الجهاز", style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                    }
                    IosSwitch(checked = prefs.respectSilentMode, onCheckedChange = viewModel::setRespectSilent)
                }
            }
        }

        // 4. Optional Sections Toggles
        IosInsetGroupedCard(
            title = "الأدوات والأقسام الاختيارية",
            footer = "أخفِ أو أظهر الأقسام الإضافية لتبقى واجهتك هادئة ومناسبة لاحتياجك."
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ToggleRow("جدول الحفظ والمراجعة (السَبَق والمراجعة)", prefs.showMemorizationLab) { viewModel.updateModularToggles(memorization = it) }
                IosHairlineDivider(0.dp)
                ToggleRow("خلوة التوبة وتزكية النفس", prefs.showTawbahRetreat) { viewModel.updateModularToggles(tawbah = it) }
                IosHairlineDivider(0.dp)
                ToggleRow("حاسبة الزكاة الشاملة والحول", prefs.showZakatCalculator) { viewModel.updateModularToggles(zakat = it) }
                IosHairlineDivider(0.dp)
                ToggleRow("أسماء الله الحسنى", prefs.showAllahNames) { viewModel.updateModularToggles(names = it) }
            }
        }

        // 5. Local Backup
        IosInsetGroupedCard(
            title = "حفظ البيانات واستعادتها",
            footer = "جميع بياناتك محفوظة على جهازك فقط. يمكنك حفظ نسخة من بياناتك على هاتفك واستعادتها في أي وقت."
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.exportLocalBackupJson() },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_json_backup_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                    ) {
                        Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("حفظ نسخة من بياناتي", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onRequestImportBackup,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("import_json_backup_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp), tint = colors.primaryText)
                        Spacer(Modifier.width(6.dp))
                        Text("استعادة بياناتي", color = colors.primaryText, maxLines = 1)
                    }
                }
                OutlinedButton(
                    onClick = { viewModel.resetTodayProgress() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = colors.destructive, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("تصفير عدّادات اليوم فقط", color = colors.destructive, maxLines = 1)
                }
            }
        }

        // 6. About Dhikr & Developer Attribution + Dedication Prayer + Share App + Privacy Policy
        IosInsetGroupedCard(title = "عن التطبيق") {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IosIconBadge(Icons.Rounded.GppGood, colors.green)
                    Column {
                        Text("تطبيق ذَكِّر", style = MaterialTheme.typography.titleLarge, color = colors.primaryText)
                        Text(
                            text = "تطوير: عبدالرحمن الذرحاني — كتب الله أجره",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.gold
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.tertiaryBackground,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "«اللهم اجعل هذا العمل خالصاً لوجهك الكريم، وصدقةً جاريةً نافعةً للمسلمين، وبارك لمطوره ووالديه وكل من نشره وانتفع به.»",
                        style = vocalizedArabicStyle(prefs.useAmiriReadingFont, prefs.fontScale, 17f),
                        color = colors.primaryText,
                        modifier = Modifier.padding(14.dp)
                    )
                }
                IosHairlineDivider(0.dp)
                Text(
                    text = "المصادر الشرعية المعتمدة: مصحف المدينة النبوية بالرسم العثماني، التفسير الميسّر (مجمع الملك فهد)، حصن المسلم، الصحيحان، الأربعون النووية، وتقويم أم القرى.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.secondaryText
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            TapticEngine.confirm(view)
                            val shareText = "تطبيق «ذَكِّر» — مصحف متصل، أذكار حصن المسلم، خواطر إيمانية، متون علمية، ومواقيت صلاة دقيقة بدون إنترنت وبلا إعلانات.\nتطوير: عبدالرحمن الذرحاني — كتب الله أجره.\nشاركه ليكون صدقةً جاريةً لك ولمن تحب."
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "تطبيق ذَكِّر")
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            try {
                                context.startActivity(Intent.createChooser(sendIntent, "مشاركة التطبيق مع من تحب"))
                            } catch (_: Exception) {}
                        },
                        modifier = Modifier
                            .weight(1.25f)
                            .height(48.dp)
                            .testTag("share_app_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.gold)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("مشاركة التطبيق مع من تحب", color = Color.Black, fontWeight = FontWeight.Bold, maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = { showPrivacyPolicySheet = true },
                        modifier = Modifier
                            .weight(0.85f)
                            .height(48.dp)
                            .testTag("privacy_policy_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("سياسة الخصوصية", color = colors.primaryText, maxLines = 1)
                    }
                }
            }
        }

        // Subtle Footer Dedication at the bottom of Settings
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "تطوير: عبدالرحمن الذرحاني — كتب الله أجره",
                style = MaterialTheme.typography.labelLarge,
                color = colors.gold
            )
            Text(
                text = "صدقة جارية • مجاني ١٠٠٪ • بدون إعلانات أو تتبع",
                style = MaterialTheme.typography.bodySmall,
                color = colors.secondaryText
            )
        }
    }

    if (showPrivacyPolicySheet) {
        ModalBottomSheet(
            onDismissRequest = { showPrivacyPolicySheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.cardBackground,
            contentColor = colors.primaryText
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("سياسة الخصوصية", style = MaterialTheme.typography.titleLarge, color = colors.gold)
                Text(
                    text = "١. مجاني ١٠٠٪ وبدون إعلانات: تطبيق «ذَكِّر» وقف وصدقة جارية، خالٍ تماماً من أي إعلانات تجارية أو مشتريات أو اشتراكات.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.primaryText
                )
                Text(
                    text = "٢. عدم جمع أي بيانات شخصية: لا يطلب التطبيق إنشاء حساب، ولا يجمع أو يخزن أو يرسل أي بيانات شخصية أو معرّفات جهاز إلى أي خادم خارجي.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.primaryText
                )
                Text(
                    text = "٣. حماية الموقع الجغرافي: عند اختيار مدينتك أو استخدام تحديد الموقع لحساب مواقيت الصلاة واتجاه القبلة، تُعالج الإحداثيات محلياً داخل جهازك فقط ولا تُشارك مع أي طرف ثالث نهائياً.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.primaryText
                )
                Text(
                    text = "٤. الحفظ المحلي الكامل: جميع سجلات قراءتك، أذكارك، خواطرك المفضلة، وخلوة التوبة تُحفظ حصرياً داخل ذاكرة هاتفك.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.primaryText
                )
                Button(
                    onClick = { showPrivacyPolicySheet = false },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                ) {
                    Text("حسناً، فهمت", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val colors = LocalDhikrColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = colors.primaryText)
        IosSwitch(checked = checked, onCheckedChange = onChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZakatCalculatorSheet(
    prefs: UserPreferences,
    viewModel: DhikrAppViewModel,
    onDismiss: () -> Unit
) {
    val colors = LocalDhikrColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var cash by rememberSaveable { mutableStateOf("") }
    var goldGrams by rememberSaveable { mutableStateOf("") }
    var goldPrice by rememberSaveable { mutableStateOf("320") }
    var silverGrams by rememberSaveable { mutableStateOf("") }
    var tradeGoods by rememberSaveable { mutableStateOf("") }
    var stocks by rememberSaveable { mutableStateOf("") }
    var debts by rememberSaveable { mutableStateOf("") }
    var cropValue by rememberSaveable { mutableStateOf("") }
    var rainIrrigated by rememberSaveable { mutableStateOf(true) }
    var sheepCount by rememberSaveable { mutableStateOf("") }
    var useHijriRate by rememberSaveable { mutableStateOf(true) }

    val result = remember(cash, goldGrams, goldPrice, silverGrams, tradeGoods, stocks, debts, cropValue, rainIrrigated, sheepCount, useHijriRate) {
        ZakatCalculatorEngine.calculate(
            ZakatInput(
                cashAmount = cash.toDoubleOrNull() ?: 0.0,
                goldGrams24k = goldGrams.toDoubleOrNull() ?: 0.0,
                goldPricePerGram = goldPrice.toDoubleOrNull() ?: 320.0,
                silverGrams = silverGrams.toDoubleOrNull() ?: 0.0,
                tradeGoodsValue = tradeGoods.toDoubleOrNull() ?: 0.0,
                stocksValue = stocks.toDoubleOrNull() ?: 0.0,
                debtsDeductible = debts.toDoubleOrNull() ?: 0.0,
                cropValue = cropValue.toDoubleOrNull() ?: 0.0,
                cropRainIrrigated = rainIrrigated,
                livestockSheepCount = sheepCount.toIntOrNull() ?: 0,
                useHijriYearRate = useHijriRate
            )
        )
    }

    val nextHawl = remember(prefs.zakatHawlHijriYear, prefs.zakatHawlHijriMonth, prefs.zakatHawlHijriDay) {
        if (prefs.zakatHawlHijriYear > 0) {
            viewModel.hijriEngine.getNextHawlDate(
                prefs.zakatHawlHijriYear,
                prefs.zakatHawlHijriMonth,
                prefs.zakatHawlHijriDay
            )
        } else null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardBackground,
        contentColor = colors.primaryText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("حاسبة الزكاة الشاملة", style = MaterialTheme.typography.titleLarge, color = colors.primaryText)

            IosSegmentedControl(
                options = listOf("حول هجري (2.5%)", "سنة ميلادية (2.5777%)"),
                selectedIndex = if (useHijriRate) 0 else 1,
                onSelect = { useHijriRate = it == 0 }
            )

            // Live Result Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.accent.copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (result.meetsGoldNisab) "الزكاة الواجبة (المال + الزروع):" else "لم يبلغ المال نصاب الذهب (٨٥ جرام)",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (result.meetsGoldNisab) colors.accent else colors.gold
                    )
                    Text(
                        text = String.format(Locale.US, "%.2f", result.totalCashDue),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.primaryText
                    )
                    Text(
                        text = "صافي المال: ${String.format(Locale.US, "%.0f", result.totalZakatableWealth)} • نصاب الذهب: ${String.format(Locale.US, "%.0f", result.goldNisabValue)} • ${result.rateLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.secondaryText
                    )
                    if ((sheepCount.toIntOrNull() ?: 0) > 0) {
                        Text("زكاة الأنعام: ${result.livestockZakatText}", style = MaterialTheme.typography.bodySmall, color = colors.gold)
                    }
                }
            }

            // Hawl Reminder Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.tertiaryBackground,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("موعد الحول الهجري (أم القرى)", style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                        Text(
                            text = nextHawl?.let { "الحول القادم: ${it.second} (${it.first})" } ?: "لم يُحدَّد تاريخ الحول بعد",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.secondaryText
                        )
                    }
                    OutlinedButton(onClick = { viewModel.setZakatHawlToday() }, shape = RoundedCornerShape(10.dp)) {
                        Text("ضبط اليوم")
                    }
                }
            }

            NumField("النقد والمدخرات البنكية", cash) { cash = it }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumField("الذهب (جرام 24)", goldGrams, Modifier.weight(1f)) { goldGrams = it }
                NumField("سعر الجرام", goldPrice, Modifier.weight(1f)) { goldPrice = it }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumField("الفضة (جرام)", silverGrams, Modifier.weight(1f)) { silverGrams = it }
                NumField("عروض التجارة", tradeGoods, Modifier.weight(1f)) { tradeGoods = it }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumField("الأسهم والاستثمار", stocks, Modifier.weight(1f)) { stocks = it }
                NumField("الديون المستحقة عليك", debts, Modifier.weight(1f)) { debts = it }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumField("قيمة المحصول الزراعي", cropValue, Modifier.weight(1f)) { cropValue = it }
                NumField("عدد الغنم السائمة", sheepCount, Modifier.weight(1f)) { sheepCount = it }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("السقي بالمطر (١٠٪) بدل الكلفة (٥٪)", style = MaterialTheme.typography.bodyMedium, color = colors.secondaryText)
                IosSwitch(checked = rainIrrigated, onCheckedChange = { rainIrrigated = it })
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun NumField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = { s -> onValueChange(s.filter { it.isDigit() || it == '.' }) },
        label = { Text(label, maxLines = 1) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllahNamesSheet(
    onShare: (ShareCardPayload) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalDhikrColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(query) {
        val norm = ArabicTextGuard.normalizeForSearch(query)
        CitiesAndNamesSeed.allahNames.filter {
            norm.isBlank() ||
                ArabicTextGuard.normalizeForSearch(it.nameAr).contains(norm) ||
                ArabicTextGuard.normalizeForSearch(it.meaningAr).contains(norm)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardBackground,
        contentColor = colors.primaryText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("أسماء الله الحسنى (٩٩ اسماً)", style = MaterialTheme.typography.titleLarge, color = colors.primaryText)
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ابحث في الأسماء أو المعاني...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(460.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.number }) { item ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.tertiaryBackground,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(colors.gold.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(ArabicTextGuard.toArabicDigits(item.number), style = MaterialTheme.typography.labelMedium, color = colors.gold)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.nameAr, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                                Text(item.meaningAr, style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                            }
                            IconButton(onClick = {
                                onShare(ShareCardPayload("أسماء الله الحسنى", "${item.nameAr}\n\n${item.meaningAr}", "ولله الأسماء الحسنى فادعوه بها"))
                            }) {
                                Icon(Icons.Rounded.Share, contentDescription = "مشاركة", tint = colors.accent)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

/**
 * Hierarchical Country -> City Picker Sheet (الدولة ← المدينة)
 * - Step 1: Select Country (with instant Arabic/English search and flag badge).
 * - Step 2: Select City within the selected Country.
 * - Automatically assigns the country's official astronomical calculation method (Umm Al-Qura, Egyptian, Kuwait, Qatar, Dubai, Turkey, Karachi, ISNA, MWL).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityAndPrayerSettingsSheet(
    prefs: UserPreferences,
    viewModel: DhikrAppViewModel,
    onRequestLocalGps: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalDhikrColors.current
    val view = LocalView.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val initialCountry = remember(prefs.countryCode, prefs.cityId) {
        CitiesAndNamesSeed.countries.firstOrNull { it.code == prefs.countryCode }
            ?: CitiesAndNamesSeed.findCountryForCity(prefs.cityId)
    }
    var selectedCountryCode by rememberSaveable { mutableStateOf(initialCountry.code) }
    val selectedCountry = remember(selectedCountryCode) {
        CitiesAndNamesSeed.countries.firstOrNull { it.code == selectedCountryCode }
            ?: CitiesAndNamesSeed.countries.first()
    }

    var searchQuery by rememberSaveable { mutableStateOf("") }

    val filteredCountries = remember(searchQuery) {
        val norm = ArabicTextGuard.normalizeForSearch(searchQuery).lowercase(Locale.US)
        if (norm.isBlank()) {
            CitiesAndNamesSeed.countries
        } else {
            CitiesAndNamesSeed.countries.filter { c ->
                ArabicTextGuard.normalizeForSearch(c.nameAr).contains(norm) ||
                    c.nameEn.lowercase(Locale.US).contains(norm) ||
                    c.cities.any { city -> ArabicTextGuard.normalizeForSearch(city.nameAr).contains(norm) }
            }
        }
    }

    val displayedCities = remember(selectedCountry, searchQuery) {
        val norm = ArabicTextGuard.normalizeForSearch(searchQuery).lowercase(Locale.US)
        if (norm.isBlank()) {
            selectedCountry.cities
        } else {
            val inSelected = selectedCountry.cities.filter {
                ArabicTextGuard.normalizeForSearch(it.nameAr).contains(norm)
            }
            if (inSelected.isNotEmpty()) {
                inSelected
            } else {
                CitiesAndNamesSeed.cities.filter {
                    ArabicTextGuard.normalizeForSearch(it.nameAr).contains(norm) ||
                        ArabicTextGuard.normalizeForSearch(it.countryAr).contains(norm)
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardBackground,
        contentColor = colors.primaryText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "الموقع وإعدادات المواقيت (الدولة ← المدينة)",
                style = MaterialTheme.typography.titleLarge,
                color = colors.primaryText
            )

            // Instant Arabic & English Search
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("ابحث عن دولة أو مدينة...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("country_city_search_input")
            )

            // Step 1: Select Country
            Text(
                text = "١. اختر الدولة (${ArabicTextGuard.toArabicDigits(filteredCountries.size)} دولة):",
                style = MaterialTheme.typography.labelLarge,
                color = colors.accent
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filteredCountries, key = { it.code }) { country ->
                    val isSelected = selectedCountry.code == country.code
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            TapticEngine.tick(view)
                            selectedCountryCode = country.code
                            val firstCity = country.cities.firstOrNull()
                            if (firstCity != null) {
                                viewModel.selectCountryAndCity(country, firstCity)
                            }
                        },
                        label = { Text("${country.flagEmoji} ${country.nameAr}") },
                        modifier = Modifier.testTag("country_chip_${country.code}")
                    )
                }
            }

            // Step 2: Select City inside the Country
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "٢. اختر المدينة في ${selectedCountry.nameAr}:",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.gold
                )
                Text(
                    text = "التقويم: ${selectedCountry.defaultMethod.labelAr}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.secondaryText
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                displayedCities.chunked(3).forEach { rowCities ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowCities.forEach { city ->
                            val isCitySelected = prefs.cityId == city.id
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isCitySelected) colors.accent.copy(alpha = 0.18f) else colors.tertiaryBackground,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        TapticEngine.confirm(view)
                                        val ownerCountry = CitiesAndNamesSeed.findCountryForCity(city.id)
                                        selectedCountryCode = ownerCountry.code
                                        viewModel.selectCountryAndCity(ownerCountry, city)
                                    }
                                    .testTag("city_chip_${city.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    if (isCitySelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = colors.accent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = city.nameAr,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isCitySelected) colors.accent else colors.primaryText,
                                        fontWeight = if (isCitySelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        repeat(3 - rowCities.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Local GPS option
            OutlinedButton(
                onClick = {
                    onRequestLocalGps()
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("gps_local_update_btn"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp), tint = colors.blue)
                Spacer(Modifier.width(8.dp))
                Text("أو تحديد موقعي الحالي تلقائياً", color = colors.primaryText, fontWeight = FontWeight.SemiBold, maxLines = 1)
            }

            IosHairlineDivider(0.dp)

            Text("طريقة الحساب المعتمدة (تُضبط تلقائياً حسب الدولة):", style = MaterialTheme.typography.labelLarge, color = colors.secondaryText)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PrayerCalcMethod.entries) { method ->
                    FilterChip(
                        selected = prefs.calcMethod == method,
                        onClick = { viewModel.setCalcMethod(method) },
                        label = { Text(method.labelAr) }
                    )
                }
            }

            Text("مذهب صلاة العصر:", style = MaterialTheme.typography.labelLarge, color = colors.secondaryText)
            IosSegmentedControl(
                options = AsrMadhabOption.entries.map { it.labelAr },
                selectedIndex = AsrMadhabOption.entries.indexOf(prefs.asrMadhab),
                onSelect = { viewModel.setAsrMadhab(AsrMadhabOption.entries[it]) }
            )

            Text("قاعدة خطوط العرض العليا:", style = MaterialTheme.typography.labelLarge, color = colors.secondaryText)
            IosSegmentedControl(
                options = HighLatOption.entries.map { it.labelAr },
                selectedIndex = HighLatOption.entries.indexOf(prefs.highLatOption),
                onSelect = { viewModel.setHighLat(HighLatOption.entries[it]) }
            )

            IosHairlineDivider(0.dp)
            Text("التعديل اليدوي الدقيق لكل وقت (بالدقائق -٣٠ إلى +٣٠):", style = MaterialTheme.typography.labelLarge, color = colors.secondaryText)
            val adj = prefs.prayerAdjustments
            listOf(
                PrayerKey.FAJR to adj.fajr,
                PrayerKey.SUNRISE to adj.sunrise,
                PrayerKey.DHUHR to adj.dhuhr,
                PrayerKey.ASR to adj.asr,
                PrayerKey.MAGHRIB to adj.maghrib,
                PrayerKey.ISHA to adj.isha
            ).forEach { (key, mins) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(key.nameAr, style = MaterialTheme.typography.bodyLarge, color = colors.primaryText)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { viewModel.setPrayerAdjustment(key, mins - 1) }, shape = CircleShape) { Text("-") }
                        Text(if (mins > 0) "+$mins د" else "$mins د", style = MaterialTheme.typography.labelLarge, color = colors.accent)
                        OutlinedButton(onClick = { viewModel.setPrayerAdjustment(key, mins + 1) }, shape = CircleShape) { Text("+") }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

