package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.MutoonBook
import com.example.domain.model.NooraniaLesson
import com.example.domain.model.ShareCardPayload
import com.example.domain.seed.MutoonAndHadithSeed
import com.example.domain.seed.NooraniaSeed
import com.example.engine.ArabicTextGuard
import com.example.ui.components.IosCollapsingTopBar
import com.example.ui.components.IosHairlineDivider
import com.example.ui.components.IosIconBadge
import com.example.ui.components.IosInsetGroupedCard
import com.example.ui.components.IosSegmentedControl
import com.example.ui.components.TajweedHtmlView
import com.example.ui.components.TapticEngine
import com.example.ui.theme.LocalDhikrColors
import com.example.ui.theme.LocalReadingScale
import com.example.ui.theme.LocalShowDiacritics
import com.example.ui.theme.LocalUseAmiri
import com.example.ui.theme.vocalizedArabicStyle
import com.example.ui.viewmodel.DhikrAppViewModel

@Composable
fun IlmScreen(
    viewModel: DhikrAppViewModel
) {
    val colors = LocalDhikrColors.current
    val mutoonProgress by viewModel.mutoonProgress.collectAsStateWithLifecycle()
    val nooraniaProgress by viewModel.nooraniaProgress.collectAsStateWithLifecycle()

    var selectedSegment by rememberSaveable { mutableIntStateOf(0) }
    var activeMutoonId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeNooraniaNumber by rememberSaveable { mutableIntStateOf(-1) }

    val activeBook = remember(activeMutoonId) {
        MutoonAndHadithSeed.mutoonBooks.firstOrNull { it.id == activeMutoonId }
    }
    val activeNoorania = remember(activeNooraniaNumber) {
        NooraniaSeed.lessons.firstOrNull { it.number == activeNooraniaNumber }
    }

    if (activeBook != null) {
        MutoonBookDetailView(
            book = activeBook,
            masteredSections = mutoonProgress.filter { it.bookId == activeBook.id && it.mastered }
                .map { it.sectionKey.substringAfter(":") }.toSet(),
            onSpeak = { text, repeat -> viewModel.speakArabic(text, repeatCount = repeat) },
            onReview = { secId, q -> viewModel.recordMutoonReview(activeBook.id, activeBook.level, secId, q) },
            onShare = { title, body ->
                viewModel.openShareStudio(ShareCardPayload(activeBook.titleAr, body, "$title — ${activeBook.authorAr}"))
            },
            onBack = { activeMutoonId = null }
        )
        return
    }

    if (activeNoorania != null) {
        val alreadyPassed = nooraniaProgress.any { it.lessonNumber == activeNoorania.number && it.quizPassed }
        NooraniaLessonDetailView(
            lesson = activeNoorania,
            alreadyPassed = alreadyPassed,
            onSpeak = { text, rate -> viewModel.speakArabic(text, rateOverride = rate, repeatCount = 1) },
            onQuizResult = { passed -> viewModel.markNooraniaPassed(activeNoorania.number, passed) },
            onBack = { activeNooraniaNumber = -1 }
        )
        return
    }

    val listState = rememberLazyListState()
    val collapsed by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 70 } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        IosCollapsingTopBar(title = "العلم الشرعي", collapsed = collapsed)
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "العلم الشرعي",
                        style = MaterialTheme.typography.displaySmall,
                        color = colors.primaryText
                    )
                    IosSegmentedControl(
                        options = listOf("متون طالب العلم", "الحديث والبديل", "القاعدة النورانية"),
                        selectedIndex = selectedSegment,
                        onSelect = { selectedSegment = it }
                    )
                }
            }

            when (selectedSegment) {
                0 -> {
                    item {
                        MutoonOverviewSection(
                            mutoonProgress = mutoonProgress.associateBy { it.sectionKey },
                            onSelectBook = { activeMutoonId = it.id }
                        )
                    }
                }
                1 -> {
                    item {
                        HadithAndVerifierSection(
                            onShare = { payload -> viewModel.openShareStudio(payload) },
                            onSpeak = { text -> viewModel.speakArabic(text) }
                        )
                    }
                }
                else -> {
                    item {
                        NooraniaOverviewSection(
                            passedSet = nooraniaProgress.filter { it.quizPassed }.map { it.lessonNumber }.toSet(),
                            onSelectLesson = { activeNooraniaNumber = it.number }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MutoonOverviewSection(
    mutoonProgress: Map<String, com.example.data.db.MutoonProgressEntity>,
    onSelectBook: (MutoonBook) -> Unit
) {
    val colors = LocalDhikrColors.current
    var bySubject by rememberSaveable { mutableStateOf(false) }
    var selectedSubject by rememberSaveable { mutableStateOf("الكل") }
    var selectedLevel by rememberSaveable { mutableIntStateOf(0) } // 0 = all levels 1..8

    val totalSections = remember { MutoonAndHadithSeed.mutoonBooks.sumOf { it.sections.size }.coerceAtLeast(1) }
    val masteredCount = remember(mutoonProgress) { mutoonProgress.values.count { it.mastered } }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Mastery summary & scholar guidance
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
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IosIconBadge(Icons.Rounded.School, colors.accent)
                        Column {
                            Text("مسار حفظ المتون (٨ مستويات)", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                            Text(
                                "الإتقان: ${ArabicTextGuard.toArabicDigits(masteredCount)} من ${ArabicTextGuard.toArabicDigits(totalSections)} مقطع",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.secondaryText
                            )
                        }
                    }
                }
                LinearProgressIndicator(
                    progress = { (masteredCount.toFloat() / totalSections.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = colors.accent,
                    trackColor = colors.tertiaryBackground
                )
                Text(
                    "تنبيه علمي: التلقي المباشر على أهل العلم والعلماء الراسخين هو الأصل والبركة، و«ذَكِّر» أداة ميسّرة للحفظ والمراجعة اليومية.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.secondaryText
                )
            }
        }

        // Toggle: By Level vs By Subject
        IosSegmentedControl(
            options = listOf("حسب المستويات (١–٨)", "حسب الفن العلمي"),
            selectedIndex = if (bySubject) 1 else 0,
            onSelect = { bySubject = it == 1 }
        )

        if (bySubject) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MutoonAndHadithSeed.mutoonSubjects) { subject ->
                    FilterChip(
                        selected = selectedSubject == subject,
                        onClick = { selectedSubject = subject },
                        label = { Text(subject) }
                    )
                }
            }
            val filtered = remember(selectedSubject) {
                if (selectedSubject == "الكل") MutoonAndHadithSeed.mutoonBooks
                else MutoonAndHadithSeed.mutoonBooks.filter { it.subjectAr == selectedSubject }
            }
            IosInsetGroupedCard(title = "المتون (${ArabicTextGuard.toArabicDigits(filtered.size)})") {
                filtered.forEachIndexed { idx, book ->
                    MutoonBookRow(book = book, mutoonProgress = mutoonProgress, onClick = { onSelectBook(book) })
                    if (idx < filtered.lastIndex) IosHairlineDivider(58.dp)
                }
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedLevel == 0,
                        onClick = { selectedLevel = 0 },
                        label = { Text("جميع المستويات") }
                    )
                }
                items(MutoonAndHadithSeed.mutoonLevels) { lvl ->
                    FilterChip(
                        selected = selectedLevel == lvl.level,
                        onClick = { selectedLevel = lvl.level },
                        label = { Text("المستوى ${ArabicTextGuard.toArabicDigits(lvl.level)}") }
                    )
                }
            }

            val levelsToShow = remember(selectedLevel) {
                if (selectedLevel == 0) MutoonAndHadithSeed.mutoonLevels
                else MutoonAndHadithSeed.mutoonLevels.filter { it.level == selectedLevel }
            }

            levelsToShow.forEach { levelInfo ->
                val booksInLevel = MutoonAndHadithSeed.mutoonBooks.filter { it.level == levelInfo.level }
                IosInsetGroupedCard(
                    title = "${levelInfo.titleAr} • ${levelInfo.subtitleAr}"
                ) {
                    booksInLevel.forEachIndexed { idx, book ->
                        MutoonBookRow(book = book, mutoonProgress = mutoonProgress, onClick = { onSelectBook(book) })
                        if (idx < booksInLevel.lastIndex) IosHairlineDivider(58.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun MutoonBookRow(
    book: MutoonBook,
    mutoonProgress: Map<String, com.example.data.db.MutoonProgressEntity>,
    onClick: () -> Unit
) {
    val colors = LocalDhikrColors.current
    val mastered = book.sections.count { mutoonProgress["${book.id}:${it.id}"]?.mastered == true }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("mutoon_book_${book.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IosIconBadge(
            icon = Icons.Rounded.MenuBook,
            tint = when (book.subjectAr) {
                "العقيدة" -> colors.blue
                "الحديث" -> colors.green
                "التجويد" -> colors.gold
                "النحو" -> colors.purple
                else -> colors.accent
            }
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(book.titleAr, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
            Text(
                "${book.authorAr} • ${book.subjectAr} • م${ArabicTextGuard.toArabicDigits(book.level)}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.secondaryText
            )
        }
        if (mastered >= book.sections.size && book.sections.isNotEmpty()) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = "متقن", tint = colors.green, modifier = Modifier.size(20.dp))
        } else {
            Text(
                "${ArabicTextGuard.toArabicDigits(mastered)}/${ArabicTextGuard.toArabicDigits(book.sections.size)}",
                style = MaterialTheme.typography.labelMedium,
                color = colors.secondaryText
            )
        }
    }
}

@Composable
private fun MutoonBookDetailView(
    book: MutoonBook,
    masteredSections: Set<String>,
    onSpeak: (String, Int) -> Unit,
    onReview: (String, Int) -> Unit,
    onShare: (String, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalDhikrColors.current
    val useAmiri = LocalUseAmiri.current
    val scale = LocalReadingScale.current
    val showDiacritics = LocalShowDiacritics.current
    val view = LocalView.current

    // 0 = full visible, 1 = hide 35%, 2 = hide 65%, 3 = hide 85%
    var hideLevel by rememberSaveable { mutableIntStateOf(0) }
    var repeatTimes by rememberSaveable { mutableIntStateOf(1) }
    var selectedGlossaryPair by remember { mutableStateOf<Pair<String, String>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Header Bar
        Surface(color = colors.frostedBarBg, tonalElevation = 0.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 42.dp, bottom = 10.dp, start = 8.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("mutoon_detail_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = colors.accent)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(book.titleAr, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                    Text(book.authorAr, style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 3-Point Zubdah Card
            item {
                IosInsetGroupedCard(title = "زبدة المتن في ٣ نقاط") {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        book.zubdahPoints.forEachIndexed { i, point ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "${ArabicTextGuard.toArabicDigits(i + 1)}.",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.gold
                                )
                                Text(point, style = MaterialTheme.typography.bodyMedium, color = colors.primaryText)
                            }
                        }
                    }
                }
            }

            // Memorization Test Hide Level + TTS Repeat Controls
            item {
                IosInsetGroupedCard(title = "أدوات الحفظ والاستماع المتكرر") {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("اختبر حفظي (إخفاء تدريجي للكلمات):", style = MaterialTheme.typography.labelLarge, color = colors.secondaryText)
                        IosSegmentedControl(
                            options = listOf("كامل", "خفيف", "متوسط", "متقدم"),
                            selectedIndex = hideLevel,
                            onSelect = { hideLevel = it }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("تكرار القراءة الصوتية:", style = MaterialTheme.typography.labelLarge, color = colors.secondaryText)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(1, 3, 5).forEach { rep ->
                                    FilterChip(
                                        selected = repeatTimes == rep,
                                        onClick = { repeatTimes = rep },
                                        label = { Text("${ArabicTextGuard.toArabicDigits(rep)}×") }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Segmented Study Cards
            items(book.sections, key = { it.id }) { section ->
                val isMastered = section.id in masteredSections
                val displayBody = remember(section.textAr, showDiacritics, hideLevel) {
                    val base = ArabicTextGuard.formatArabicDisplay(section.textAr, showDiacritics)
                    maskArabicWords(base, hideLevel)
                }

                IosInsetGroupedCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(section.headingAr, style = MaterialTheme.typography.titleMedium, color = colors.accent)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isMastered) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "متقن", tint = colors.green, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                }
                                IconButton(
                                    onClick = { onSpeak(section.textAr, repeatTimes) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "استماع", tint = colors.accent)
                                }
                                IconButton(
                                    onClick = { onShare(section.headingAr, section.textAr) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = "مشاركة", tint = colors.secondaryText)
                                }
                            }
                        }

                        Text(
                            text = displayBody,
                            style = vocalizedArabicStyle(useAmiri = useAmiri, scale = scale, baseSp = 20f),
                            color = colors.primaryText
                        )

                        // Interactive Glossary Chips
                        if (section.glossary.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("معاني الكلمات الغريبة (اضغط للشرح):", style = MaterialTheme.typography.labelMedium, color = colors.secondaryText)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(section.glossary.entries.toList()) { (word, meaning) ->
                                        FilterChip(
                                            selected = selectedGlossaryPair?.first == word,
                                            onClick = {
                                                selectedGlossaryPair = if (selectedGlossaryPair?.first == word) null else (word to meaning)
                                            },
                                            label = { Text(word) }
                                        )
                                    }
                                }
                                selectedGlossaryPair?.takeIf { section.glossary.containsKey(it.first) }?.let { (w, m) ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.tertiaryBackground
                                    ) {
                                        Text(
                                            text = "«$w»: $m",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.primaryText,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }
                        }

                        IosHairlineDivider(0.dp)

                        // Mastery Rating Row
                        Text("قيّم إتقانك لهذا المقطع لجدولة المراجعة القادمة:", style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    TapticEngine.tick(view)
                                    onReview(section.id, 2)
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("أحتاج مراجعة", color = colors.gold) }

                            OutlinedButton(
                                onClick = {
                                    TapticEngine.tick(view)
                                    onReview(section.id, 4)
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("جيد", color = colors.blue) }

                            Button(
                                onClick = {
                                    TapticEngine.confirm(view)
                                    onReview(section.id, 5)
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = colors.green)
                            ) { Text("أتقنته", color = Color.White, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(60.dp)) }
        }
    }
}

private fun maskArabicWords(text: String, hideLevel: Int): String {
    if (hideLevel <= 0) return text
    val words = text.split(" ")
    val modulo = when (hideLevel) {
        1 -> 3
        2 -> 2
        else -> 1
    }
    return words.mapIndexed { idx, w ->
        if (w.length <= 2) w
        else if (hideLevel >= 3 && idx % 5 != 0) "ـــــ"
        else if (idx % modulo == 1) "ـــــ"
        else w
    }.joinToString(" ")
}

@Composable
private fun HadithAndVerifierSection(
    onShare: (ShareCardPayload) -> Unit,
    onSpeak: (String) -> Unit
) {
    val colors = LocalDhikrColors.current
    val useAmiri = LocalUseAmiri.current
    val scale = LocalReadingScale.current
    val showDiacritics = LocalShowDiacritics.current

    var query by rememberSaveable { mutableStateOf("") }
    var selectedBookId by rememberSaveable { mutableStateOf("all") }
    var showVerifierMode by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        IosSegmentedControl(
            options = listOf("دواوين السنة المختارة", "أحاديث لا تصح والبديل الصحيح"),
            selectedIndex = if (showVerifierMode) 1 else 0,
            onSelect = { showVerifierMode = it == 1 }
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(if (showVerifierMode) "ابحث للتحقق من حديث منتشر..." else "ابحث في متن أو فوائد الأحاديث...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("hadith_search_input")
        )

        if (showVerifierMode) {
            val normQ = ArabicTextGuard.normalizeForSearch(query)
            val filteredWeak = remember(normQ) {
                MutoonAndHadithSeed.weakHadithChecks.filter { item ->
                    normQ.isBlank() ||
                        ArabicTextGuard.normalizeForSearch(item.spreadTextAr).contains(normQ) ||
                        ArabicTextGuard.normalizeForSearch(item.authenticAlternativeAr).contains(normQ)
                }
            }
            filteredWeak.forEach { item ->
                IosInsetGroupedCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = colors.destructive, modifier = Modifier.size(20.dp))
                            Text(item.rulingAr, style = MaterialTheme.typography.labelLarge, color = colors.destructive)
                        }
                        Text(
                            text = item.spreadTextAr,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.primaryText
                        )
                        Text(
                            text = item.explanationAr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.green.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.GppGood, contentDescription = null, tint = colors.green, modifier = Modifier.size(18.dp))
                                    Text("البديل النبوي الصحيح:", style = MaterialTheme.typography.labelLarge, color = colors.green)
                                }
                                Text(
                                    text = ArabicTextGuard.formatArabicDisplay(item.authenticAlternativeAr, showDiacritics),
                                    style = vocalizedArabicStyle(useAmiri, scale, 18f),
                                    color = colors.primaryText
                                )
                                Text(item.authenticSourceAr, style = MaterialTheme.typography.bodySmall, color = colors.gold)
                            }
                        }
                    }
                }
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedBookId == "all",
                        onClick = { selectedBookId = "all" },
                        label = { Text("الكل") }
                    )
                }
                items(MutoonAndHadithSeed.hadithBooks) { book ->
                    FilterChip(
                        selected = selectedBookId == book.id,
                        onClick = { selectedBookId = book.id },
                        label = { Text(book.titleAr) }
                    )
                }
            }

            val normQ = ArabicTextGuard.normalizeForSearch(query)
            val books = remember(selectedBookId) {
                if (selectedBookId == "all") MutoonAndHadithSeed.hadithBooks
                else MutoonAndHadithSeed.hadithBooks.filter { it.id == selectedBookId }
            }
            val itemsList = remember(books, normQ) {
                books.flatMap { it.items }.filter { h ->
                    normQ.isBlank() ||
                        ArabicTextGuard.normalizeForSearch(h.titleAr).contains(normQ) ||
                        ArabicTextGuard.normalizeForSearch(h.textAr).contains(normQ) ||
                        ArabicTextGuard.normalizeForSearch(h.benefitsAr).contains(normQ)
                }
            }

            itemsList.forEach { hadith ->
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
                            Text(hadith.titleAr, style = MaterialTheme.typography.titleMedium, color = colors.accent)
                            Surface(
                                shape = CircleShape,
                                color = colors.green.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    hadith.gradeAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.green,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = ArabicTextGuard.formatArabicDisplay(hadith.textAr, showDiacritics),
                            style = vocalizedArabicStyle(useAmiri, scale, 19.5f),
                            color = colors.primaryText
                        )
                        Text(
                            text = "الراوي: ${hadith.narratorAr} • ${hadith.sourceAr}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.gold
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.tertiaryBackground
                        ) {
                            Text(
                                text = "فائدة: ${hadith.benefitsAr}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.secondaryText,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(onClick = { onSpeak(hadith.textAr) }) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "قراءة الحديث", tint = colors.accent)
                            }
                            IconButton(onClick = {
                                onShare(ShareCardPayload("حديث نبوي شريف", hadith.textAr, "${hadith.sourceAr} (${hadith.gradeAr})"))
                            }) {
                                Icon(Icons.Rounded.Share, contentDescription = "مشاركة بطاقة", tint = colors.accent)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NooraniaOverviewSection(
    passedSet: Set<Int>,
    onSelectLesson: (NooraniaLesson) -> Unit
) {
    val colors = LocalDhikrColors.current
    val total = NooraniaSeed.lessons.size.coerceAtLeast(1)
    val passedCount = passedSet.size

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        IosInsetGroupedCard {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IosIconBadge(Icons.Rounded.RecordVoiceOver, colors.gold)
                    Column {
                        Text("القاعدة النورانية التفاعلية (١٧ درساً)", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                        Text(
                            "أُتقن ${ArabicTextGuard.toArabicDigits(passedCount)} من ${ArabicTextGuard.toArabicDigits(total)} درساً",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.secondaryText
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { (passedCount.toFloat() / total.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = colors.gold,
                    trackColor = colors.tertiaryBackground
                )
                Text(
                    "تلوين الحركات وأحكام التجويد عبر عارض محلي يحافظ على اتصال الحروف العربية، مع اختبار سمعي وبصري في نهاية كل درس.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.secondaryText
                )
            }
        }

        IosInsetGroupedCard(title = "الدروس السبعة عشر") {
            NooraniaSeed.lessons.forEachIndexed { idx, lesson ->
                val passed = lesson.number in passedSet
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectLesson(lesson) }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("noorania_lesson_${lesson.number}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (passed) colors.green.copy(alpha = 0.2f) else colors.tertiaryBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        if (passed) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "مكتمل", tint = colors.green, modifier = Modifier.size(20.dp))
                        } else {
                            Text(
                                ArabicTextGuard.toArabicDigits(lesson.number),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primaryText
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(lesson.titleAr, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                        Text(lesson.objectiveAr, style = MaterialTheme.typography.bodySmall, color = colors.secondaryText, maxLines = 2)
                    }
                }
                if (idx < NooraniaSeed.lessons.lastIndex) IosHairlineDivider(58.dp)
            }
        }
    }
}

@Composable
private fun NooraniaLessonDetailView(
    lesson: NooraniaLesson,
    alreadyPassed: Boolean,
    onSpeak: (String, Float) -> Unit,
    onQuizResult: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalDhikrColors.current
    val view = LocalView.current

    var speedIndex by rememberSaveable { mutableIntStateOf(1) } // 0 = 0.65f, 1 = 0.85f, 2 = 1.0f
    val speechRate = when (speedIndex) {
        0 -> 0.65f
        1 -> 0.85f
        else -> 1.0f
    }
    var selectedAnswer by rememberSaveable(lesson.number) { mutableIntStateOf(-1) }
    val isCorrect = selectedAnswer == lesson.correctOptionIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Surface(color = colors.frostedBarBg, tonalElevation = 0.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 42.dp, bottom = 10.dp, start = 8.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("noorania_detail_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = colors.accent)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(lesson.titleAr, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                    Text(
                        if (alreadyPassed) "تم اجتياز الدرس ✓" else "تدريب تفاعلي واختبار قصير",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (alreadyPassed) colors.green else colors.secondaryText
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                IosInsetGroupedCard(title = "الهدف وسرعة النطق") {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(lesson.objectiveAr, style = MaterialTheme.typography.bodyLarge, color = colors.primaryText)
                        IosSegmentedControl(
                            options = listOf("بطيء جداً", "متوسط (موصى)", "طبيعي"),
                            selectedIndex = speedIndex,
                            onSelect = { speedIndex = it }
                        )
                    }
                }
            }

            items(lesson.htmlExamples) { example ->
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
                            Text(example.labelAr, style = MaterialTheme.typography.titleMedium, color = colors.gold)
                            Button(
                                onClick = {
                                    TapticEngine.tick(view)
                                    onSpeak(example.spokenAr, speechRate)
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("استمع")
                            }
                        }

                        // Intra-word colored Arabic ligature-safe WebView
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.tertiaryBackground)
                                .padding(vertical = 10.dp, horizontal = 8.dp)
                        ) {
                            TajweedHtmlView(
                                coloredHtml = example.coloredHtml,
                                fontSizeSp = 28f,
                                modifier = Modifier.height(78.dp)
                            )
                        }

                        Text(
                            text = "القاعدة: ${example.ruleHintAr}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText
                        )
                    }
                }
            }

            // End-of-lesson audiovisual mastery quiz
            item {
                IosInsetGroupedCard(title = "اختبار الإتقان السمعي والبصري") {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(lesson.quizPromptAr, style = MaterialTheme.typography.titleMedium, color = colors.primaryText, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onSpeak(lesson.quizSpokenAr, speechRate) }) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "نطق المثال", tint = colors.gold)
                            }
                        }

                        lesson.quizOptions.forEachIndexed { idx, opt ->
                            val chosen = selectedAnswer == idx
                            val borderColor = when {
                                chosen && isCorrect -> colors.green
                                chosen && !isCorrect -> colors.destructive
                                else -> colors.separator
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (chosen) borderColor.copy(alpha = 0.14f) else colors.tertiaryBackground,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                                    .clickable {
                                        selectedAnswer = idx
                                        val ok = idx == lesson.correctOptionIndex
                                        if (ok) TapticEngine.confirm(view) else TapticEngine.reject(view)
                                        onQuizResult(ok)
                                    }
                                    .testTag("noorania_quiz_opt_$idx")
                            ) {
                                Text(
                                    text = opt,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.primaryText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }

                        if (selectedAnswer >= 0) {
                            Text(
                                text = if (isCorrect) "إجابة صحيحة! بارك الله فيك، تم توثيق إتقان الدرس." else "حاول مرة أخرى واستمع للنطق بتمعّن.",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isCorrect) colors.green else colors.destructive
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(60.dp)) }
        }
    }
}
