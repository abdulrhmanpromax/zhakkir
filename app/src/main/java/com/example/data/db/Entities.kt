package com.example.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "quran_ayahs",
    indices = [
        Index(value = ["surahNumber"]),
        Index(value = ["page"]),
        Index(value = ["juz"])
    ]
)
data class QuranAyahEntity(
    @PrimaryKey val id: Int, // surahNumber * 1000 + ayahNumber
    val surahNumber: Int,
    val surahNameAr: String,
    val surahNameEn: String,
    val revelationAr: String,
    val ayahNumber: Int,
    val textUthmani: String,
    val textNormalized: String,
    val juz: Int,
    val page: Int,
    val hizbQuarter: Int,
    val isSajdah: Boolean
)

/**
 * Room FTS4 Virtual Table synchronized with quran_ayahs for instant diacritic-free Arabic search.
 */
@Fts4(contentEntity = QuranAyahEntity::class)
@Entity(tableName = "quran_ayahs_fts")
data class QuranAyahFtsEntity(
    @ColumnInfo(name = "textNormalized") val textNormalized: String,
    @ColumnInfo(name = "surahNameAr") val surahNameAr: String
)

@Entity(tableName = "quran_bookmarks")
data class QuranBookmarkEntity(
    @PrimaryKey val tagType: String, // "khatmah", "hifz", "revision"
    val labelAr: String,
    val surahNumber: Int,
    val surahNameAr: String,
    val ayahNumber: Int,
    val page: Int,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "quran_reflections")
data class QuranReflectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahNumber: Int,
    val surahNameAr: String,
    val ayahNumber: Int,
    val noteText: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "memorization_cards")
data class MemorizationCardEntity(
    @PrimaryKey val key: String, // "quran:surah:ayah" or "mutoon:bookId:sectionId"
    val domainType: String, // "quran" or "mutoon"
    val titleAr: String,
    val textAr: String,
    val hintAr: String = "",
    val tier: String = "sabaq", // sabaq, sabqi, manzil
    val repetitions: Int = 0,
    val easeFactor: Float = 2.5f,
    val intervalDays: Int = 1,
    val nextReviewEpochDay: Long = 0L
)

@Entity(tableName = "adhkar_items")
data class AdhkarItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryKey: String,
    val categoryTitleAr: String,
    val titleAr: String,
    val textAr: String,
    val sourceAr: String,
    val gradeAr: String,
    val virtueAr: String,
    val targetCount: Int = 1,
    val currentCount: Int = 0,
    val isCustom: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(tableName = "reminder_rules")
data class ReminderRuleEntity(
    @PrimaryKey val key: String,
    val titleAr: String,
    val subtitleAr: String,
    val spokenTextAr: String,
    val isEnabled: Boolean = true,
    val isIntervalBased: Boolean = false,
    val intervalMinutes: Int = 30,
    val fixedHour: Int = 6,
    val fixedMinute: Int = 30,
    val fridayOnly: Boolean = false,
    val fridayBoost: Boolean = false,
    val builtInToneKey: String = "tone_madinah_chime",
    val customAudioPath: String? = null,
    val customAudioName: String? = null,
    val silentBannerOnly: Boolean = false
)

@Entity(tableName = "daily_logs")
data class DailyLogEntity(
    @PrimaryKey val dateIso: String, // YYYY-MM-DD
    val quranPagesRead: Int = 0,
    val adhkarCompleted: Int = 0,
    val salawatCount: Int = 0,
    val prayersCompletedMask: Int = 0, // bitmask 0..31 for Fajr, Dhuhr, Asr, Maghrib, Isha
    val frozenByExcuse: Boolean = false
)

@Entity(tableName = "tasbih_items")
data class TasbihItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val phraseAr: String,
    val count: Int = 0,
    val target: Int = 33,
    val totalLifetime: Int = 0
)

@Entity(tableName = "tawbah_habits")
data class TawbahHabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titleAr: String,
    val guidanceAr: String,
    val practicalStepAr: String,
    val cleanStartEpochDay: Long,
    val bestStreakDays: Int = 0,
    val resetCount: Int = 0
)

@Entity(tableName = "qada_fasting")
data class QadaFastingEntity(
    @PrimaryKey val id: Int = 1,
    val totalDaysMissed: Int = 0,
    val daysCompleted: Int = 0,
    val lastUpdatedIso: String = ""
)

@Entity(tableName = "mutoon_progress")
data class MutoonProgressEntity(
    @PrimaryKey val sectionKey: String, // "bookId:sectionId"
    val bookId: String,
    val level: Int,
    val mastered: Boolean = false,
    val repetitions: Int = 0,
    val easeFactor: Float = 2.5f,
    val intervalDays: Int = 1,
    val nextReviewEpochDay: Long = 0L
)

@Entity(tableName = "noorania_progress")
data class NooraniaProgressEntity(
    @PrimaryKey val lessonNumber: Int,
    val quizPassed: Boolean = false,
    val masteryPercent: Int = 0
)
