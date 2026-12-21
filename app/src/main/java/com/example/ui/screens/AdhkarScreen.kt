package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.AdhkarItemEntity
import com.example.domain.model.AdaptiveMode
import com.example.domain.model.KhawaterCategory
import com.example.domain.model.ShareCardPayload
import com.example.domain.seed.AdhkarAndRuqyahSeed
import com.example.engine.ArabicTextGuard
import com.example.ui.components.IosCollapsingTopBar
import com.example.ui.components.IosHairlineDivider
import com.example.ui.components.IosIconBadge
import com.example.ui.components.IosInsetGroupedCard
import com.example.ui.components.IosSegmentedControl
import com.example.ui.components.TapticEngine
import com.example.ui.theme.LocalDhikrColors
import com.example.ui.theme.LocalReadingScale
import com.example.ui.theme.LocalShowDiacritics
import com.example.ui.theme.LocalUseAmiri
import com.example.ui.theme.vocalizedArabicStyle
import com.example.ui.viewmodel.DhikrAppViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdhkarScreen(viewModel: DhikrAppViewModel) {
    val context = LocalContext.current
    val colors = LocalDhikrColors.current
    val readingScale = LocalReadingScale.current
    val useAmiri = LocalUseAmiri.current
    val showDiacritics = LocalShowDiacritics.current
    val view = LocalView.current

    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val allAdhkar by viewModel.adhkarItems.collectAsStateWithLifecycle()
    val tasbihList by viewModel.tasbihItems.collectAsStateWithLifecycle()
    val tawbahList by viewModel.tawbahHabits.collectAsStateWithLifecycle()
    val khawaterList by viewModel.khawaterItems.collectAsStateWithLifecycle()
    val requestedCat by viewModel.requestedAdhkarCategory.collectAsStateWithLifecycle()
    val openKhawaterSignal by viewModel.openKhawaterSignal.collectAsStateWithLifecycle()

    var selectedSegment by remember { mutableIntStateOf(0) }
    var activeCategoryKey by remember { mutableStateOf<String?>(null) }
    var focusIndex by remember { mutableIntStateOf(0) }
    var infoDhikr by remember { mutableStateOf<AdhkarItemEntity?>(null) }

    var selectedKhawaterCatKey by remember { mutableStateOf("all") }
    var khawaterSearchQuery by remember { mutableStateOf("") }

    var showAddDhikrSheet by remember { mutableStateOf(false) }
    var showAddTawbahSheet by remember { mutableStateOf(false) }
    var fullScreenTasbihMode by remember { mutableStateOf(false) }
    var activeTasbihIdx by remember { mutableIntStateOf(0) }
    var expandedSanctuaryId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(requestedCat) {
        if (requestedCat != null) {
            selectedSegment = 0
            activeCategoryKey = requestedCat
            focusIndex = 0
            viewModel.consumeRequestedAdhkarCategory()
        }
    }

    LaunchedEffect(openKhawaterSignal) {
        if (openKhawaterSignal) {
            activeCategoryKey = null
            fullScreenTasbihMode = false
            selectedSegment = 1
            viewModel.consumeOpenKhawaterSignal()
        }
    }

    if (activeCategoryKey != null) {
        BackHandler { activeCategoryKey = null }
    } else if (fullScreenTasbihMode) {
        BackHandler { fullScreenTasbihMode = false }
    }

    val listState = rememberLazyListState()
    val isCollapsed by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 65 } }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        if (fullScreenTasbihMode && tasbihList.isNotEmpty()) {
            val current = tasbihList[activeTasbihIdx.coerceIn(0, tasbihList.lastIndex)]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background)
                    .clickable {
                        val willComplete = current.count + 1 >= current.target
                        if (willComplete) TapticEngine.confirm(view) else TapticEngine.tick(view)
                        viewModel.incrementTasbih(current)
                    }
                    .padding(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(top = 44.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.resetTasbih(current) }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "تصفير", tint = colors.secondaryText)
                    }
                    Text("وضع التسبيح بلا نظر", style = MaterialTheme.typography.titleMedium, color = colors.accent)
                    IconButton(onClick = { fullScreenTasbihMode = false }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "إغلاق", tint = colors.primaryText)
                    }
                }
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Text(
                        text = current.phraseAr,
                        style = vocalizedArabicStyle(useAmiri, readingScale, baseSp = 26f, bold = true),
                        color = colors.primaryText,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = ArabicTextGuard.toArabicDigits(current.count),
                        style = MaterialTheme.typography.displaySmall,
                        color = colors.accent
                    )
                    Text(
                        text = "الهدف: ${ArabicTextGuard.toArabicDigits(current.target)}  •  الإجمالي: ${ArabicTextGuard.toArabicDigits(current.totalLifetime)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText
                    )
                    Text("المس أي مكان على الشاشة للعدّ", style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                }
            }
        } else if (activeCategoryKey != null) {
            // IMMERSIVE FOCUS READER FOR ADHKAR
            val catItems = allAdhkar.filter { it.categoryKey == activeCategoryKey }
            val safeIdx = focusIndex.coerceIn(0, (catItems.size - 1).coerceAtLeast(0))
            val currentItem = catItems.getOrNull(safeIdx)

            Column(modifier = Modifier.fillMaxSize()) {
                IosCollapsingTopBar(
                    title = currentItem?.categoryTitleAr ?: "الأذكار",
                    collapsed = true,
                    trailingAction = {
                        Row {
                            IconButton(onClick = { activeCategoryKey?.let { viewModel.resetAdhkarCategory(it) } }) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "إعادة ضبط القسم", tint = colors.secondaryText)
                            }
                            IconButton(onClick = { activeCategoryKey = null }) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = colors.primaryText)
                            }
                        }
                    }
                )

                if (currentItem != null) {
                    val remaining = (currentItem.targetCount - currentItem.currentCount).coerceAtLeast(0)
                    val progress = currentItem.currentCount.toFloat() / currentItem.targetCount.coerceAtLeast(1)

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ذكر ${ArabicTextGuard.toArabicDigits(safeIdx + 1)} من ${ArabicTextGuard.toArabicDigits(catItems.size)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.secondaryText
                            )
                            Row {
                                IconButton(
                                    onClick = { viewModel.speakArabic(currentItem.textAr) },
                                    modifier = Modifier.testTag("adhkar_focus_listen_btn")
                                ) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = "استماع صوتي • بدون إنترنت", tint = colors.accent)
                                }
                                IconButton(onClick = { infoDhikr = currentItem }) {
                                    Icon(Icons.Rounded.Info, contentDescription = "المصدر والفضل", tint = colors.gold)
                                }
                                IconButton(onClick = {
                                    viewModel.openShareStudio(
                                        ShareCardPayload(currentItem.categoryTitleAr, currentItem.textAr, currentItem.sourceAr)
                                    )
                                }) {
                                    Icon(Icons.Rounded.Share, contentDescription = "مشاركة", tint = colors.blue)
                                }
                            }
                        }

                        // Tap-anywhere card
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .clickable {
                                    if (remaining > 0) {
                                        if (remaining == 1) TapticEngine.confirm(view) else TapticEngine.tick(view)
                                        viewModel.incrementAdhkar(currentItem) {
                                            if (safeIdx < catItems.lastIndex) {
                                                focusIndex = safeIdx + 1
                                            }
                                        }
                                    } else if (safeIdx < catItems.lastIndex) {
                                        focusIndex = safeIdx + 1
                                    }
                                }
                                .testTag("adhkar_focus_tap_card"),
                            shape = RoundedCornerShape(24.dp),
                            color = colors.cardBackground
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(22.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(currentItem.titleAr, style = MaterialTheme.typography.titleMedium, color = colors.accent)

                                Text(
                                    text = ArabicTextGuard.formatArabicDisplay(currentItem.textAr, showDiacritics),
                                    style = vocalizedArabicStyle(useAmiri, readingScale, baseSp = 22f),
                                    color = colors.primaryText,
                                    textAlign = TextAlign.Center
                                )

                                // Circular progress counter ring
                                Box(modifier = Modifier.size(92.dp), contentAlignment = Alignment.Center) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val sw = 7.dp.toPx()
                                        drawArc(
                                            color = colors.accent.copy(alpha = 0.2f),
                                            startAngle = -90f, sweepAngle = 360f, useCenter = false,
                                            style = Stroke(width = sw, cap = StrokeCap.Round)
                                        )
                                        drawArc(
                                            color = if (remaining == 0) colors.green else colors.accent,
                                            startAngle = -90f, sweepAngle = 360f * progress.coerceIn(0f, 1f), useCenter = false,
                                            style = Stroke(width = sw, cap = StrokeCap.Round)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = if (remaining == 0) "تمّ ✓" else ArabicTextGuard.toArabicDigits(remaining),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = if (remaining == 0) colors.green else colors.primaryText
                                        )
                                        if (remaining > 0) {
                                            Text("متبقّي", style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 84.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedButton(onClick = { if (safeIdx > 0) focusIndex = safeIdx - 1 }, enabled = safeIdx > 0) {
                                Text("السابق", color = colors.primaryText)
                            }
                            TextButton(onClick = { infoDhikr = currentItem }) {
                                Text("المصدر والفضل", color = colors.gold)
                            }
                            OutlinedButton(onClick = { if (safeIdx < catItems.lastIndex) focusIndex = safeIdx + 1 }, enabled = safeIdx < catItems.lastIndex) {
                                Text("التالي", color = colors.primaryText)
                            }
                        }
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().background(colors.background)) {
                IosCollapsingTopBar(title = "الأذكار والخواطر", collapsed = isCollapsed)
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 100.dp, start = 16.dp, end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("الأذكار والخواطر", style = MaterialTheme.typography.displaySmall, color = colors.primaryText)
                            IosSegmentedControl(
                                options = listOf("الأذكار", "خواطر", "ملاذ القلب", "السبحة"),
                                selectedIndex = selectedSegment,
                                onSelect = { selectedSegment = it }
                            )
                        }
                    }

                    when (selectedSegment) {
                        // SEGMENT 0: HISN AL-MUSLIM DAILY ADHKAR
                        0 -> {
                            val isHaidMode = prefs.adaptiveMode == AdaptiveMode.HAID_NIFAS
                            val categories = listOf(
                                AdhkarAndRuqyahSeed.CAT_MORNING to "أذكار الصباح",
                                AdhkarAndRuqyahSeed.CAT_EVENING to "أذكار المساء",
                                AdhkarAndRuqyahSeed.CAT_AFTER_PRAYER to "أذكار دبر الصلوات",
                                AdhkarAndRuqyahSeed.CAT_SLEEP to "أذكار النوم والاستيقاظ",
                                AdhkarAndRuqyahSeed.CAT_WUDU_MOSQUE to "الوضوء والمسجد",
                                AdhkarAndRuqyahSeed.CAT_FOOD_TRAVEL to "الطعام والسفر والمناسبات",
                                AdhkarAndRuqyahSeed.CAT_SALAWAT to "صيغ الصلاة على النبي ﷺ"
                            ).filterNot { isHaidMode && it.first == AdhkarAndRuqyahSeed.CAT_AFTER_PRAYER }

                            if (isHaidMode) {
                                item {
                                    IosInsetGroupedCard {
                                        Text(
                                            text = "تم إخفاء «أذكار دبر الصلوات» تلقائياً أثناء وضع العذر الشرعي، وبقيت جميع الأذكار المشروعة متاحة لكِ.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.purple,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                }
                            }

                            item {
                                IosInsetGroupedCard(
                                    title = "حصن المسلم الموثق",
                                    footer = "استماع صوتي • بدون إنترنت متاح داخل كل ذكر."
                                ) {
                                    categories.forEachIndexed { idx, (key, title) ->
                                        val itemsInCat = allAdhkar.filter { it.categoryKey == key }
                                        val doneCount = itemsInCat.count { it.currentCount >= it.targetCount }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    activeCategoryKey = key
                                                    focusIndex = 0
                                                }
                                                .padding(16.dp)
                                                .testTag("adhkar_cat_$key"),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text(title, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                                                Text(
                                                    text = "أُنجز ${ArabicTextGuard.toArabicDigits(doneCount)} من ${ArabicTextGuard.toArabicDigits(itemsInCat.size)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = if (doneCount == itemsInCat.size && itemsInCat.isNotEmpty()) colors.green else colors.secondaryText
                                                )
                                            }
                                            Text("قراءة واستماع", color = colors.accent, style = MaterialTheme.typography.labelLarge)
                                        }
                                        if (idx < categories.lastIndex) IosHairlineDivider()
                                    }
                                }
                            }
                        }

                        // SEGMENT 1: KHAWATER ("خواطر إيمانية وقرآنية")
                        1 -> {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = khawaterSearchQuery,
                                        onValueChange = { khawaterSearchQuery = it },
                                        placeholder = { Text("ابحث في الخواطر والتدبرات...") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("khawater_search_input")
                                    )

                                    val filterChips = remember {
                                        com.example.domain.seed.KhawaterCatalog.categories
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        filterChips.forEach { cat ->
                                            val selected = selectedKhawaterCatKey == cat.key
                                            Surface(
                                                shape = CircleShape,
                                                color = if (selected) colors.accent else colors.cardBackground,
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .clickable {
                                                        TapticEngine.segment(view)
                                                        selectedKhawaterCatKey = cat.key
                                                    }
                                                    .testTag("khawater_chip_${cat.key}")
                                            ) {
                                                Text(
                                                    text = cat.titleAr,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (selected) Color.White else colors.primaryText,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            val filteredKhawater = khawaterList.filter { item ->
                                val matchesCat = when (selectedKhawaterCatKey) {
                                    "all" -> true
                                    "favorites" -> prefs.favoriteKhawaterIds.contains(item.id)
                                    else -> item.categoryKey == selectedKhawaterCatKey
                                }
                                val normQuery = ArabicTextGuard.normalizeForSearch(khawaterSearchQuery)
                                val matchesSearch = normQuery.isBlank() ||
                                    ArabicTextGuard.normalizeForSearch(item.titleAr).contains(normQuery) ||
                                    ArabicTextGuard.normalizeForSearch(item.quoteAr).contains(normQuery) ||
                                    ArabicTextGuard.normalizeForSearch(item.bodyAr).contains(normQuery) ||
                                    ArabicTextGuard.normalizeForSearch(item.sourceAr).contains(normQuery)
                                matchesCat && matchesSearch
                            }

                            if (filteredKhawater.isEmpty()) {
                                item {
                                    IosInsetGroupedCard {
                                        Text(
                                            text = if (selectedKhawaterCatKey == "favorites") {
                                                "لم تحفظ أي خاطرة في المفضلة بعد. اضغط على «حفظ في المفضلة» في أي خاطرة للرجوع إليها في أي وقت."
                                            } else {
                                                "لا توجد خواطر مطابقة لعبارة البحث."
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.secondaryText,
                                            modifier = Modifier.padding(18.dp)
                                        )
                                    }
                                }
                            } else {
                                items(
                                    items = filteredKhawater,
                                    key = { it.id }
                                ) { item ->
                                    val isFav = prefs.favoriteKhawaterIds.contains(item.id)
                                    IosInsetGroupedCard {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = item.categoryTitleAr,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = colors.accent
                                                    )
                                                    Text(
                                                        text = item.titleAr,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = colors.gold
                                                    )
                                                }
                                                IconButton(
                                                    onClick = {
                                                        TapticEngine.tick(view)
                                                        viewModel.toggleFavoriteKhawater(item.id)
                                                    },
                                                    modifier = Modifier.testTag("khawater_fav_${item.id}")
                                                ) {
                                                    Icon(
                                                        imageVector = if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                        contentDescription = "حفظ في المفضلة",
                                                        tint = if (isFav) colors.gold else colors.secondaryText
                                                    )
                                                }
                                            }

                                            if (item.quoteAr.isNotBlank()) {
                                                Text(
                                                    text = ArabicTextGuard.formatArabicDisplay(item.quoteAr, showDiacritics),
                                                    style = vocalizedArabicStyle(useAmiri, readingScale, baseSp = 20f, bold = true),
                                                    color = colors.accent
                                                )
                                            }

                                            Text(
                                                text = ArabicTextGuard.formatArabicDisplay(item.bodyAr, showDiacritics),
                                                style = vocalizedArabicStyle(useAmiri, readingScale, baseSp = 19f),
                                                color = colors.primaryText
                                            )

                                            Text(
                                                text = "— ${item.sourceAr}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = colors.gold
                                            )

                                            IosHairlineDivider(startIndent = 0.dp)

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Button(
                                                    onClick = { viewModel.playKhawaterAudio(item) },
                                                    shape = RoundedCornerShape(12.dp),
                                                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                    modifier = Modifier.testTag("khawater_listen_${item.id}")
                                                ) {
                                                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("استماع", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                                }

                                                OutlinedButton(
                                                    onClick = { viewModel.toggleFavoriteKhawater(item.id) },
                                                    shape = RoundedCornerShape(12.dp),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                                ) {
                                                    Text(
                                                        text = if (isFav) "في المفضلة ★" else "حفظ في المفضلة",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (isFav) colors.gold else colors.primaryText
                                                    )
                                                }

                                                OutlinedButton(
                                                    onClick = {
                                                        val fullText = if (item.quoteAr.isNotBlank()) {
                                                            "${item.titleAr}\n${item.quoteAr}\n${item.bodyAr}\n— ${item.sourceAr}"
                                                        } else {
                                                            "${item.titleAr}\n${item.bodyAr}\n— ${item.sourceAr}"
                                                        }
                                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                        cm.setPrimaryClip(
                                                            ClipData.newPlainText(item.titleAr, fullText)
                                                        )
                                                        viewModel.notifyCopied("تم نسخ الخاطرة")
                                                    },
                                                    shape = RoundedCornerShape(12.dp),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                    modifier = Modifier.testTag("khawater_copy_${item.id}")
                                                ) {
                                                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp), tint = colors.primaryText)
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("نسخ", style = MaterialTheme.typography.labelMedium, color = colors.primaryText)
                                                }

                                                OutlinedButton(
                                                    onClick = {
                                                        val shareBody = if (item.quoteAr.isNotBlank()) {
                                                            "${item.quoteAr}\n\n${item.bodyAr}"
                                                        } else {
                                                            item.bodyAr
                                                        }
                                                        viewModel.openShareStudio(
                                                            ShareCardPayload(item.titleAr, shareBody, item.sourceAr)
                                                        )
                                                    },
                                                    shape = RoundedCornerShape(12.dp),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                    modifier = Modifier.testTag("khawater_share_${item.id}")
                                                ) {
                                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(15.dp), tint = colors.gold)
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("مشاركة كبطاقة أنيقة", style = MaterialTheme.typography.labelMedium, color = colors.gold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // SEGMENT 2: SANCTUARY OF THE HEART + AUTHENTIC RUQYAH
                        2 -> {
                            item {
                                IosInsetGroupedCard(title = "ملاذ القلب (حسب حالتك الشعورية)") {
                                    AdhkarAndRuqyahSeed.sanctuaryCategories.forEachIndexed { idx, cat ->
                                        val expanded = expandedSanctuaryId == cat.id
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    expandedSanctuaryId = if (expanded) null else cat.id
                                                }
                                                .padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                IosIconBadge(Icons.Rounded.Favorite, colors.purple)
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(cat.emotionTitleAr, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                                                    Text(cat.comfortLineAr, style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                                                }
                                            }
                                            if (expanded) {
                                                cat.items.forEach { item ->
                                                    Surface(shape = RoundedCornerShape(14.dp), color = colors.tertiaryBackground) {
                                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Text(item.titleAr, style = MaterialTheme.typography.labelLarge, color = colors.accent)
                                                                TextButton(onClick = { viewModel.speakArabic(item.textAr) }) {
                                                                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp), tint = colors.accent)
                                                                    Spacer(Modifier.width(4.dp))
                                                                    Text("استماع", color = colors.accent)
                                                                }
                                                            }
                                                            Text(item.textAr, style = vocalizedArabicStyle(useAmiri, readingScale, baseSp = 19f), color = colors.primaryText)
                                                            Text("${item.sourceAr} • ${item.gradeAr}", style = MaterialTheme.typography.labelSmall, color = colors.gold)
                                                            Text(item.benefitAr, style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        if (idx < AdhkarAndRuqyahSeed.sanctuaryCategories.lastIndex) IosHairlineDivider()
                                    }
                                }
                            }

                            item {
                                IosInsetGroupedCard(
                                    title = "الرقية الشرعية الموثقة",
                                    footer = "تنبيه شرعي وطبي: يُجمع دائماً بين الرقية الشرعية والأخذ بأسباب التداوي الطبي المباح."
                                ) {
                                    AdhkarAndRuqyahSeed.ruqyahItems.forEachIndexed { idx, r ->
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                IosIconBadge(Icons.Rounded.Shield, colors.green)
                                                Text(r.titleAr, style = MaterialTheme.typography.titleMedium, color = colors.primaryText, modifier = Modifier.weight(1f))
                                                IconButton(onClick = { viewModel.speakArabic(r.textAr) }) {
                                                    Icon(Icons.Rounded.VolumeUp, contentDescription = "استماع", tint = colors.accent)
                                                }
                                                Text("×${ArabicTextGuard.toArabicDigits(r.recommendedCount)}", style = MaterialTheme.typography.labelLarge, color = colors.gold)
                                            }
                                            Text(r.textAr, style = vocalizedArabicStyle(useAmiri, readingScale, baseSp = 18f), color = colors.primaryText)
                                            Text("${r.sourceAr} (${r.gradeAr}) — ${r.benefitAr}", style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                                        }
                                        if (idx < AdhkarAndRuqyahSeed.ruqyahItems.lastIndex) IosHairlineDivider()
                                    }
                                }
                            }
                        }

                        // SEGMENT 3: MY CUSTOM ADHKAR + TASBIH + TAWBAH RETREAT
                        3 -> {
                            // Tasbih
                            item {
                                val currentTasbih = tasbihList.getOrNull(activeTasbihIdx.coerceIn(0, (tasbihList.size - 1).coerceAtLeast(0)))
                                IosInsetGroupedCard(title = "المسبحة اليومية") {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        if (currentTasbih != null) {
                                            Text(
                                                text = currentTasbih.phraseAr,
                                                style = vocalizedArabicStyle(useAmiri, readingScale, baseSp = 21f, bold = true),
                                                color = colors.primaryText,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceEvenly,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${ArabicTextGuard.toArabicDigits(currentTasbih.count)} / ${ArabicTextGuard.toArabicDigits(currentTasbih.target)}",
                                                    style = MaterialTheme.typography.headlineMedium,
                                                    color = colors.accent
                                                )
                                                Button(
                                                    onClick = {
                                                        TapticEngine.tick(view)
                                                        viewModel.incrementTasbih(currentTasbih)
                                                    },
                                                    shape = CircleShape,
                                                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                                                    modifier = Modifier.height(48.dp)
                                                ) {
                                                    Text("تسبيح (+١)", fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                TextButton(onClick = { activeTasbihIdx = (activeTasbihIdx + 1) % tasbihList.size }) {
                                                    Text("تبديل الصيغة", color = colors.blue)
                                                }
                                                TextButton(onClick = { fullScreenTasbihMode = true }) {
                                                    Text("وضع الشاشة الكاملة بلا نظر", color = colors.gold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Custom Adhkar
                            item {
                                val customList = allAdhkar.filter { it.isCustom }
                                IosInsetGroupedCard(title = "أذكاري الخاصة") {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = { showAddDhikrSheet = true },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null)
                                            Spacer(Modifier.width(6.dp))
                                            Text("إضافة ذكر مخصص")
                                        }
                                        customList.forEach { item ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        activeCategoryKey = AdhkarAndRuqyahSeed.CAT_CUSTOM
                                                        focusIndex = customList.indexOf(item)
                                                    }
                                                    .padding(vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(item.titleAr, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                                                    Text(item.textAr, style = MaterialTheme.typography.bodySmall, color = colors.secondaryText, maxLines = 2)
                                                }
                                                IconButton(onClick = { viewModel.deleteCustomDhikr(item.id) }) {
                                                    Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = colors.destructive)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Optional Tawbah Retreat (Private Local Only)
                            if (prefs.showTawbahRetreat) {
                                item {
                                    val todayEpoch = LocalDate.now().toEpochDay()
                                    IosInsetGroupedCard(
                                        title = "خلوة التوبة والمحاسبة (سرّي على جهازك فقط)",
                                        footer = "جميع سجلات خلوة التوبة محفوظة على جهازك فقط بدون إنترنت وبلا أي تأنيب."
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                IosIconBadge(Icons.Rounded.Lock, colors.purple)
                                                Text("مساحة خاصة لترك الذنوب وبناء أيام نقية", style = MaterialTheme.typography.bodyMedium, color = colors.primaryText, modifier = Modifier.weight(1f))
                                                TextButton(onClick = { showAddTawbahSheet = true }) { Text("+ إضافة", color = colors.accent) }
                                            }
                                            tawbahList.forEach { habit ->
                                                val cleanDays = (todayEpoch - habit.cleanStartEpochDay).toInt().coerceAtLeast(0)
                                                Surface(shape = RoundedCornerShape(14.dp), color = colors.tertiaryBackground) {
                                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                            Text(habit.titleAr, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                                                            Text("${ArabicTextGuard.toArabicDigits(cleanDays)} يوم نقي", style = MaterialTheme.typography.labelLarge, color = colors.green)
                                                        }
                                                        Text(habit.guidanceAr, style = MaterialTheme.typography.bodySmall, color = colors.gold)
                                                        Text("الخطوة العملية: ${habit.practicalStepAr}", style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                            TextButton(onClick = { viewModel.resetTawbahHabitGently(habit) }) {
                                                                Text("البدء من جديد بلطف", color = colors.blue)
                                                            }
                                                            TextButton(onClick = { viewModel.deleteTawbahHabit(habit.id) }) {
                                                                Text("حذف", color = colors.destructive)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Source & Virtue Sheet
    infoDhikr?.let { item ->
        ModalBottomSheet(
            onDismissRequest = { infoDhikr = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.cardBackground
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp).navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("المصدر والفضل", style = MaterialTheme.typography.titleLarge, color = colors.gold)
                Text("التخريج: ${item.sourceAr}", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                Text("الدرجة: ${item.gradeAr}", style = MaterialTheme.typography.labelLarge, color = colors.green)
                Text(item.virtueAr, style = MaterialTheme.typography.bodyLarge, color = colors.secondaryText)
                Spacer(Modifier.height(10.dp))
            }
        }
    }

    // Add Custom Dhikr Sheet
    if (showAddDhikrSheet) {
        var title by remember { mutableStateOf("") }
        var text by remember { mutableStateOf("") }
        var targetStr by remember { mutableStateOf("33") }
        ModalBottomSheet(onDismissRequest = { showAddDhikrSheet = false }, containerColor = colors.cardBackground) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp).navigationBarsPadding(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("إضافة ذكر خاص", style = MaterialTheme.typography.titleLarge, color = colors.primaryText)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("العنوان") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("نص الذكر") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = targetStr, onValueChange = { targetStr = it.filter { c -> c.isDigit() } }, label = { Text("عدد التكرار") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (text.isNotBlank()) {
                            viewModel.addCustomDhikr(title, text, targetStr.toIntOrNull() ?: 33)
                            showAddDhikrSheet = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                ) { Text("حفظ الذكر") }
            }
        }
    }

    // Add Tawbah Habit Sheet
    if (showAddTawbahSheet) {
        var title by remember { mutableStateOf("") }
        var step by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { showAddTawbahSheet = false }, containerColor = colors.cardBackground) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp).navigationBarsPadding(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("هدف إقلاع جديد (خاص على جهازك)", style = MaterialTheme.typography.titleLarge, color = colors.primaryText)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("العادة أو الذنب المراد تركه") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = step, onValueChange = { step = it }, label = { Text("خطوة عملية بديلة عند الضعف") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            viewModel.addTawbahHabit(title, "", step)
                            showAddTawbahSheet = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.purple)
                ) { Text("بدء صفحة جديدة") }
            }
        }
    }
}
