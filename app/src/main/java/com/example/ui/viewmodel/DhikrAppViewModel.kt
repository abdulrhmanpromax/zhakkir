package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.DhikrApplication
import com.example.data.repository.QuranSeedState
import com.example.domain.seed.QuranSurahCatalog
import com.example.data.db.AdhkarItemEntity
import com.example.data.db.DailyLogEntity
import com.example.data.db.MemorizationCardEntity
import com.example.data.db.MutoonProgressEntity
import com.example.data.db.NooraniaProgressEntity
import com.example.data.db.QadaFastingEntity
import com.example.data.db.QuranAyahEntity
import com.example.data.db.QuranBookmarkEntity
import com.example.data.db.QuranReflectionEntity
import com.example.data.db.ReminderRuleEntity
import com.example.data.db.TasbihItemEntity
import com.example.data.db.TawbahHabitEntity
import com.example.data.prefs.UserPreferences
import com.example.domain.model.AccentOption
import com.example.domain.model.AdaptiveMode
import com.example.domain.model.AsrMadhabOption
import com.example.domain.model.BuiltInTone
import com.example.domain.model.DailyPrayerSchedule
import com.example.domain.model.DarkTone
import com.example.domain.model.GhareebWord
import com.example.domain.model.HighLatOption
import com.example.domain.model.HijriDateInfo
import com.example.domain.model.MainTab
import com.example.domain.model.OfflineCity
import com.example.domain.model.PrayerAlertMode
import com.example.domain.model.PrayerCalcMethod
import com.example.domain.model.PrayerKey
import com.example.domain.model.QiblaCompassState
import com.example.domain.model.SalawatFormula
import com.example.domain.model.ShareCardPayload
import com.example.domain.model.SurahSummary
import com.example.domain.model.ThemeMode
import com.example.widget.WidgetUpdater
import com.example.worker.ExactAlarmScheduler
import com.example.worker.NotificationManagerHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalCoroutinesApi::class)
class DhikrAppViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as DhikrApplication
    private val prefsRepo = app.preferencesRepository
    private val repo = app.dhikrRepository
    val hijriEngine = app.hijriEngine
    private val prayerEngine = app.prayerTimeEngine
    private val qiblaEngine = app.qiblaEngine
    val audioEngine = app.audioEngine
    private val backupManager = app.backupManager

    private val _selectedTab = MutableStateFlow(MainTab.TODAY)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _sharePayload = MutableStateFlow<ShareCardPayload?>(null)
    val sharePayload: StateFlow<ShareCardPayload?> = _sharePayload.asStateFlow()

    private val _isDataReady = MutableStateFlow(false)
    val isDataReady: StateFlow<Boolean> = _isDataReady.asStateFlow()

    // Live 1-second ticker for Apple Live Activity prayer countdown
    private val clockTicker: Flow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1_000L)
        }
    }

    val prefs: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        UserPreferences()
    )

    val hijriDate: StateFlow<HijriDateInfo> = prefs
        .map { it.hijriOffsetDays }
        .distinctUntilChanged()
        .map { offset -> hijriEngine.getHijriDate(LocalDate.now(), offset) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            hijriEngine.getHijriDate(LocalDate.now(), 0)
        )

    val prayerSchedule: StateFlow<DailyPrayerSchedule> = combine(prefs, clockTicker) { p, now ->
        val cityZone = com.example.domain.seed.CitiesAndNamesSeed.resolveZoneId(
            cityId = p.cityId,
            countryCode = p.countryCode,
            longitude = p.longitude
        )
        prayerEngine.computeSchedule(
            cityNameAr = p.cityNameAr,
            latitude = p.latitude,
            longitude = p.longitude,
            method = p.calcMethod,
            madhab = p.asrMadhab,
            highLatitude = p.highLatOption,
            adjustments = p.prayerAdjustments,
            hijriOffsetDays = p.hijriOffsetDays,
            nowMillis = now,
            zoneId = cityZone
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        prayerEngine.computeSchedule(
            cityNameAr = "مكة المكرمة",
            latitude = 21.4225,
            longitude = 39.8262,
            method = PrayerCalcMethod.UMM_AL_QURA,
            madhab = AsrMadhabOption.SHAFI,
            highLatitude = HighLatOption.MIDDLE_OF_NIGHT,
            adjustments = com.example.engine.PrayerAdjustmentConfig(),
            zoneId = java.time.ZoneId.of("Asia/Riyadh")
        )
    )

    // Lifecycle-aware Qibla Compass stream: automatically unregisters hardware sensors in background
    val qiblaState: StateFlow<QiblaCompassState> = prefs
        .map { it.latitude to it.longitude }
        .distinctUntilChanged()
        .flatMapLatest { (lat, lon) -> qiblaEngine.observeQibla(lat, lon) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            QiblaCompassState()
        )

    val quranSeedState: StateFlow<QuranSeedState> = repo.quranSeedState

    // Always exposes all 114 surahs immediately (enriched with live Room data as soon as seeded)
    val surahSummaries: StateFlow<List<SurahSummary>> = repo.surahSummaries
        .map { dbSurahs ->
            if (dbSurahs.size >= 114) {
                dbSurahs
            } else {
                val byNum = dbSurahs.associateBy { it.number }
                QuranSurahCatalog.all114Surahs.map { catalogItem ->
                    byNum[catalogItem.number] ?: catalogItem
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), QuranSurahCatalog.all114Surahs)

    val bookmarks: StateFlow<List<QuranBookmarkEntity>> = repo.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reflections: StateFlow<List<QuranReflectionEntity>> = repo.reflections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val memorizationCards: StateFlow<List<MemorizationCardEntity>> = repo.memorizationCards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adhkarItems: StateFlow<List<AdhkarItemEntity>> = repo.adhkarItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reminderRules: StateFlow<List<ReminderRuleEntity>> = repo.reminderRules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentDailyLogs: StateFlow<List<DailyLogEntity>> = repo.recentDailyLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasbihItems: StateFlow<List<TasbihItemEntity>> = repo.tasbihItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tawbahHabits: StateFlow<List<TawbahHabitEntity>> = repo.tawbahHabits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val qadaFasting: StateFlow<QadaFastingEntity> = repo.qadaFasting
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), QadaFastingEntity())

    val mutoonProgress: StateFlow<List<MutoonProgressEntity>> = repo.mutoonProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val nooraniaProgress: StateFlow<List<NooraniaProgressEntity>> = repo.nooraniaProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Quran Reader navigation state
    private val _activeSurahNumber = MutableStateFlow(1)
    val activeSurahNumber: StateFlow<Int> = _activeSurahNumber.asStateFlow()

    private val _activePageNumber = MutableStateFlow(1)
    val activePageNumber: StateFlow<Int> = _activePageNumber.asStateFlow()

    val activeSurahAyahs: StateFlow<List<QuranAyahEntity>> = _activeSurahNumber
        .flatMapLatest { repo.observeSurah(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activePageAyahs: StateFlow<List<QuranAyahEntity>> = _activePageNumber
        .flatMapLatest { repo.observePage(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _quranSearchResults = MutableStateFlow<List<QuranAyahEntity>>(emptyList())
    val quranSearchResults: StateFlow<List<QuranAyahEntity>> = _quranSearchResults.asStateFlow()

    // Adhkar quick jump category (e.g. from Today contextual card)
    private val _requestedAdhkarCategory = MutableStateFlow<String?>(null)
    val requestedAdhkarCategory: StateFlow<String?> = _requestedAdhkarCategory.asStateFlow()

    // Quick open Quran reader request (e.g. Friday Kahf or Seniors shortcuts)
    private val _openQuranReaderSignal = MutableStateFlow(false)
    val openQuranReaderSignal: StateFlow<Boolean> = _openQuranReaderSignal.asStateFlow()

    // Quick open Khawater section signal
    private val _openKhawaterSignal = MutableStateFlow(false)
    val openKhawaterSignal: StateFlow<Boolean> = _openKhawaterSignal.asStateFlow()

    private val _khawaterItems = MutableStateFlow(com.example.domain.seed.KhawaterCatalog.fallbackSeedItems)
    val khawaterItems: StateFlow<List<com.example.domain.model.KhawaterItem>> = _khawaterItems.asStateFlow()

    val dailyKhawater: StateFlow<com.example.domain.model.KhawaterItem> = _khawaterItems
        .map { com.example.domain.seed.KhawaterCatalog.pickDailyKhawater(it) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            com.example.domain.seed.KhawaterCatalog.pickDailyKhawater(com.example.domain.seed.KhawaterCatalog.fallbackSeedItems)
        )

    val activeArabicVoiceLabel: StateFlow<String> =
        MutableStateFlow("استماع صوتي • بدون إنترنت").asStateFlow()

    init {
        viewModelScope.launch {
            try {
                repo.ensureInitialized()
                _khawaterItems.value = com.example.domain.seed.KhawaterCatalog.loadAll(app)
                val p = prefsRepo.getSnapshot()
                _activeSurahNumber.value = p.lastReadSurah
                _activePageNumber.value = p.lastReadPage
                _isDataReady.value = true
                ExactAlarmScheduler.scheduleNextSingleShot(app)
                WidgetUpdater.updateAllWidgets(app)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e("DhikrAppViewModel", "Error during app initialization", e)
                _isDataReady.value = true
            }
        }
    }

    fun notifyCopied(message: String) = showToast(message)

    fun selectArabicMaleVoice(voiceName: String) = launchSafe {
        prefsRepo.updatePreferredMaleVoiceName(voiceName)
        speakArabic("اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ")
    }

    fun resetAllPrayerAdjustments() = launchSafe {
        PrayerKey.entries.forEach { key ->
            prefsRepo.updatePrayerAdjustment(key, 0)
        }
        ExactAlarmScheduler.scheduleNextSingleShot(app)
        WidgetUpdater.updateAllWidgets(app)
        showToast("تمت إعادة ضبط تعديلات الدقائق إلى الصفر")
    }

    fun ensureQuranLoaded(forceRetry: Boolean = false) {
        viewModelScope.launch {
            try {
                repo.ensureQuranSeeded(forceRetry = forceRetry)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e("DhikrAppViewModel", "Error ensuring Quran seeded", e)
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun showToast(msg: String) {
        viewModelScope.launch {
            _toastMessage.value = msg
            delay(2600)
            if (_toastMessage.value == msg) _toastMessage.value = null
        }
    }

    fun openShareStudio(payload: ShareCardPayload) {
        _sharePayload.value = payload
    }

    fun dismissShareStudio() {
        _sharePayload.value = null
    }

    fun isGoldenFridayWindow(): Boolean {
        val dow = LocalDate.now().dayOfWeek
        val hour = LocalTime.now().hour
        return (dow == DayOfWeek.THURSDAY && hour >= 18) || (dow == DayOfWeek.FRIDAY && hour < 18)
    }

    fun computeCurrentStreak(logs: List<DailyLogEntity>): Int {
        if (logs.isEmpty()) return 0
        val map = logs.associateBy { it.dateIso }
        var streak = 0
        var day = LocalDate.now()
        for (i in 0 until 90) {
            val entry = map[day.toString()]
            val active = entry != null && (
                entry.frozenByExcuse ||
                    entry.quranPagesRead > 0 ||
                    entry.adhkarCompleted > 0 ||
                    entry.salawatCount > 0
                )
            if (active) {
                streak += 1
            } else if (i > 0) {
                break
            }
            day = day.minusDays(1)
        }
        return streak
    }

    // Navigation shortcuts
    fun jumpToSurah(surahNumber: Int) {
        _activeSurahNumber.value = surahNumber.coerceIn(1, 114)
        _openQuranReaderSignal.value = true
        _selectedTab.value = MainTab.QURAN
        viewModelScope.launch {
            try {
                prefsRepo.updateLastQuranPosition(surahNumber, _activePageNumber.value)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun consumeOpenQuranSignal() {
        _openQuranReaderSignal.value = false
    }

    fun jumpToPage(page: Int) {
        val safePage = page.coerceIn(1, 604)
        _activePageNumber.value = safePage
        viewModelScope.launch {
            try {
                prefsRepo.updateLastQuranPosition(_activeSurahNumber.value, safePage)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun jumpToAdhkarCategory(categoryKey: String) {
        _requestedAdhkarCategory.value = categoryKey
        _selectedTab.value = MainTab.ADHKAR
    }

    fun consumeRequestedAdhkarCategory() {
        _requestedAdhkarCategory.value = null
    }

    fun jumpToKhawater() {
        _openKhawaterSignal.value = true
        _selectedTab.value = MainTab.ADHKAR
    }

    fun consumeOpenKhawaterSignal() {
        _openKhawaterSignal.value = false
    }

    fun toggleFavoriteKhawater(id: String) = launchSafe {
        val added = prefsRepo.toggleFavoriteKhawater(id)
        showToast(if (added) "أُضيفت الخاطرة إلى المفضلة" else "أُزيلت الخاطرة من المفضلة")
    }

    fun playKhawaterAudio(item: com.example.domain.model.KhawaterItem) {
        audioEngine.offlineRealAudioManager.playByKeyOrText(
            keyOrText = item.audioKey,
            titleAr = item.titleAr,
            subtitleAr = item.categoryTitleAr,
            repeatCount = 1,
            speed = prefs.value.speechRate.coerceIn(0.75f, 1.35f),
            onUnavailable = { msg -> showToast(msg) }
        )
    }

    // Salawat & Daily Activity
    fun incrementSalawat(amount: Int = 1) {
        viewModelScope.launch {
            try {
                repo.recordDailyActivity(addSalawat = amount)
                WidgetUpdater.updateAllWidgets(app)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun logQuranPagesRead(pages: Int = 1) {
        viewModelScope.launch {
            try {
                repo.recordDailyActivity(addQuranPages = pages)
                val p = prefs.value
                prefsRepo.updateKhatmahPlan(p.khatmahTargetDays, (p.khatmahPagesCompleted + pages).coerceAtMost(604))
                showToast("تم تسجيل قراءة $pages صفحة في وردك اليومي")
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun updateRetroactiveDay(dateIso: String, quranPages: Int, adhkarDone: Int, salawat: Int) {
        viewModelScope.launch {
            try {
                repo.updateRetroactiveDay(dateIso, quranPages, adhkarDone, salawat)
                showToast("تم تحديث سجل اليوم بنجاح")
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun resetTodayProgress() {
        viewModelScope.launch {
            try {
                repo.resetTodayProgress()
                WidgetUpdater.updateAllWidgets(app)
                showToast("تم تصفير تقدم اليوم")
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    // Quran Search, Tafsir, Bookmarks, Reflections, Memorization
    fun searchQuran(query: String) {
        viewModelScope.launch {
            try {
                _quranSearchResults.value = repo.searchQuran(query)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    suspend fun loadTafsir(surah: Int, ayah: Int): String = repo.getTafsirForAyah(surah, ayah)
    suspend fun loadGhareeb(surah: Int, ayah: Int): List<GhareebWord> = repo.getGhareebForAyah(surah, ayah)

    fun saveBookmark(tagType: String, labelAr: String, ayah: QuranAyahEntity) {
        viewModelScope.launch {
            try {
                repo.saveBookmark(tagType, labelAr, ayah)
                showToast("تم حفظ فاصل «$labelAr»")
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun addReflection(ayah: QuranAyahEntity, note: String) {
        viewModelScope.launch {
            try {
                repo.addReflection(ayah, note)
                showToast("تم حفظ الخاطرة التدبرية محلياً")
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun deleteReflection(id: Long) {
        viewModelScope.launch {
            try {
                repo.deleteReflection(id)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun addToMemorizationLab(ayah: QuranAyahEntity) {
        viewModelScope.launch {
            try {
                repo.addAyahToMemorization(ayah)
                showToast("أُضيفت الآية إلى جدول الحفظ والمراجعة")
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun reviewMemorizationCard(card: MemorizationCardEntity, quality: Int) {
        viewModelScope.launch {
            try {
                repo.reviewMemorizationCard(card, quality)
                showToast("تم تسجيل المراجعة وتحديث موعد التكرار القادم")
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun deleteMemorizationCard(key: String) {
        viewModelScope.launch {
            try {
                repo.deleteMemorizationCard(key)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    // Adhkar, Tasbih, Tawbah, Qada Fasting
    fun incrementAdhkar(item: AdhkarItemEntity, onCompleted: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                val completed = repo.incrementAdhkar(item)
                if (completed) onCompleted()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun resetAdhkarCategory(categoryKey: String) {
        viewModelScope.launch {
            try {
                repo.resetAdhkarCategory(categoryKey)
                showToast("تمت إعادة ضبط عدّاد القسم")
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun addCustomDhikr(title: String, text: String, target: Int) {
        viewModelScope.launch {
            try {
                repo.addCustomDhikr(title, text, target)
                showToast("تمت إضافة ذكرك المخصص")
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun deleteCustomDhikr(id: Long) {
        viewModelScope.launch {
            try {
                repo.deleteCustomDhikr(id)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun incrementTasbih(item: TasbihItemEntity) {
        viewModelScope.launch {
            try {
                repo.incrementTasbih(item)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun resetTasbih(item: TasbihItemEntity) {
        viewModelScope.launch {
            try {
                repo.resetTasbih(item)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun addTasbih(phrase: String, target: Int) {
        viewModelScope.launch {
            try {
                repo.addTasbih(phrase, target)
                showToast("تمت إضافة تسبيحة جديدة")
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun deleteTasbih(id: Long) {
        viewModelScope.launch {
            try {
                repo.deleteTasbih(id)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun addTawbahHabit(title: String, guidance: String, step: String) {
        viewModelScope.launch {
            try {
                repo.addTawbahHabit(title, guidance, step)
                showToast("تم الحفظ بسرّية تامة على جهازك فقط")
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun resetTawbahHabitGently(habit: TawbahHabitEntity) {
        viewModelScope.launch {
            try {
                repo.resetTawbahHabitGently(habit)
                showToast("بداية جديدة مباركة — رحمة الله أوسع")
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun deleteTawbahHabit(id: Long) {
        viewModelScope.launch {
            try {
                repo.deleteTawbahHabit(id)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun updateQadaFasting(missedDelta: Int = 0, completedDelta: Int = 0) {
        viewModelScope.launch {
            try {
                repo.updateQadaFasting(missedDelta, completedDelta)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    // Mutoon & Noorania
    fun recordMutoonReview(bookId: String, level: Int, sectionId: String, quality: Int) {
        viewModelScope.launch {
            try {
                repo.recordMutoonReview(bookId, level, sectionId, quality)
                showToast("تم تسجيل الإتقان وجدولة المراجعة")
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun markNooraniaPassed(lessonNumber: Int, passed: Boolean) {
        viewModelScope.launch {
            try {
                repo.markNooraniaLessonPassed(lessonNumber, passed)
                if (passed) showToast("أحسنت! تم إتقان الدرس $lessonNumber")
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    // Reminders & Custom Audio & Tones
    fun updateReminder(rule: ReminderRuleEntity) {
        viewModelScope.launch {
            try {
                repo.upsertReminder(rule)
                ExactAlarmScheduler.scheduleNextSingleShot(app)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun attachCustomAudioToReminder(rule: ReminderRuleEntity, uri: Uri) {
        viewModelScope.launch {
            try {
                val res = audioEngine.importCustomAudio(uri, "rem_${rule.key}")
                if (res != null) {
                    repo.upsertReminder(
                        rule.copy(
                            customAudioPath = res.internalPath,
                            customAudioName = res.displayName
                        )
                    )
                    val ver = prefsRepo.bumpChannelVersion()
                    NotificationManagerHelper.ensureChannels(app, ver, prefs.value.defaultPrayerToneKey)
                    ExactAlarmScheduler.scheduleNextSingleShot(app)
                    showToast("تم ربط الصوت: ${res.displayName}")
                } else {
                    showToast("تعذر قراءة الملف الصوتي المختار")
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                showToast("حدث خطأ أثناء استيراد الملف الصوتي")
            }
        }
    }

    fun clearCustomAudioFromReminder(rule: ReminderRuleEntity) {
        viewModelScope.launch {
            try {
                repo.upsertReminder(rule.copy(customAudioPath = null, customAudioName = null))
                ExactAlarmScheduler.scheduleNextSingleShot(app)
                showToast("تمت العودة لصوت الذكر والتكبير الشرعي")
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    fun previewTone(tone: BuiltInTone) {
        audioEngine.playBuiltInTone(tone, respectSilent = false)
    }

    fun previewReminderAudio(rule: ReminderRuleEntity) {
        val played = !rule.customAudioPath.isNullOrBlank() &&
            audioEngine.playCustomFile(rule.customAudioPath, respectSilent = false)
        if (!played) {
            audioEngine.playBuiltInTone(BuiltInTone.fromKey(rule.builtInToneKey), respectSilent = false)
        }
    }

    fun speakArabic(text: String, rateOverride: Float? = null, repeatCount: Int = 1) {
        audioEngine.speakArabic(
            text = text,
            speechRate = rateOverride ?: prefs.value.speechRate,
            repeatCount = repeatCount,
            respectSilent = false,
            onUnavailable = { msg -> showToast(msg) }
        )
    }

    fun scheduleTwoMinuteOemTest() {
        val salawatRule = reminderRules.value.firstOrNull { it.key == "salawat" }
        val exact = ExactAlarmScheduler.scheduleTwoMinuteLockscreenTest(
            context = app,
            toneKey = salawatRule?.builtInToneKey ?: prefs.value.defaultPrayerToneKey,
            customAudioPath = salawatRule?.customAudioPath
        )
        showToast(
            if (exact) "تم جدولة اختبار دقيق بعد دقيقتين — اقفل الشاشة للتجربة"
            else "تم جدولة اختبار بعد دقيقتين (فعّل المنبّهات الدقيقة لدقة أعلى)"
        )
    }

    // Preferences & Adaptive Modes & Prayer Settings
    fun setThemeMode(mode: ThemeMode) = launchSafe { prefsRepo.updateThemeMode(mode) }
    fun setDarkTone(tone: DarkTone) = launchSafe { prefsRepo.updateDarkTone(tone) }
    fun setAccent(accent: AccentOption) = launchSafe { prefsRepo.updateAccent(accent) }
    fun setFontScale(scale: Float) = launchSafe { prefsRepo.updateFontScale(scale) }
    fun setUseAmiri(enabled: Boolean) = launchSafe { prefsRepo.updateUseAmiri(enabled) }
    fun setShowDiacritics(enabled: Boolean) = launchSafe { prefsRepo.updateShowDiacritics(enabled) }
    fun setSpeechRate(rate: Float) = launchSafe { prefsRepo.updateSpeechRate(rate) }
    fun setRespectSilent(enabled: Boolean) = launchSafe { prefsRepo.updateRespectSilent(enabled) }
    fun setQuietHours(enabled: Boolean, start: Int, end: Int) = launchSafe {
        prefsRepo.updateQuietHours(enabled, start, end)
        ExactAlarmScheduler.scheduleNextSingleShot(app)
    }
    fun setDailySalawatGoal(goal: Int) = launchSafe {
        prefsRepo.updateDailySalawatGoal(goal)
        WidgetUpdater.updateAllWidgets(app)
    }
    fun setSalawatFormula(formula: SalawatFormula) = launchSafe { prefsRepo.updateSalawatFormula(formula) }
    fun setHijriOffset(days: Int) = launchSafe {
        prefsRepo.updateHijriOffset(days)
        WidgetUpdater.updateAllWidgets(app)
    }

    fun setAdaptiveMode(mode: AdaptiveMode) = launchSafe {
        prefsRepo.updateAdaptiveMode(mode)
        if (mode == AdaptiveMode.HAID_NIFAS) {
            // Freeze today's streak automatically
            repo.recordDailyActivity(frozenByExcuse = true)
            showToast("تم تفعيل وضع العذر الشرعي وتجميد السلاسل دون تصفير")
        } else {
            showToast("تم التبديل إلى: ${mode.labelAr}")
        }
        ExactAlarmScheduler.scheduleNextSingleShot(app)
    }

    fun selectCity(city: OfflineCity) = launchSafe {
        val country = com.example.domain.seed.CitiesAndNamesSeed.findCountryForCity(city.id)
        prefsRepo.updateCity(
            id = city.id,
            nameAr = city.nameAr,
            lat = city.latitude,
            lon = city.longitude,
            method = city.defaultMethod,
            countryCode = country.code,
            countryNameAr = country.nameAr
        )
        ExactAlarmScheduler.scheduleNextSingleShot(app)
        WidgetUpdater.updateAllWidgets(app)
        showToast("تم ضبط المواقيت: ${city.nameAr} (${city.defaultMethod.labelAr})")
    }

    fun selectCountryAndCity(
        country: com.example.domain.model.CountryCatalogItem,
        city: OfflineCity
    ) = launchSafe {
        prefsRepo.updateCity(
            id = city.id,
            nameAr = city.nameAr,
            lat = city.latitude,
            lon = city.longitude,
            method = country.defaultMethod,
            countryCode = country.code,
            countryNameAr = country.nameAr
        )
        ExactAlarmScheduler.scheduleNextSingleShot(app)
        WidgetUpdater.updateAllWidgets(app)
        showToast("تم ضبط المواقيت: ${city.nameAr} • ${country.defaultMethod.labelAr}")
    }

    fun updateGpsCoordinates(lat: Double, lon: Double) = launchSafe {
        prefsRepo.updateCity("gps_local", "موقعي المحلي (GPS)", lat, lon, null)
        ExactAlarmScheduler.scheduleNextSingleShot(app)
        WidgetUpdater.updateAllWidgets(app)
        showToast("تم تحديث الإحداثيات محلياً على جهازك فقط")
    }

    fun setCalcMethod(method: PrayerCalcMethod) = launchSafe {
        prefsRepo.updateCalcMethod(method)
        ExactAlarmScheduler.scheduleNextSingleShot(app)
        WidgetUpdater.updateAllWidgets(app)
    }

    fun setAsrMadhab(madhab: AsrMadhabOption) = launchSafe {
        prefsRepo.updateAsrMadhab(madhab)
        ExactAlarmScheduler.scheduleNextSingleShot(app)
    }

    fun setHighLat(opt: HighLatOption) = launchSafe {
        prefsRepo.updateHighLat(opt)
        ExactAlarmScheduler.scheduleNextSingleShot(app)
    }

    fun setPrayerAdjustment(prayer: PrayerKey, minutes: Int) = launchSafe {
        prefsRepo.updatePrayerAdjustment(prayer, minutes)
        ExactAlarmScheduler.scheduleNextSingleShot(app)
        WidgetUpdater.updateAllWidgets(app)
    }

    fun setPrayerAlertMode(prayer: PrayerKey, mode: PrayerAlertMode) = launchSafe {
        prefsRepo.updatePrayerAlertMode(prayer, mode)
        ExactAlarmScheduler.scheduleNextSingleShot(app)
    }

    fun setDefaultPrayerTone(tone: BuiltInTone) = launchSafe {
        val ver = prefsRepo.updateDefaultPrayerTone(tone.key)
        NotificationManagerHelper.ensureChannels(app, ver, tone.key)
        ExactAlarmScheduler.scheduleNextSingleShot(app)
        previewTone(tone)
        showToast("تم اعتماد صيغة التنبيه الشرعية «${tone.labelAr}»")
    }

    // Continuous Mushaf Templates, Themes, Stop Position & Al-Minshawi Recitation
    fun observePageAyahs(page: Int): Flow<List<QuranAyahEntity>> = repo.observePage(page.coerceIn(1, 604))

    fun setQuranPageMode(pageMode: Boolean) = launchSafe { prefsRepo.updateQuranPageMode(pageMode) }

    fun setMushafTemplate(template: com.example.domain.model.MushafReadingTemplate) = launchSafe {
        prefsRepo.updateMushafTemplate(template)
    }

    fun setMushafPaperTheme(theme: com.example.domain.model.MushafPaperTheme) = launchSafe {
        prefsRepo.updateMushafPaperTheme(theme)
    }

    fun setQuranReciter(reciter: com.example.domain.model.QuranReciter) = launchSafe {
        prefsRepo.updateQuranReciter(reciter)
        showToast("تم اختيار القارئ: ${reciter.labelAr}")
    }

    fun setLastQuranStopPosition(ayah: QuranAyahEntity) = launchSafe {
        _activeSurahNumber.value = ayah.surahNumber
        _activePageNumber.value = ayah.page
        prefsRepo.updateLastQuranPosition(ayah.surahNumber, ayah.page, ayah.ayahNumber)
        repo.saveBookmark("khatmah", "موضع التوقف الأخير", ayah)
        showToast("تم تعيين الآية ${ayah.ayahNumber} من ${ayah.surahNameAr} كموضع توقف")
    }

    fun playAyahRecitation(ayah: QuranAyahEntity) {
        val reciter = prefs.value.quranReciter
        audioEngine.playQuranAyahRecitation(
            surahNumber = ayah.surahNumber,
            surahNameAr = ayah.surahNameAr,
            ayahNumber = ayah.ayahNumber,
            ayahTextUthmani = ayah.textUthmani,
            reciter = reciter,
            respectSilent = false,
            onStatusToast = { msg -> showToast(msg) }
        )
    }

    // Real Adhan Manager & Religious Audio Hub + Mini-Player
    val miniPlayerState: StateFlow<com.example.domain.model.MiniPlayerState> = audioEngine.miniPlayerState
    val audioDownloadProgress: StateFlow<Map<String, Int>> = audioEngine.downloadProgress

    fun previewAdhanVoice(item: com.example.domain.model.AdhanVoiceCatalogItem) {
        audioEngine.playCatalogAudio(
            itemId = item.id,
            titleAr = item.titleAr,
            subtitleAr = "${item.muezzinAr} • ${item.placeAr}",
            remoteUrls = item.remoteUrls,
            fallbackTone = item.fallbackTone,
            fallbackSpokenTextAr = "اللَّهُ أَكْبَرُ اللَّهُ أَكْبَرُ، أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ، أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ، حَيَّ عَلَى الصَّلَاةِ، حَيَّ عَلَى الْفَلَاحِ",
            respectSilent = false,
            onStatusToast = { msg -> showToast(msg) }
        )
    }

    fun downloadAdhanVoice(
        item: com.example.domain.model.AdhanVoiceCatalogItem,
        selectAsActive: Boolean = true
    ) = launchSafe {
        showToast("جارٍ تحميل «${item.titleAr}» لحفظه على جهازك...")
        val file = audioEngine.downloadTrackToOfflineCache(item.id, item.remoteUrls)
        if (file != null && file.exists()) {
            if (selectAsActive) {
                val ver = prefsRepo.updateSelectedAdhanVoice(item.id, file.absolutePath, item.fallbackTone.key)
                NotificationManagerHelper.ensureChannels(app, ver, item.fallbackTone.key)
                ExactAlarmScheduler.scheduleNextSingleShot(app)
                showToast("تم حفظ واعتماد «${item.titleAr}» للعمل بدون إنترنت ✅")
            } else {
                showToast("تم حفظ «${item.titleAr}» للعمل بدون إنترنت ✅")
            }
        } else {
            if (selectAsActive) {
                val ver = prefsRepo.updateSelectedAdhanVoice(item.id, "", item.fallbackTone.key)
                NotificationManagerHelper.ensureChannels(app, ver, item.fallbackTone.key)
                ExactAlarmScheduler.scheduleNextSingleShot(app)
            }
            showToast("تعذر التحميل من الشبكة حالياً — تم تفعيل التكبير الصوتي المدمج")
        }
    }

    fun selectAdhanVoice(item: com.example.domain.model.AdhanVoiceCatalogItem) = launchSafe {
        val cachedPath = audioEngine.getCachedFilePathOrNull(item.id)
        if (cachedPath != null) {
            val ver = prefsRepo.updateSelectedAdhanVoice(item.id, cachedPath, item.fallbackTone.key)
            NotificationManagerHelper.ensureChannels(app, ver, item.fallbackTone.key)
            ExactAlarmScheduler.scheduleNextSingleShot(app)
            showToast("تم اعتماد «${item.titleAr}» للأذان (محفوظ على جهازك ✅)")
        } else {
            downloadAdhanVoice(item, selectAsActive = true)
        }
    }

    fun playReligiousTrack(track: com.example.domain.model.ReligiousAudioTrack) {
        audioEngine.playCatalogAudio(
            itemId = track.id,
            titleAr = track.titleAr,
            subtitleAr = track.reciterAr,
            remoteUrls = track.remoteUrls,
            fallbackTone = track.fallbackTone,
            fallbackSpokenTextAr = track.fallbackSpokenTextAr,
            respectSilent = false,
            onStatusToast = { msg -> showToast(msg) }
        )
    }

    fun downloadReligiousTrack(track: com.example.domain.model.ReligiousAudioTrack) = launchSafe {
        if (track.remoteUrls.isEmpty()) {
            showToast("هذا المقطع مدمج ويعمل فوراً بدون إنترنت")
            return@launchSafe
        }
        showToast("جارٍ تحميل «${track.titleAr}»...")
        val file = audioEngine.downloadTrackToOfflineCache(track.id, track.remoteUrls)
        if (file != null && file.exists()) {
            showToast("تم حفظ «${track.titleAr}» للاستماع بدون إنترنت ✅")
        } else {
            showToast("تعذر التحميل حالياً — يمكنك الاستماع للقراءة الصوتية المدمجة")
        }
    }

    fun toggleMiniPlayerPlayPause() = audioEngine.togglePlayPause()
    fun seekMiniPlayerForward10s() = audioEngine.seekForward10s()
    fun seekMiniPlayerToFraction(fraction: Float) = audioEngine.seekToFraction(fraction)
    fun toggleMiniPlayerLoop() = audioEngine.toggleLooping()
    fun cycleMiniPlayerSpeed() = audioEngine.cyclePlaybackSpeed()
    fun stopMiniPlayer() = audioEngine.stopAll()

    fun setKhatmahPlan(days: Int, completedPages: Int) = launchSafe {
        prefsRepo.updateKhatmahPlan(days, completedPages)
        showToast("تم تحديث خطة الختمة بنجاح")
    }

    fun setZakatHawlToday() = launchSafe {
        val h = hijriDate.value
        prefsRepo.updateZakatHawl(h.year, h.month, h.day)
        showToast("تم حفظ تاريخ الحول الهجري: ${h.formattedAr}")
    }

    fun updateModularToggles(
        memorization: Boolean? = null,
        tawbah: Boolean? = null,
        zakat: Boolean? = null,
        names: Boolean? = null
    ) = launchSafe {
        prefsRepo.updateModularToggles(memorization, tawbah, zakat, names)
    }

    fun exportLocalBackupJson() = launchSafe {
        val ok = backupManager.exportAndShareFile()
        showToast(if (ok) "تم تجهيز نسخة من بياناتك لحفظها" else "تعذر حفظ نسخة البيانات")
    }

    fun importLocalBackupJson(uri: Uri) = launchSafe {
        val ok = backupManager.importFromUri(uri)
        showToast(if (ok) "تمت استعادة بياناتك بنجاح" else "الملف المختار غير صالح للاستعادة")
        if (ok) WidgetUpdater.updateAllWidgets(app)
    }

    private fun launchSafe(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    override fun onCleared() {
        audioEngine.shutdown()
        super.onCleared()
    }
}

