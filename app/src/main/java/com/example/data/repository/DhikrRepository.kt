package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.assets.CompressedAssetLoader
import com.example.data.db.AdhkarItemEntity
import com.example.data.db.AppDatabase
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
import com.example.domain.model.GhareebWord
import com.example.domain.model.SurahSummary
import com.example.domain.seed.AdhkarAndRuqyahSeed
import com.example.domain.seed.QuranSurahCatalog
import com.example.engine.ArabicTextGuard
import com.example.engine.SpacedRepetitionEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.LocalDate

sealed class QuranSeedState {
    data object Idle : QuranSeedState()
    data object Loading : QuranSeedState()
    data class Ready(
        val surahCount: Int,
        val ayahCount: Int,
        val isFullMushaf: Boolean,
        val warningMessage: String? = null
    ) : QuranSeedState()
    data class Error(val message: String) : QuranSeedState()
}

class DhikrRepository(
    context: Context,
    private val db: AppDatabase
) {
    companion object {
        private const val TAG = "DhikrRepository"
    }

    private val assetLoader = CompressedAssetLoader(context)
    private val seedMutex = Mutex()

    private val _quranSeedState = MutableStateFlow<QuranSeedState>(QuranSeedState.Idle)
    val quranSeedState: StateFlow<QuranSeedState> = _quranSeedState.asStateFlow()

    @Volatile
    private var tafsirCache: Map<String, String>? = null

    @Volatile
    private var ghareebCache: Map<String, List<GhareebWord>>? = null

    @Volatile
    var quranSha256Verified: Boolean = true
        private set

    val surahSummaries: Flow<List<SurahSummary>> = db.quranDao().observeSurahSummaries().map { list ->
        list.map {
            SurahSummary(
                number = it.surahNumber,
                nameAr = it.surahNameAr,
                englishName = it.surahNameEn,
                revelationAr = it.revelationAr,
                ayahCount = it.ayahCount,
                startPage = it.startPage,
                startJuz = it.startJuz
            )
        }
    }

    val bookmarks: Flow<List<QuranBookmarkEntity>> = db.quranDao().observeBookmarks()
    val reflections: Flow<List<QuranReflectionEntity>> = db.quranDao().observeReflections()
    val memorizationCards: Flow<List<MemorizationCardEntity>> = db.memorizationDao().observeAll()
    val adhkarItems: Flow<List<AdhkarItemEntity>> = db.adhkarDao().observeAll()
    val reminderRules: Flow<List<ReminderRuleEntity>> = db.reminderDao().observeAll()
    val recentDailyLogs: Flow<List<DailyLogEntity>> = db.dailyLogDao().observeRecentLogs()
    val tasbihItems: Flow<List<TasbihItemEntity>> = db.tasbihDao().observeAll()
    val tawbahHabits: Flow<List<TawbahHabitEntity>> = db.tawbahDao().observeAll()
    val qadaFasting: Flow<QadaFastingEntity> = db.qadaFastingDao().observe().map { it ?: QadaFastingEntity() }
    val mutoonProgress: Flow<List<MutoonProgressEntity>> = db.ilmProgressDao().observeMutoonProgress()
    val nooraniaProgress: Flow<List<NooraniaProgressEntity>> = db.ilmProgressDao().observeNooraniaProgress()

    suspend fun ensureInitialized() = withContext(Dispatchers.IO) {
        if (db.adhkarDao().count() == 0) {
            db.adhkarDao().insertAll(AdhkarAndRuqyahSeed.defaultAdhkar)
        }
        db.reminderDao().insertDefaults(AdhkarAndRuqyahSeed.defaultReminders)
        if (db.tasbihDao().count() == 0) {
            db.tasbihDao().insertAll(AdhkarAndRuqyahSeed.defaultTasbihItems)
        }
        if (db.qadaFastingDao().getOnce() == null) {
            db.qadaFastingDao().upsert(QadaFastingEntity(id = 1))
        }
        ensureQuranSeeded(forceRetry = false)
    }

    /**
     * Guaranteed idempotent Quran seeding:
     * - Checks actual Room DB state via getSurahCount() & countAyahs() (never relies on Room onCreate).
     * - Loads full 114-surah / 6,236-ayah asset from assets/data/quran_uthmani.json.gz OR .json.
     * - Automatically falls back to built-in verified ayahs (Al-Fatiha, Kursi, Khawatim Al-Baqarah,
     *   short Juz Amma surahs) if the full asset is missing or invalid, logging real errors via Log.e.
     */
    suspend fun ensureQuranSeeded(forceRetry: Boolean = false) = withContext(Dispatchers.IO) {
        seedMutex.withLock {
            try {
                val existingSurahs = db.quranDao().getSurahCount()
                val existingAyahs = db.quranDao().countAyahs()
                if (!forceRetry && existingSurahs >= 114 && existingAyahs >= 6200) {
                    _quranSeedState.value = QuranSeedState.Ready(
                        surahCount = existingSurahs,
                        ayahCount = existingAyahs,
                        isFullMushaf = true
                    )
                    return@withLock
                }

                _quranSeedState.value = QuranSeedState.Loading

                try {
                    val bundle = assetLoader.loadQuranAsset()
                    if (bundle.ayahs.isNotEmpty()) {
                        quranSha256Verified = bundle.sha256Verified
                        bundle.ayahs.chunked(500).forEach { chunk ->
                            db.quranDao().insertAll(chunk)
                        }
                        val finalSurahs = db.quranDao().getSurahCount()
                        val finalAyahs = db.quranDao().countAyahs()
                        Log.i(TAG, "Seeded full Quran successfully: $finalSurahs surahs, $finalAyahs ayahs (from ${bundle.assetPathUsed})")
                        _quranSeedState.value = QuranSeedState.Ready(
                            surahCount = finalSurahs,
                            ayahCount = finalAyahs,
                            isFullMushaf = finalSurahs >= 114
                        )
                        return@withLock
                    } else {
                        Log.e(TAG, "Quran asset parsed 0 ayahs; falling back to built-in verified surahs")
                    }
                } catch (assetEx: Exception) {
                    Log.e(TAG, "Failed to load full Quran asset from assets/data/quran_uthmani(.json.gz|.json)", assetEx)
                    if (existingAyahs == 0) {
                        val fallback = QuranSurahCatalog.buildFallbackAyahs()
                        db.quranDao().insertAll(fallback)
                        val fbSurahs = db.quranDao().getSurahCount()
                        val fbAyahs = db.quranDao().countAyahs()
                        _quranSeedState.value = QuranSeedState.Ready(
                            surahCount = fbSurahs,
                            ayahCount = fbAyahs,
                            isFullMushaf = false,
                            warningMessage = "تم تحميل السور المدمجة الاحتياطية لأن ملف المصحف الكامل لم يُقرأ (${assetEx.localizedMessage ?: assetEx.javaClass.simpleName})"
                        )
                        return@withLock
                    } else {
                        _quranSeedState.value = QuranSeedState.Ready(
                            surahCount = existingSurahs,
                            ayahCount = existingAyahs,
                            isFullMushaf = existingSurahs >= 114,
                            warningMessage = "تعذر تحديث ملف المصحف الكامل: ${assetEx.localizedMessage ?: assetEx.javaClass.simpleName}"
                        )
                        return@withLock
                    }
                }

                // If asset returned empty list without throwing
                if (db.quranDao().getSurahCount() == 0) {
                    db.quranDao().insertAll(QuranSurahCatalog.buildFallbackAyahs())
                }
                val finalS = db.quranDao().getSurahCount()
                val finalA = db.quranDao().countAyahs()
                _quranSeedState.value = QuranSeedState.Ready(
                    surahCount = finalS,
                    ayahCount = finalA,
                    isFullMushaf = finalS >= 114
                )
            } catch (dbEx: Exception) {
                Log.e(TAG, "Fatal error while seeding Quran database", dbEx)
                _quranSeedState.value = QuranSeedState.Error(
                    "تعذر تهيئة قاعدة بيانات القرآن: ${dbEx.localizedMessage ?: dbEx.javaClass.simpleName}"
                )
            }
        }
    }

    fun observeSurah(surahNumber: Int): Flow<List<QuranAyahEntity>> = db.quranDao().observeSurah(surahNumber)
    fun observePage(page: Int): Flow<List<QuranAyahEntity>> = db.quranDao().observePage(page)

    suspend fun searchQuran(rawQuery: String): List<QuranAyahEntity> = withContext(Dispatchers.IO) {
        val norm = ArabicTextGuard.normalizeForSearch(rawQuery)
        if (norm.length < 2) return@withContext emptyList()
        try {
            val ftsTerms = norm.split(" ").filter { it.isNotBlank() }.joinToString(" ") { "$it*" }
            val fts = db.quranDao().searchAyahsFts(ftsTerms)
            if (fts.isNotEmpty()) fts else db.quranDao().searchAyahsFallback(norm)
        } catch (e: Exception) {
            Log.e(TAG, "FTS4 search fallback triggered for query '$norm'", e)
            db.quranDao().searchAyahsFallback(norm)
        }
    }

    suspend fun getTafsirForAyah(surah: Int, ayah: Int): String = withContext(Dispatchers.IO) {
        val map = tafsirCache ?: assetLoader.loadTafsirMuyassar().also {
            if (it.isNotEmpty()) tafsirCache = it
        }
        val key = "$surah:$ayah"
        map[key]
            ?: QuranSurahCatalog.fallbackTafsir[key]
            ?: "التفسير الميسر لهذه الآية متاح عند توفر ملف التفسير الكامل."
    }

    suspend fun getGhareebForAyah(surah: Int, ayah: Int): List<GhareebWord> = withContext(Dispatchers.IO) {
        val map = ghareebCache ?: assetLoader.loadGhareebMap().also {
            if (it.isNotEmpty()) ghareebCache = it
        }
        map["$surah:$ayah"].orEmpty()
    }

    suspend fun saveBookmark(tagType: String, labelAr: String, ayah: QuranAyahEntity) {
        db.quranDao().upsertBookmark(
            QuranBookmarkEntity(
                tagType = tagType,
                labelAr = labelAr,
                surahNumber = ayah.surahNumber,
                surahNameAr = ayah.surahNameAr,
                ayahNumber = ayah.ayahNumber,
                page = ayah.page
            )
        )
    }

    suspend fun addReflection(ayah: QuranAyahEntity, note: String) {
        if (note.isBlank()) return
        db.quranDao().insertReflection(
            QuranReflectionEntity(
                surahNumber = ayah.surahNumber,
                surahNameAr = ayah.surahNameAr,
                ayahNumber = ayah.ayahNumber,
                noteText = note.trim()
            )
        )
    }

    suspend fun deleteReflection(id: Long) = db.quranDao().deleteReflection(id)

    suspend fun addAyahToMemorization(ayah: QuranAyahEntity) {
        val today = LocalDate.now().toEpochDay()
        db.memorizationDao().upsert(
            MemorizationCardEntity(
                key = "quran:${ayah.surahNumber}:${ayah.ayahNumber}",
                domainType = "quran",
                titleAr = "${ayah.surahNameAr} • آية ${ArabicTextGuard.toArabicDigits(ayah.ayahNumber)}",
                textAr = ayah.textUthmani,
                hintAr = "صفحة ${ArabicTextGuard.toArabicDigits(ayah.page)} • جزء ${ArabicTextGuard.toArabicDigits(ayah.juz)}",
                tier = SpacedRepetitionEngine.MemorizationTier.SABAQ.key,
                nextReviewEpochDay = today
            )
        )
    }

    suspend fun reviewMemorizationCard(card: MemorizationCardEntity, quality: Int) {
        val today = LocalDate.now().toEpochDay()
        val next = SpacedRepetitionEngine.computeNext(
            currentRepetitions = card.repetitions,
            currentEaseFactor = card.easeFactor,
            currentIntervalDays = card.intervalDays,
            quality = quality,
            todayEpochDay = today
        )
        db.memorizationDao().upsert(
            card.copy(
                repetitions = next.repetitions,
                easeFactor = next.easeFactor,
                intervalDays = next.intervalDays,
                nextReviewEpochDay = next.nextReviewEpochDay,
                tier = next.tier
            )
        )
    }

    suspend fun deleteMemorizationCard(key: String) = db.memorizationDao().deleteByKey(key)

    // Adhkar
    suspend fun incrementAdhkar(item: AdhkarItemEntity): Boolean {
        val next = (item.currentCount + 1).coerceAtMost(item.targetCount)
        db.adhkarDao().updateCount(item.id, next)
        val completedNow = item.currentCount < item.targetCount && next >= item.targetCount
        if (completedNow) {
            recordDailyActivity(dateIso = LocalDate.now().toString(), addAdhkar = 1)
        }
        return completedNow
    }

    suspend fun resetAdhkarCategory(categoryKey: String) = db.adhkarDao().resetCategoryCounts(categoryKey)

    suspend fun addCustomDhikr(title: String, text: String, target: Int) {
        db.adhkarDao().insert(
            AdhkarItemEntity(
                categoryKey = AdhkarAndRuqyahSeed.CAT_CUSTOM,
                categoryTitleAr = "أذكاري الخاصة",
                titleAr = title.trim().ifBlank { "ذكر مخصص" },
                textAr = text.trim(),
                sourceAr = "مضاف شخصياً",
                gradeAr = "خاص",
                virtueAr = "ذكر محفوظ محلياً على جهازك فقط.",
                targetCount = target.coerceIn(1, 1000),
                isCustom = true,
                sortOrder = 90
            )
        )
    }

    suspend fun deleteCustomDhikr(id: Long) = db.adhkarDao().deleteCustom(id)

    // Daily logs (including retroactive Yesterday & Day-Before editing + Haid freeze)
    suspend fun recordDailyActivity(
        dateIso: String = LocalDate.now().toString(),
        addQuranPages: Int = 0,
        addAdhkar: Int = 0,
        addSalawat: Int = 0,
        togglePrayerBit: Int? = null,
        frozenByExcuse: Boolean? = null
    ): DailyLogEntity {
        val existing = db.dailyLogDao().getDayOnce(dateIso) ?: DailyLogEntity(dateIso = dateIso)
        val newMask = if (togglePrayerBit != null) {
            existing.prayersCompletedMask xor (1 shl togglePrayerBit)
        } else existing.prayersCompletedMask
        val updated = existing.copy(
            quranPagesRead = (existing.quranPagesRead + addQuranPages).coerceAtLeast(0),
            adhkarCompleted = (existing.adhkarCompleted + addAdhkar).coerceAtLeast(0),
            salawatCount = (existing.salawatCount + addSalawat).coerceAtLeast(0),
            prayersCompletedMask = newMask,
            frozenByExcuse = frozenByExcuse ?: existing.frozenByExcuse
        )
        db.dailyLogDao().upsert(updated)
        return updated
    }

    suspend fun updateRetroactiveDay(dateIso: String, quranPages: Int, adhkarDone: Int, salawat: Int) {
        val existing = db.dailyLogDao().getDayOnce(dateIso) ?: DailyLogEntity(dateIso = dateIso)
        db.dailyLogDao().upsert(
            existing.copy(
                quranPagesRead = quranPages.coerceAtLeast(0),
                adhkarCompleted = adhkarDone.coerceAtLeast(0),
                salawatCount = salawat.coerceAtLeast(0)
            )
        )
    }

    suspend fun markPrayerCompletedBit(bitIndex: Int) {
        val today = LocalDate.now().toString()
        val existing = db.dailyLogDao().getDayOnce(today) ?: DailyLogEntity(dateIso = today)
        db.dailyLogDao().upsert(existing.copy(prayersCompletedMask = existing.prayersCompletedMask or (1 shl bitIndex)))
    }

    suspend fun resetTodayProgress() {
        val today = LocalDate.now().toString()
        db.dailyLogDao().upsert(DailyLogEntity(dateIso = today))
        db.adhkarDao().resetAllCounts()
    }

    // Tasbih
    suspend fun incrementTasbih(item: TasbihItemEntity) {
        val next = if (item.count + 1 > item.target) 1 else item.count + 1
        db.tasbihDao().update(item.copy(count = next, totalLifetime = item.totalLifetime + 1))
    }

    suspend fun resetTasbih(item: TasbihItemEntity) {
        db.tasbihDao().update(item.copy(count = 0))
    }

    suspend fun addTasbih(phrase: String, target: Int) {
        db.tasbihDao().insert(TasbihItemEntity(phraseAr = phrase.trim(), target = target.coerceIn(1, 10000)))
    }

    suspend fun deleteTasbih(id: Long) = db.tasbihDao().delete(id)

    // Tawbah Retreat (strictly private local only)
    suspend fun addTawbahHabit(title: String, guidance: String, practicalStep: String) {
        db.tawbahDao().upsert(
            TawbahHabitEntity(
                titleAr = title.trim(),
                guidanceAr = guidance.trim().ifBlank { "قال تعالى: ﴿قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَى أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ﴾" },
                practicalStepAr = practicalStep.trim().ifBlank { "الوضوء وصلاة ركعتين فور الشعور بالضعف، ومغادرة موضع الفتنة." },
                cleanStartEpochDay = LocalDate.now().toEpochDay()
            )
        )
    }

    suspend fun resetTawbahHabitGently(habit: TawbahHabitEntity) {
        val today = LocalDate.now().toEpochDay()
        val currentStreak = (today - habit.cleanStartEpochDay).toInt().coerceAtLeast(0)
        db.tawbahDao().upsert(
            habit.copy(
                cleanStartEpochDay = today,
                bestStreakDays = maxOf(habit.bestStreakDays, currentStreak),
                resetCount = habit.resetCount + 1
            )
        )
    }

    suspend fun deleteTawbahHabit(id: Long) = db.tawbahDao().delete(id)

    // Qada Fasting Tracker (Haid & Nifas Mode)
    suspend fun updateQadaFasting(missedDelta: Int = 0, completedDelta: Int = 0) {
        val cur = db.qadaFastingDao().getOnce() ?: QadaFastingEntity(id = 1)
        val newMissed = (cur.totalDaysMissed + missedDelta).coerceAtLeast(0)
        val newCompleted = (cur.daysCompleted + completedDelta).coerceIn(0, newMissed)
        db.qadaFastingDao().upsert(
            cur.copy(
                totalDaysMissed = newMissed,
                daysCompleted = newCompleted,
                lastUpdatedIso = LocalDate.now().toString()
            )
        )
    }

    // Mutoon & Noorania progress
    suspend fun recordMutoonReview(bookId: String, level: Int, sectionId: String, quality: Int) {
        val key = "$bookId:$sectionId"
        val today = LocalDate.now().toEpochDay()
        val next = SpacedRepetitionEngine.computeNext(0, 2.5f, 1, quality, today)
        db.ilmProgressDao().upsertMutoonProgress(
            MutoonProgressEntity(
                sectionKey = key,
                bookId = bookId,
                level = level,
                mastered = quality >= 4,
                repetitions = next.repetitions,
                easeFactor = next.easeFactor,
                intervalDays = next.intervalDays,
                nextReviewEpochDay = next.nextReviewEpochDay
            )
        )
    }

    suspend fun markNooraniaLessonPassed(lessonNumber: Int, passed: Boolean) {
        db.ilmProgressDao().upsertNooraniaProgress(
            NooraniaProgressEntity(
                lessonNumber = lessonNumber,
                quizPassed = passed,
                masteryPercent = if (passed) 100 else 50
            )
        )
    }

    // Reminders
    suspend fun upsertReminder(rule: ReminderRuleEntity) = db.reminderDao().upsert(rule)
    suspend fun getAllRemindersOnce(): List<ReminderRuleEntity> = db.reminderDao().getAllOnce()
    suspend fun getReminderByKey(key: String): ReminderRuleEntity? = db.reminderDao().getByKey(key)
}
