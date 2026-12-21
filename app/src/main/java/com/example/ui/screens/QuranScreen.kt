package com.example.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.QuranAyahEntity
import com.example.data.repository.QuranSeedState
import com.example.domain.model.GhareebWord
import com.example.domain.model.MushafPaperTheme
import com.example.domain.model.MushafReadingTemplate
import com.example.domain.model.QuranReciter
import com.example.domain.model.ShareCardPayload
import com.example.domain.model.SurahSummary
import com.example.domain.seed.MutoonAndHadithSeed
import com.example.domain.seed.QuranSurahCatalog
import com.example.engine.ArabicTextGuard
import com.example.engine.SpacedRepetitionEngine
import com.example.ui.components.IosCollapsingTopBar
import com.example.ui.components.IosHairlineDivider
import com.example.ui.components.IosInsetGroupedCard
import com.example.ui.components.IosSegmentedControl
import com.example.ui.components.IosSlider
import com.example.ui.components.TapticEngine
import com.example.ui.theme.LocalDhikrColors
import com.example.ui.theme.LocalReadingScale
import com.example.ui.theme.LocalUseAmiri
import com.example.ui.theme.mushafContinuousStyle
import com.example.ui.theme.vocalizedArabicStyle
import com.example.ui.viewmodel.DhikrAppViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate

private const val BASMALA_UTHMANI = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranScreen(viewModel: DhikrAppViewModel) {
    val colors = LocalDhikrColors.current
    val readingScale = LocalReadingScale.current
    val useAmiri = LocalUseAmiri.current
    val context = LocalContext.current
    val view = LocalView.current

    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val surahs by viewModel.surahSummaries.collectAsStateWithLifecycle()
    val quranSeedState by viewModel.quranSeedState.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val reflections by viewModel.reflections.collectAsStateWithLifecycle()
    val memCards by viewModel.memorizationCards.collectAsStateWithLifecycle()
    val activeSurahNum by viewModel.activeSurahNumber.collectAsStateWithLifecycle()
    val activePageNum by viewModel.activePageNumber.collectAsStateWithLifecycle()
    val activeSurahAyahs by viewModel.activeSurahAyahs.collectAsStateWithLifecycle()
    val searchResults by viewModel.quranSearchResults.collectAsStateWithLifecycle()
    val openSignal by viewModel.openQuranReaderSignal.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.ensureQuranLoaded(forceRetry = false)
    }

    val segmentOptions = remember(prefs.showMemorizationLab) {
        if (prefs.showMemorizationLab) listOf("المصحف", "الختمة", "الحفظ والمراجعة")
        else listOf("المصحف", "الختمة")
    }
    var selectedSegment by remember { mutableIntStateOf(0) }
    var isReadingOpen by remember { mutableStateOf(false) }
    var showReaderSettingsBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedAyahForSheet by remember { mutableStateOf<QuranAyahEntity?>(null) }
    var highlightedAyahId by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(openSignal) {
        if (openSignal) {
            selectedSegment = 0
            isReadingOpen = true
            viewModel.consumeOpenQuranSignal()
        }
    }

    // Keep screen awake while the Mushaf Reader is open
    DisposableEffect(isReadingOpen, selectedSegment) {
        val window = (context as? Activity)?.window
        if (isReadingOpen && selectedSegment == 0) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    if (isReadingOpen) {
        BackHandler { isReadingOpen = false }
    }

    val listState = rememberLazyListState()
    val isCollapsed by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 65 }
    }

    val paperTheme = prefs.mushafPaperTheme
    val paperBg = Color(paperTheme.backgroundHex)
    val paperInk = Color(paperTheme.textHex)
    val paperAccent = Color(paperTheme.accentHex)
    val paperBannerSurface = Color(paperTheme.bannerSurfaceHex)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isReadingOpen && selectedSegment == 0) paperBg else colors.background)
    ) {
        if (isReadingOpen && selectedSegment == 0) {
            val currentSurahMeta = remember(activeSurahNum, surahs) {
                surahs.firstOrNull { it.number == activeSurahNum }
                    ?: QuranSurahCatalog.getSurahSummary(activeSurahNum)
            }
            val readerHeaderTitle = when (prefs.mushafTemplate) {
                MushafReadingTemplate.PAGE_FLIP_HORIZONTAL ->
                    "صفحة ${ArabicTextGuard.toArabicDigits(activePageNum)}"
                else ->
                    currentSurahMeta?.nameAr ?: "المصحف الشريف"
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(paperBg)
            ) {
                // Solid Top Reader Bar (no blur, no title/badge overlap)
                IosCollapsingTopBar(
                    title = readerHeaderTitle,
                    collapsed = true,
                    backgroundColor = paperBg,
                    titleColor = paperInk,
                    trailingAction = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // Compact Mode Badge («متصلة» / «صفحات» / «تركيز»)
                            val shortBadge = when (prefs.mushafTemplate) {
                                MushafReadingTemplate.PAGE_FLIP_HORIZONTAL -> "صفحات"
                                MushafReadingTemplate.SURAH_VERTICAL_FLOW -> "متصلة"
                                MushafReadingTemplate.FOCUS_LARGE -> "تركيز"
                            }
                            Surface(
                                shape = CircleShape,
                                color = paperAccent.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        TapticEngine.segment(view)
                                        val nextOrd = (prefs.mushafTemplate.ordinal + 1) % MushafReadingTemplate.entries.size
                                        viewModel.setMushafTemplate(MushafReadingTemplate.entries[nextOrd])
                                    }
                                    .testTag("toggle_mushaf_template_btn")
                            ) {
                                Text(
                                    text = shortBadge,
                                    color = paperAccent,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }

                            IconButton(
                                onClick = { showReaderSettingsBar = !showReaderSettingsBar },
                                modifier = Modifier.testTag("toggle_mushaf_appearance_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "إعدادات القراءة والمظهر",
                                    tint = if (showReaderSettingsBar) paperAccent else paperInk
                                )
                            }

                            IconButton(
                                onClick = { isReadingOpen = false },
                                modifier = Modifier.testTag("close_mushaf_reader_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "رجوع للفهرس",
                                    tint = paperInk
                                )
                            }
                        }
                    }
                )

                // Collapsible Reader Customization Panel (3 Templates + 3 Paper Themes + Font Scale + Reciter)
                AnimatedVisibility(visible = showReaderSettingsBar) {
                    Surface(
                        color = colors.cardBackground,
                        tonalElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "قالب عرض المصحف:",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.secondaryText
                            )
                            IosSegmentedControl(
                                options = MushafReadingTemplate.entries.map { it.labelAr },
                                selectedIndex = MushafReadingTemplate.entries.indexOf(prefs.mushafTemplate),
                                onSelect = { idx ->
                                    TapticEngine.segment(view)
                                    viewModel.setMushafTemplate(MushafReadingTemplate.entries[idx])
                                }
                            )

                            Text(
                                text = "لون صفحة المصحف (حماية العين):",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.secondaryText
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MushafPaperTheme.entries.forEach { theme ->
                                    val selected = prefs.mushafPaperTheme == theme
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(theme.backgroundHex),
                                        border = BorderStroke(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) Color(theme.accentHex) else colors.separator
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                TapticEngine.tick(view)
                                                viewModel.setMushafPaperTheme(theme)
                                            }
                                            .testTag("paper_theme_${theme.key}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = theme.labelAr,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color(theme.textHex),
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.FormatSize, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
                                Text("حجم خط المصحف", style = MaterialTheme.typography.labelMedium, color = colors.primaryText)
                                Box(modifier = Modifier.weight(1f)) {
                                    IosSlider(
                                        value = prefs.fontScale,
                                        onValueChange = { viewModel.setFontScale(it) },
                                        valueRange = 0.85f..1.65f
                                    )
                                }
                                Text(
                                    text = "${ArabicTextGuard.toArabicDigits((prefs.fontScale * 100).toInt())}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.accent
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("القارئ:", style = MaterialTheme.typography.labelMedium, color = colors.secondaryText)
                                QuranReciter.entries.forEach { reciter ->
                                    FilterChip(
                                        selected = prefs.quranReciter == reciter,
                                        onClick = { viewModel.setQuranReciter(reciter) },
                                        label = { Text(reciter.labelAr, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Main Mushaf Body: Horizontal Page-Flip (604 pages) OR Continuous Vertical Surah Flow
                when (prefs.mushafTemplate) {
                    MushafReadingTemplate.PAGE_FLIP_HORIZONTAL -> {
                        MushafHorizontalPageFlipReader(
                            viewModel = viewModel,
                            activePageNumber = activePageNum,
                            surahs = surahs,
                            quranSeedState = quranSeedState,
                            readingScale = readingScale,
                            useAmiri = useAmiri,
                            paperBg = paperBg,
                            paperInk = paperInk,
                            paperAccent = paperAccent,
                            paperBannerSurface = paperBannerSurface,
                            highlightedAyahId = highlightedAyahId ?: selectedAyahForSheet?.id,
                            onSelectAyah = { ayah ->
                                TapticEngine.tick(view)
                                highlightedAyahId = ayah.id
                                selectedAyahForSheet = ayah
                            },
                            onLogPageRead = {
                                TapticEngine.confirm(view)
                                viewModel.logQuranPagesRead(1)
                            }
                        )
                    }

                    MushafReadingTemplate.SURAH_VERTICAL_FLOW,
                    MushafReadingTemplate.FOCUS_LARGE -> {
                        val effectiveScale = if (prefs.mushafTemplate == MushafReadingTemplate.FOCUS_LARGE) {
                            (readingScale * 1.22f).coerceAtMost(2.0f)
                        } else {
                            readingScale
                        }
                        MushafVerticalSurahContinuousReader(
                            viewModel = viewModel,
                            surahMeta = currentSurahMeta,
                            ayahs = activeSurahAyahs,
                            surahs = surahs,
                            quranSeedState = quranSeedState,
                            readingScale = effectiveScale,
                            useAmiri = useAmiri,
                            paperBg = paperBg,
                            paperInk = paperInk,
                            paperAccent = paperAccent,
                            paperBannerSurface = paperBannerSurface,
                            highlightedAyahId = highlightedAyahId ?: selectedAyahForSheet?.id,
                            onSelectAyah = { ayah ->
                                TapticEngine.tick(view)
                                highlightedAyahId = ayah.id
                                selectedAyahForSheet = ayah
                            },
                            onLogPageRead = {
                                TapticEngine.confirm(view)
                                viewModel.logQuranPagesRead(1)
                            }
                        )
                    }
                }
            }
        } else {
            // QURAN TAB INDEX / KHATMAH / MEMORIZATION LAB (Solid non-overlapping Column)
            Column(modifier = Modifier.fillMaxSize().background(colors.background)) {
                IosCollapsingTopBar(title = "القرآن الكريم", collapsed = isCollapsed)
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 110.dp, start = 16.dp, end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "القرآن الكريم",
                            style = MaterialTheme.typography.displaySmall,
                            color = colors.primaryText
                        )
                        IosSegmentedControl(
                            options = segmentOptions,
                            selectedIndex = selectedSegment.coerceIn(0, segmentOptions.lastIndex),
                            onSelect = { selectedSegment = it }
                        )
                    }
                }

                when (selectedSegment) {
                    0 -> {
                        // Seeding state feedback
                        when (val st = quranSeedState) {
                            is QuranSeedState.Loading -> {
                                item {
                                    IosInsetGroupedCard {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                color = colors.accent,
                                                strokeWidth = 2.5.dp,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = "جارٍ تجهيز المصحف الشريف وفهرس البحث...",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = colors.primaryText
                                                )
                                                Text(
                                                    text = "يُحمّل لمرة واحدة فقط ليعمل دون إنترنت بسرعة فائقة",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = colors.secondaryText
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            is QuranSeedState.Error -> {
                                item {
                                    IosInsetGroupedCard {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(st.message, style = MaterialTheme.typography.bodyMedium, color = colors.destructive)
                                            OutlinedButton(onClick = { viewModel.ensureQuranLoaded(forceRetry = true) }) {
                                                Text("إعادة المحاولة")
                                            }
                                        }
                                    }
                                }
                            }
                            is QuranSeedState.Ready -> {
                                if (!st.warningMessage.isNullOrBlank()) {
                                    item {
                                        IosInsetGroupedCard {
                                            Column(
                                                modifier = Modifier.padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(st.warningMessage, style = MaterialTheme.typography.bodySmall, color = colors.gold)
                                                TextButton(onClick = { viewModel.ensureQuranLoaded(forceRetry = true) }) {
                                                    Text("إعادة فحص ملف المصحف الكامل", color = colors.accent)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            QuranSeedState.Idle -> Unit
                        }

                        // Resume Reading Banner + Template Quick Picker
                        item {
                            val lastSurahMeta = remember(prefs.lastReadSurah, surahs) {
                                surahs.firstOrNull { it.number == prefs.lastReadSurah }
                                    ?: QuranSurahCatalog.getSurahSummary(prefs.lastReadSurah)
                            }
                            IosInsetGroupedCard {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "متابعة القراءة من موضع التوقف",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = colors.gold
                                            )
                                            Text(
                                                text = "${lastSurahMeta?.nameAr ?: "سورة الفاتحة"} • آية ${ArabicTextGuard.toArabicDigits(prefs.lastReadAyah)} • ص ${ArabicTextGuard.toArabicDigits(prefs.lastReadPage)}",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = colors.primaryText
                                            )
                                        }
                                        Button(
                                            onClick = {
                                                viewModel.jumpToSurah(prefs.lastReadSurah)
                                                viewModel.jumpToPage(prefs.lastReadPage)
                                                isReadingOpen = true
                                            },
                                            shape = CircleShape,
                                            colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                                            modifier = Modifier.testTag("resume_mushaf_reading_btn")
                                        ) {
                                            Text("فتح المصحف", fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    IosHairlineDivider(0.dp)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        MushafReadingTemplate.entries.forEach { template ->
                                            val selected = prefs.mushafTemplate == template
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (selected) colors.accent.copy(alpha = 0.16f) else colors.tertiaryBackground,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable {
                                                        TapticEngine.segment(view)
                                                        viewModel.setMushafTemplate(template)
                                                        isReadingOpen = true
                                                    }
                                            ) {
                                                Text(
                                                    text = template.labelAr,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (selected) colors.accent else colors.primaryText,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Quick Daily/Weekly Surahs Shortcuts
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    18 to "سورة الكهف",
                                    67 to "سورة الملك",
                                    36 to "سورة يس",
                                    56 to "سورة الواقعة",
                                    2 to "سورة البقرة",
                                    1 to "سورة الفاتحة"
                                ).forEach { (num, label) ->
                                    Surface(
                                        shape = CircleShape,
                                        color = colors.cardBackground,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable {
                                                val sMeta = surahs.firstOrNull { it.number == num }
                                                viewModel.jumpToSurah(num)
                                                if (sMeta != null) viewModel.jumpToPage(sMeta.startPage)
                                                isReadingOpen = true
                                            }
                                            .testTag("shortcut_surah_$num")
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.accent,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Room FTS4 Instant Diacritic-Insensitive Search
                        item {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = {
                                    searchQuery = it
                                    viewModel.searchQuran(it)
                                },
                                placeholder = { Text("ابحث عن آية أو كلمة...") },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quran_search_input")
                            )
                        }

                        if (searchQuery.trim().length >= 2) {
                            item {
                                Text(
                                    text = "نتائج البحث (${ArabicTextGuard.toArabicDigits(searchResults.size)})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.secondaryText
                                )
                            }
                            items(searchResults, key = { it.id }) { ayah ->
                                IosInsetGroupedCard {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedAyahForSheet = ayah }
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "${ayah.surahNameAr} • آية ${ArabicTextGuard.toArabicDigits(ayah.ayahNumber)} • ص ${ArabicTextGuard.toArabicDigits(ayah.page)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.accent
                                        )
                                        Text(
                                            text = ayah.textUthmani,
                                            style = vocalizedArabicStyle(useAmiri, readingScale, baseSp = 19f),
                                            color = colors.primaryText
                                        )
                                    }
                                }
                            }
                        } else {
                            // Saved Bookmarks bar
                            if (bookmarks.isNotEmpty()) {
                                item {
                                    IosInsetGroupedCard(title = "فواصل القراءة والحفظ") {
                                        bookmarks.forEachIndexed { idx, bm ->
                                            val bmColor = when (bm.tagType) {
                                                "khatmah" -> colors.green
                                                "hifz" -> colors.gold
                                                else -> colors.blue
                                            }
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        viewModel.jumpToSurah(bm.surahNumber)
                                                        viewModel.jumpToPage(bm.page)
                                                        isReadingOpen = true
                                                    }
                                                    .padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = bmColor)
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(bm.labelAr, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                                                    Text(
                                                        text = "${bm.surahNameAr} • آية ${ArabicTextGuard.toArabicDigits(bm.ayahNumber)} • ص ${ArabicTextGuard.toArabicDigits(bm.page)}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = colors.secondaryText
                                                    )
                                                }
                                                Text("متابعة", color = bmColor, style = MaterialTheme.typography.labelLarge)
                                            }
                                            if (idx < bookmarks.lastIndex) IosHairlineDivider()
                                        }
                                    }
                                }
                            }

                            // Surah Index Header
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "فهرس السور (${ArabicTextGuard.toArabicDigits(surahs.size)} سورة)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.secondaryText
                                    )
                                    TextButton(onClick = {
                                        viewModel.setMushafTemplate(MushafReadingTemplate.PAGE_FLIP_HORIZONTAL)
                                        isReadingOpen = true
                                    }) {
                                        Text("تصفح الصفحات (٦٠٤)", color = colors.accent)
                                    }
                                }
                            }

                            items(surahs, key = { it.number }) { s ->
                                IosInsetGroupedCard {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                viewModel.jumpToSurah(s.number)
                                                viewModel.jumpToPage(s.startPage)
                                                isReadingOpen = true
                                            }
                                            .padding(horizontal = 16.dp, vertical = 12.dp)
                                            .testTag("surah_row_${s.number}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(colors.accent.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = ArabicTextGuard.toArabicDigits(s.number),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = colors.accent
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(s.nameAr, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                                            Text(
                                                text = "${s.revelationAr} • ${ArabicTextGuard.toArabicDigits(s.ayahCount)} آية • ج ${ArabicTextGuard.toArabicDigits(s.startJuz)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.secondaryText
                                            )
                                        }
                                        Text(
                                            text = "ص ${ArabicTextGuard.toArabicDigits(s.startPage)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.secondaryText
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // SMART KHATMAH PLANNER
                    1 -> {
                        item {
                            val progress = (prefs.khatmahPagesCompleted / 604f).coerceIn(0f, 1f)
                            val dailyQuota = (604 / prefs.khatmahTargetDays.coerceAtLeast(1)).coerceAtLeast(1)
                            IosInsetGroupedCard(title = "مخطط الختمة الذكي") {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "تقدم الختمة: ${ArabicTextGuard.toArabicDigits(prefs.khatmahPagesCompleted)} / ٦٠٤ صفحة (${ArabicTextGuard.toArabicDigits((progress * 100).toInt())}%)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.primaryText
                                    )
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(CircleShape),
                                        color = colors.green,
                                        trackColor = colors.tertiaryBackground
                                    )
                                    Text(
                                        text = "الورد اليومي المقترح لختمة في ${ArabicTextGuard.toArabicDigits(prefs.khatmahTargetDays)} يوماً: ${ArabicTextGuard.toArabicDigits(dailyQuota)} صفحة يومياً.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.secondaryText
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(15, 30, 60, 90).forEach { days ->
                                            val sel = prefs.khatmahTargetDays == days
                                            OutlinedButton(
                                                onClick = { viewModel.setKhatmahPlan(days, prefs.khatmahPagesCompleted) },
                                                modifier = Modifier.weight(1f),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    containerColor = if (sel) colors.green.copy(alpha = 0.16f) else Color.Transparent
                                                )
                                            ) {
                                                Text("${ArabicTextGuard.toArabicDigits(days)}ي", color = colors.primaryText)
                                            }
                                        }
                                    }
                                    Button(
                                        onClick = { viewModel.logQuranPagesRead(dailyQuota) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.green)
                                    ) {
                                        Text(
                                            text = "أتممت ورد اليوم (+${ArabicTextGuard.toArabicDigits(dailyQuota)} ص)",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        if (reflections.isNotEmpty()) {
                            item {
                                IosInsetGroupedCard(title = "خواطري التدبرية المحفوظة محلياً") {
                                    reflections.forEachIndexed { idx, ref ->
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "${ref.surahNameAr} • آية ${ArabicTextGuard.toArabicDigits(ref.ayahNumber)}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = colors.gold
                                            )
                                            Text(ref.noteText, style = MaterialTheme.typography.bodyMedium, color = colors.primaryText)
                                        }
                                        if (idx < reflections.lastIndex) IosHairlineDivider()
                                    }
                                }
                            }
                        }
                    }

                    // MEMORIZATION LAB
                    2 -> {
                        item {
                            MemorizationLabSection(
                                cards = memCards,
                                activeSurahNum = activeSurahNum,
                                onReview = { card, q -> viewModel.reviewMemorizationCard(card, q) },
                                onDelete = { viewModel.deleteMemorizationCard(it) }
                            )
                        }
                    }
                }
                }
            }
        }
    }

    // Ayah Detail Modal Bottom Sheet (Recitation by Sheikh Al-Minshawi + Stop Position + Tafsir Muyassar + Ghareeb + Bookmark + Share)
    selectedAyahForSheet?.let { ayah ->
        var tafsir by remember(ayah.id) { mutableStateOf("جارٍ تحميل التفسير الميسر...") }
        var ghareeb by remember(ayah.id) { mutableStateOf<List<GhareebWord>>(emptyList()) }
        var reflectionInput by remember(ayah.id) { mutableStateOf("") }

        LaunchedEffect(ayah.id) {
            tafsir = viewModel.loadTafsir(ayah.surahNumber, ayah.ayahNumber)
            ghareeb = viewModel.loadGhareeb(ayah.surahNumber, ayah.ayahNumber)
        }

        ModalBottomSheet(
            onDismissRequest = { selectedAyahForSheet = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.cardBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${ayah.surahNameAr} — الآية ${ArabicTextGuard.toArabicDigits(ayah.ayahNumber)}",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.accent
                        )
                        Text(
                            text = "الصفحة ${ArabicTextGuard.toArabicDigits(ayah.page)} • الجزء ${ArabicTextGuard.toArabicDigits(ayah.juz)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.secondaryText
                        )
                    }
                    // Primary Action: Play Recitation by Sheikh Al-Minshawi
                    Button(
                        onClick = {
                            TapticEngine.confirm(view)
                            viewModel.playAyahRecitation(ayah)
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                        modifier = Modifier.testTag("play_ayah_recitation_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("استماع (${prefs.quranReciter.labelAr.substringAfterLast(" ")})", fontWeight = FontWeight.Bold)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.tertiaryBackground,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${ayah.textUthmani} ﴿${ArabicTextGuard.toArabicDigits(ayah.ayahNumber)}﴾",
                        style = mushafContinuousStyle(useAmiri = true, scale = readingScale, baseSp = 22f),
                        color = colors.primaryText,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                // Set as Stop Position + Copy + Share Card + Memorization Lab
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            TapticEngine.confirm(view)
                            viewModel.setLastQuranStopPosition(ayah)
                        },
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("set_last_stop_ayah_btn")
                    ) {
                        Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(16.dp), tint = colors.gold)
                        Spacer(Modifier.width(4.dp))
                        Text("موضع التوقف", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(
                                ClipData.newPlainText(
                                    "ayah",
                                    "${ayah.textUthmani} [${ayah.surahNameAr}: ${ayah.ayahNumber}]"
                                )
                            )
                            viewModel.showToast("تم نسخ الآية الكريمة")
                        },
                        modifier = Modifier.weight(0.9f)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("نسخ")
                    }
                    OutlinedButton(
                        onClick = {
                            viewModel.openShareStudio(
                                ShareCardPayload(
                                    "آية كريمة",
                                    ayah.textUthmani,
                                    "${ayah.surahNameAr} • آية ${ArabicTextGuard.toArabicDigits(ayah.ayahNumber)}"
                                )
                            )
                            selectedAyahForSheet = null
                        },
                        modifier = Modifier.weight(0.9f)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("بطاقة")
                    }
                }

                IosHairlineDivider(startIndent = 0.dp)
                Text("التفسير الميسر", style = MaterialTheme.typography.labelLarge, color = colors.gold)
                Text(tafsir, style = MaterialTheme.typography.bodyMedium, color = colors.primaryText)

                if (ghareeb.isNotEmpty()) {
                    Text("معاني الغريب", style = MaterialTheme.typography.labelLarge, color = colors.blue)
                    ghareeb.forEach { g ->
                        Text("• ${g.word}: ${g.meaning}", style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                    }
                }

                // Multi-color bookmark buttons + Add to Memorization
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Triple("khatmah", "فاصل الختمة", colors.green),
                        Triple("hifz", "فاصل الحفظ", colors.gold),
                        Triple("revision", "فاصل المراجعة", colors.blue)
                    ).forEach { (tag, label, tint) ->
                        Button(
                            onClick = { viewModel.saveBookmark(tag, label, ayah) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = tint.copy(alpha = 0.22f))
                        ) {
                            Text(label, color = tint, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = reflectionInput,
                        onValueChange = { reflectionInput = it },
                        placeholder = { Text("دوّن خاطرة تدبرية محلية...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    IconButton(onClick = {
                        if (reflectionInput.isNotBlank()) {
                            viewModel.addReflection(ayah, reflectionInput)
                            reflectionInput = ""
                        }
                    }) {
                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = "حفظ الخاطرة", tint = colors.accent)
                    }
                    IconButton(onClick = {
                        viewModel.addToMemorizationLab(ayah)
                        selectedAyahForSheet = null
                    }) {
                        Icon(Icons.Rounded.Psychology, contentDescription = "إضافة لجدول الحفظ", tint = colors.gold)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

/**
 * Horizontal Page-Flip Mushaf Reader (HorizontalPager across all 604 pages).
 */
@Composable
private fun MushafHorizontalPageFlipReader(
    viewModel: DhikrAppViewModel,
    activePageNumber: Int,
    surahs: List<SurahSummary>,
    quranSeedState: QuranSeedState,
    readingScale: Float,
    useAmiri: Boolean,
    paperBg: Color,
    paperInk: Color,
    paperAccent: Color,
    paperBannerSurface: Color,
    highlightedAyahId: Int?,
    onSelectAyah: (QuranAyahEntity) -> Unit,
    onLogPageRead: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(
        initialPage = (activePageNumber - 1).coerceIn(0, 603),
        pageCount = { 604 }
    )

    LaunchedEffect(activePageNumber) {
        val target = (activePageNumber - 1).coerceIn(0, 603)
        if (pagerState.currentPage != target && !pagerState.isScrollInProgress) {
            pagerState.scrollToPage(target)
        }
    }

    LaunchedEffect(pagerState.settledPage) {
        val settledPageNum = pagerState.settledPage + 1
        if (settledPageNum != activePageNumber) {
            viewModel.jumpToPage(settledPageNum)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(paperBg)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { pageIndex ->
            val pageNumber = pageIndex + 1
            val pageFlow = remember(pageNumber) { viewModel.observePageAyahs(pageNumber) }
            val pageAyahs by pageFlow.collectAsStateWithLifecycle(initialValue = emptyList())

            MushafSinglePageCanvas(
                pageNumber = pageNumber,
                ayahs = pageAyahs,
                surahs = surahs,
                quranSeedState = quranSeedState,
                readingScale = readingScale,
                useAmiri = useAmiri,
                paperBg = paperBg,
                paperInk = paperInk,
                paperAccent = paperAccent,
                paperBannerSurface = paperBannerSurface,
                highlightedAyahId = highlightedAyahId,
                onSelectAyah = onSelectAyah,
                onRetryLoad = { viewModel.ensureQuranLoaded(forceRetry = true) }
            )
        }

        // Bottom Mushaf Page Navigation & Info Footer
        Surface(
            color = paperBannerSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        if (pagerState.currentPage < 603) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        }
                    },
                    enabled = pagerState.currentPage < 603
                ) {
                    Text("الصفحة التالية", color = paperAccent)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "صفحة ${ArabicTextGuard.toArabicDigits(pagerState.currentPage + 1)} من ٦٠٤",
                        style = MaterialTheme.typography.labelLarge,
                        color = paperInk,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "اسحب يميناً أو يساراً لتقليب الصفحات • المس أي آية للتلاوة والتفسير",
                        style = MaterialTheme.typography.labelSmall,
                        color = paperInk.copy(alpha = 0.65f)
                    )
                }

                TextButton(
                    onClick = onLogPageRead
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = paperAccent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("أتممتها", color = paperAccent, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Renders a single Mushaf page with ornate border, surah banners wherever a new surah begins,
 * centered Basmala, and a continuous justified Quranic text block.
 */
@Composable
private fun MushafSinglePageCanvas(
    pageNumber: Int,
    ayahs: List<QuranAyahEntity>,
    surahs: List<SurahSummary>,
    quranSeedState: QuranSeedState,
    readingScale: Float,
    useAmiri: Boolean,
    paperBg: Color,
    paperInk: Color,
    paperAccent: Color,
    paperBannerSurface: Color,
    highlightedAyahId: Int?,
    onSelectAyah: (QuranAyahEntity) -> Unit,
    onRetryLoad: () -> Unit
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(paperBg)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Surface(
            color = paperBg,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.2.dp, paperAccent.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxSize()
        ) {
            if (ayahs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (quranSeedState is QuranSeedState.Loading || quranSeedState is QuranSeedState.Idle) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = paperAccent, strokeWidth = 2.5.dp, modifier = Modifier.size(30.dp))
                            Text(
                                text = "جارٍ فتح الصفحة ${ArabicTextGuard.toArabicDigits(pageNumber)}...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = paperInk.copy(alpha = 0.75f)
                            )
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "جارٍ تجهيز آيات الصفحة ${ArabicTextGuard.toArabicDigits(pageNumber)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = paperInk.copy(alpha = 0.75f),
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onRetryLoad,
                                colors = ButtonDefaults.buttonColors(containerColor = paperAccent)
                            ) {
                                Text("تحديث الصفحة", color = paperBg)
                            }
                        }
                    }
                }
            } else {
                val firstAyah = ayahs.first()
                val juzNum = firstAyah.juz
                val hizbNum = ((firstAyah.hizbQuarter - 1) / 4) + 1
                val surahGroups = remember(ayahs) { ayahs.groupBy { it.surahNumber } }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Top Mushaf Margin Header (Surah Name | Juz & Hizb)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "الجزء ${ArabicTextGuard.toArabicDigits(juzNum)} • الحزب ${ArabicTextGuard.toArabicDigits(hizbNum)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = paperAccent
                        )
                        Text(
                            text = firstAyah.surahNameAr,
                            style = MaterialTheme.typography.labelLarge,
                            color = paperAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IosHairlineDivider(0.dp)

                    surahGroups.forEach { (surahNum, groupAyahs) ->
                        val startsAtAyahOne = groupAyahs.first().ayahNumber == 1
                        if (startsAtAyahOne) {
                            val meta = surahs.firstOrNull { it.number == surahNum }
                                ?: QuranSurahCatalog.getSurahSummary(surahNum)
                            SurahOrnamentalBanner(
                                surahNameAr = meta?.nameAr ?: groupAyahs.first().surahNameAr,
                                revelationAr = meta?.revelationAr ?: "مكية",
                                ayahCount = meta?.ayahCount ?: groupAyahs.size,
                                surahNumber = surahNum,
                                paperInk = paperInk,
                                paperAccent = paperAccent,
                                paperBannerSurface = paperBannerSurface
                            )
                            // Show centered Basmala for all surahs starting at Ayah 1 except Al-Fatiha (#1) & At-Tawbah (#9)
                            if (surahNum != 1 && surahNum != 9) {
                                Text(
                                    text = BASMALA_UTHMANI,
                                    style = mushafContinuousStyle(useAmiri = useAmiri, scale = readingScale, baseSp = 22f),
                                    color = paperAccent,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                )
                            }
                        }

                        ContinuousMushafTextBlock(
                            ayahs = groupAyahs,
                            useAmiri = useAmiri,
                            readingScale = readingScale,
                            paperInk = paperInk,
                            paperAccent = paperAccent,
                            highlightedAyahId = highlightedAyahId,
                            onAyahTapped = onSelectAyah
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

/**
 * Continuous Vertical Surah Reader: renders the entire surah in a connected Mushaf frame
 * without fragmented cards.
 */
@Composable
private fun MushafVerticalSurahContinuousReader(
    viewModel: DhikrAppViewModel,
    surahMeta: SurahSummary?,
    ayahs: List<QuranAyahEntity>,
    surahs: List<SurahSummary>,
    quranSeedState: QuranSeedState,
    readingScale: Float,
    useAmiri: Boolean,
    paperBg: Color,
    paperInk: Color,
    paperAccent: Color,
    paperBannerSurface: Color,
    highlightedAyahId: Int?,
    onSelectAyah: (QuranAyahEntity) -> Unit,
    onLogPageRead: () -> Unit
) {
    val scrollState = rememberScrollState()
    val surahNum = surahMeta?.number ?: ayahs.firstOrNull()?.surahNumber ?: 1

    // Reset scroll to top when switching surah
    LaunchedEffect(surahNum) {
        scrollState.scrollTo(0)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(paperBg)
            .verticalScroll(scrollState)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            color = paperBg,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.2.dp, paperAccent.copy(alpha = 0.38f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Ornate Surah Header Banner
                SurahOrnamentalBanner(
                    surahNameAr = surahMeta?.nameAr ?: ayahs.firstOrNull()?.surahNameAr ?: "سورة الفاتحة",
                    revelationAr = surahMeta?.revelationAr ?: "مكية",
                    ayahCount = surahMeta?.ayahCount ?: ayahs.size,
                    surahNumber = surahNum,
                    paperInk = paperInk,
                    paperAccent = paperAccent,
                    paperBannerSurface = paperBannerSurface
                )

                // Centered Basmala (except Surah At-Tawbah #9 and Al-Fatiha #1 where Basmala is Ayah 1)
                if (surahNum != 1 && surahNum != 9) {
                    Text(
                        text = BASMALA_UTHMANI,
                        style = mushafContinuousStyle(useAmiri = useAmiri, scale = readingScale, baseSp = 23f),
                        color = paperAccent,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )
                }

                if (ayahs.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (quranSeedState is QuranSeedState.Loading || quranSeedState is QuranSeedState.Idle) {
                            CircularProgressIndicator(color = paperAccent, strokeWidth = 2.5.dp, modifier = Modifier.size(32.dp))
                            Text(
                                text = "جارٍ تجهيز النص المصحفي المتصل...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = paperInk.copy(alpha = 0.75f)
                            )
                        } else {
                            Text(
                                text = "اضغط لتحديث المصحف الكامل",
                                style = MaterialTheme.typography.bodyMedium,
                                color = paperInk.copy(alpha = 0.75f)
                            )
                            Button(
                                onClick = { viewModel.ensureQuranLoaded(forceRetry = true) },
                                colors = ButtonDefaults.buttonColors(containerColor = paperAccent)
                            ) {
                                Text("تحديث المصحف", color = paperBg)
                            }
                        }
                    }
                } else {
                    // Continuous Justified Mushaf Text Flow
                    ContinuousMushafTextBlock(
                        ayahs = ayahs,
                        useAmiri = useAmiri,
                        readingScale = readingScale,
                        paperInk = paperInk,
                        paperAccent = paperAccent,
                        highlightedAyahId = highlightedAyahId,
                        onAyahTapped = onSelectAyah
                    )
                }
            }
        }

        // Clean 3-button Equal-Width Bottom Surah Control Bar (48.dp height, 14.dp radius, single-line text)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    if (surahNum > 1) {
                        val prev = surahs.firstOrNull { it.number == surahNum - 1 }
                        viewModel.jumpToSurah(surahNum - 1)
                        if (prev != null) viewModel.jumpToPage(prev.startPage)
                    }
                },
                enabled = surahNum > 1,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("prev_surah_btn")
            ) {
                Text(
                    text = "السورة السابقة",
                    color = paperInk,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = onLogPageRead,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = paperAccent),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("save_wird_page_btn")
            ) {
                Text(
                    text = "حفظ بالورد",
                    color = paperBg,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            OutlinedButton(
                onClick = {
                    if (surahNum < 114) {
                        val next = surahs.firstOrNull { it.number == surahNum + 1 }
                        viewModel.jumpToSurah(surahNum + 1)
                        if (next != null) viewModel.jumpToPage(next.startPage)
                    }
                },
                enabled = surahNum < 114,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("next_surah_btn")
            ) {
                Text(
                    text = "السورة التالية",
                    color = paperInk,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(Modifier.height(90.dp))
    }
}

/**
 * Ornate Surah Header Banner displaying Surah name, Meccan/Medinan revelation, and verse count.
 */
@Composable
private fun SurahOrnamentalBanner(
    surahNameAr: String,
    revelationAr: String,
    ayahCount: Int,
    surahNumber: Int,
    paperInk: Color,
    paperAccent: Color,
    paperBannerSurface: Color
) {
    Surface(
        color = paperBannerSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, paperAccent.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = paperAccent.copy(alpha = 0.16f)
            ) {
                Text(
                    text = revelBadgeText(revelationAr),
                    style = MaterialTheme.typography.labelMedium,
                    color = paperAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "۞ $surahNameAr ۞",
                    style = vocalizedArabicStyle(useAmiri = true, scale = 1.05f, baseSp = 22f, bold = true),
                    color = paperInk
                )
                Text(
                    text = "سورة رقم ${ArabicTextGuard.toArabicDigits(surahNumber)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = paperInk.copy(alpha = 0.65f)
                )
            }

            Surface(
                shape = CircleShape,
                color = paperAccent.copy(alpha = 0.16f)
            ) {
                Text(
                    text = "${ArabicTextGuard.toArabicDigits(ayahCount)} آية",
                    style = MaterialTheme.typography.labelMedium,
                    color = paperAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private fun revelBadgeText(rev: String): String =
    if (rev.contains("مدن")) "مدنية" else "مكية"

/**
 * Core Continuous Mushaf Flow Component:
 * - Renders all ayahs in a single justified AnnotatedString paragraph (`TextAlign.Justify`).
 * - Applies SpanStyle ONLY at full ayah boundaries and ornate verse number markers `﴿١﴾`
 *   (never intra-word), preserving 100% Arabic cursive ligatures and Uthmani Tashkeel.
 * - Detects exact verse tap via TextLayoutResult.getOffsetForPosition.
 */
@Composable
private fun ContinuousMushafTextBlock(
    ayahs: List<QuranAyahEntity>,
    useAmiri: Boolean,
    readingScale: Float,
    paperInk: Color,
    paperAccent: Color,
    highlightedAyahId: Int?,
    onAyahTapped: (QuranAyahEntity) -> Unit
) {
    val surahNum = ayahs.firstOrNull()?.surahNumber ?: 1
    val firstAyahId = ayahs.firstOrNull()?.id ?: 0
    val ayahById = remember(surahNum, ayahs.size, firstAyahId) { ayahs.associateBy { it.id } }

    val annotatedMushaf = remember(surahNum, ayahs.size, firstAyahId, highlightedAyahId, readingScale, paperInk, paperAccent) {
        buildAnnotatedString {
            ayahs.forEachIndexed { index, ayah ->
                val isSelected = ayah.id == highlightedAyahId
                // Strip leading Basmala from Ayah 1 in surahs other than Al-Fatiha (#1) since it's displayed in the centered header
                val rawText = if (index == 0 && ayah.ayahNumber == 1 && surahNum != 1 && surahNum != 9) {
                    stripLeadingBasmalaIfPresent(ayah.textUthmani)
                } else {
                    ayah.textUthmani
                }

                pushStringAnnotation(tag = "AYAH_ID", annotation = ayah.id.toString())

                val verseSpanStyle = if (isSelected) {
                    SpanStyle(
                        color = paperInk,
                        background = paperAccent.copy(alpha = 0.22f)
                    )
                } else {
                    SpanStyle(color = paperInk)
                }

                withStyle(verseSpanStyle) {
                    append(rawText)
                }

                append("\u00A0")
                val markerText = if (ayah.isSajdah) {
                    "۩﴿${ArabicTextGuard.toArabicDigits(ayah.ayahNumber)}﴾"
                } else {
                    "﴿${ArabicTextGuard.toArabicDigits(ayah.ayahNumber)}﴾"
                }
                withStyle(
                    SpanStyle(
                        color = paperAccent,
                        fontWeight = FontWeight.Bold,
                        background = if (isSelected) paperAccent.copy(alpha = 0.22f) else Color.Transparent
                    )
                ) {
                    append(markerText)
                }

                pop()

                if (index < ayahs.lastIndex) {
                    append(" ")
                }
            }
        }
    }

    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

    Text(
        text = annotatedMushaf,
        style = mushafContinuousStyle(useAmiri = useAmiri, scale = readingScale, baseSp = 24f),
        onTextLayout = { textLayoutResult = it },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("continuous_mushaf_text")
            .pointerInput(ayahs) {
                detectTapGestures { tapOffset ->
                    val layout = textLayoutResult ?: return@detectTapGestures
                    val charOffset = layout.getOffsetForPosition(tapOffset)
                    val match = annotatedMushaf
                        .getStringAnnotations(
                            tag = "AYAH_ID",
                            start = (charOffset - 1).coerceAtLeast(0),
                            end = (charOffset + 1).coerceAtMost(annotatedMushaf.length)
                        )
                        .firstOrNull()
                    val tappedId = match?.item?.toIntOrNull()
                    if (tappedId != null) {
                        ayahById[tappedId]?.let { onAyahTapped(it) }
                    }
                }
            }
    )
}

private fun stripLeadingBasmalaIfPresent(text: String): String {
    val trimmed = text.trim()
    val prefixes = listOf(
        "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ",
        "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ ",
        "بسم الله الرحمن الرحيم "
    )
    for (p in prefixes) {
        if (trimmed.startsWith(p) && trimmed.length > p.length + 4) {
            return trimmed.removePrefix(p).trim()
        }
    }
    return trimmed
}

@Composable
private fun MemorizationLabSection(
    cards: List<com.example.data.db.MemorizationCardEntity>,
    activeSurahNum: Int,
    onReview: (com.example.data.db.MemorizationCardEntity, Int) -> Unit,
    onDelete: (String) -> Unit
) {
    val colors = LocalDhikrColors.current
    val scale = LocalReadingScale.current
    var selectedTier by remember { mutableStateOf(SpacedRepetitionEngine.MemorizationTier.SABAQ) }
    var recitationMode by remember { mutableStateOf(SpacedRepetitionEngine.RecitationMode.HIDE_ENDINGS) }
    var revealedKeys by remember { mutableStateOf(setOf<String>()) }

    val mutashabihatHint = MutoonAndHadithSeed.mutashabihatHints[activeSurahNum]
        ?: "تنبيه المتشابهات: قبل بدء الحفظ، قارن خواتيم الآيات المتقاربة واربط المعنى بسياق السورة."

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        IosInsetGroupedCard(title = "مراتب الحفظ (سَبَق • سَبْقي • مَنْزِل)") {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                IosSegmentedControl(
                    options = listOf("سَبَق", "سَبْقي", "مَنْزِل"),
                    selectedIndex = SpacedRepetitionEngine.MemorizationTier.entries.indexOf(selectedTier),
                    onSelect = { selectedTier = SpacedRepetitionEngine.MemorizationTier.entries[it] }
                )
                Text(selectedTier.descAr, style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                Text(mutashabihatHint, style = MaterialTheme.typography.bodySmall, color = colors.gold)
            }
        }

        // 4 Self-Recitation Modes
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SpacedRepetitionEngine.RecitationMode.entries.forEach { m ->
                val sel = m == recitationMode
                Surface(
                    shape = CircleShape,
                    color = if (sel) colors.accent.copy(alpha = 0.2f) else colors.cardBackground,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { recitationMode = m }
                ) {
                    Text(
                        text = m.labelAr,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (sel) colors.accent else colors.secondaryText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        val filtered = cards.filter { it.tier == selectedTier.key }
        if (filtered.isEmpty()) {
            IosInsetGroupedCard {
                Text(
                    text = "لا توجد آيات في مرتبة «${selectedTier.labelAr}» بعد. افتح أي سورة من المصحف المتصل والمس أي آية لإضافتها إلى جدول الحفظ والمراجعة.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryText,
                    modifier = Modifier.padding(18.dp)
                )
            }
        } else {
            val today = LocalDate.now().toEpochDay()
            filtered.forEach { card ->
                val isRevealed = card.key in revealedKeys
                val displayText = SpacedRepetitionEngine.maskAyah(card.textAr, recitationMode, isRevealed)
                val isDue = card.nextReviewEpochDay <= today

                IosInsetGroupedCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                revealedKeys = if (card.key in revealedKeys) revealedKeys - card.key else revealedKeys + card.key
                            }
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(card.titleAr, style = MaterialTheme.typography.labelLarge, color = colors.accent)
                            Text(
                                text = if (isDue) "مستحق للمراجعة اليوم" else "المراجعة بعد ${ArabicTextGuard.toArabicDigits((card.nextReviewEpochDay - today).toInt())} ي",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDue) colors.gold else colors.secondaryText
                            )
                        }
                        Text(
                            text = displayText,
                            style = vocalizedArabicStyle(true, scale, baseSp = 21f),
                            color = colors.primaryText
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onReview(card, 2) },
                                modifier = Modifier.weight(1f)
                            ) { Text("تعثر", color = colors.destructive) }
                            OutlinedButton(
                                onClick = { onReview(card, 3) },
                                modifier = Modifier.weight(1f)
                            ) { Text("جيد", color = colors.gold) }
                            Button(
                                onClick = { onReview(card, 5) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = colors.green)
                            ) { Text("متقن") }
                        }
                    }
                }
            }
        }
    }
}
