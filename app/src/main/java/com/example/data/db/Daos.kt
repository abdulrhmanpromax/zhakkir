package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {
    @Query("SELECT COUNT(*) FROM quran_ayahs")
    suspend fun countAyahs(): Int

    @Query("SELECT COUNT(DISTINCT surahNumber) FROM quran_ayahs")
    suspend fun getSurahCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(ayahs: List<QuranAyahEntity>)

    @Query("SELECT * FROM quran_ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    fun observeSurah(surahNumber: Int): Flow<List<QuranAyahEntity>>

    @Query("SELECT * FROM quran_ayahs WHERE page = :page ORDER BY id ASC")
    fun observePage(page: Int): Flow<List<QuranAyahEntity>>

    @Query("SELECT * FROM quran_ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    suspend fun getSurahOnce(surahNumber: Int): List<QuranAyahEntity>

    @Query("SELECT * FROM quran_ayahs WHERE id = :id LIMIT 1")
    suspend fun getAyahById(id: Int): QuranAyahEntity?

    @Query(
        """
        SELECT q.* FROM quran_ayahs q
        JOIN quran_ayahs_fts f ON q.rowid = f.rowid
        WHERE quran_ayahs_fts MATCH :ftsQuery
        ORDER BY q.id ASC
        LIMIT 80
        """
    )
    suspend fun searchAyahsFts(ftsQuery: String): List<QuranAyahEntity>

    @Query("SELECT * FROM quran_ayahs WHERE textNormalized LIKE '%' || :query || '%' OR surahNameAr LIKE '%' || :query || '%' ORDER BY id ASC LIMIT 80")
    suspend fun searchAyahsFallback(query: String): List<QuranAyahEntity>

    @Query(
        """
        SELECT surahNumber, surahNameAr, surahNameEn, revelationAr,
               COUNT(*) as ayahCount, MIN(page) as startPage, MIN(juz) as startJuz
        FROM quran_ayahs
        GROUP BY surahNumber
        ORDER BY surahNumber ASC
        """
    )
    fun observeSurahSummaries(): Flow<List<SurahSummaryTuple>>

    @Query("SELECT * FROM quran_bookmarks ORDER BY updatedAtMillis DESC")
    fun observeBookmarks(): Flow<List<QuranBookmarkEntity>>

    @Query("SELECT * FROM quran_bookmarks")
    suspend fun getBookmarksOnce(): List<QuranBookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: QuranBookmarkEntity)

    @Query("SELECT * FROM quran_reflections ORDER BY createdAtMillis DESC")
    fun observeReflections(): Flow<List<QuranReflectionEntity>>

    @Query("SELECT * FROM quran_reflections")
    suspend fun getReflectionsOnce(): List<QuranReflectionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReflection(reflection: QuranReflectionEntity)

    @Query("DELETE FROM quran_reflections WHERE id = :id")
    suspend fun deleteReflection(id: Long)
}

data class SurahSummaryTuple(
    val surahNumber: Int,
    val surahNameAr: String,
    val surahNameEn: String,
    val revelationAr: String,
    val ayahCount: Int,
    val startPage: Int,
    val startJuz: Int
)

@Dao
interface MemorizationDao {
    @Query("SELECT * FROM memorization_cards ORDER BY nextReviewEpochDay ASC")
    fun observeAll(): Flow<List<MemorizationCardEntity>>

    @Query("SELECT * FROM memorization_cards")
    suspend fun getAllOnce(): List<MemorizationCardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(card: MemorizationCardEntity)

    @Query("DELETE FROM memorization_cards WHERE `key` = :key")
    suspend fun deleteByKey(key: String)
}

@Dao
interface AdhkarDao {
    @Query("SELECT * FROM adhkar_items ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<AdhkarItemEntity>>

    @Query("SELECT * FROM adhkar_items")
    suspend fun getAllOnce(): List<AdhkarItemEntity>

    @Query("SELECT COUNT(*) FROM adhkar_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<AdhkarItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: AdhkarItemEntity): Long

    @Query("UPDATE adhkar_items SET currentCount = :count WHERE id = :id")
    suspend fun updateCount(id: Long, count: Int)

    @Query("UPDATE adhkar_items SET currentCount = 0 WHERE categoryKey = :categoryKey")
    suspend fun resetCategoryCounts(categoryKey: String)

    @Query("UPDATE adhkar_items SET currentCount = 0")
    suspend fun resetAllCounts()

    @Query("DELETE FROM adhkar_items WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustom(id: Long)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminder_rules ORDER BY `key` ASC")
    fun observeAll(): Flow<List<ReminderRuleEntity>>

    @Query("SELECT * FROM reminder_rules")
    suspend fun getAllOnce(): List<ReminderRuleEntity>

    @Query("SELECT * FROM reminder_rules WHERE `key` = :key LIMIT 1")
    suspend fun getByKey(key: String): ReminderRuleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(rule: ReminderRuleEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDefaults(rules: List<ReminderRuleEntity>)
}

@Dao
interface DailyLogDao {
    @Query("SELECT * FROM daily_logs ORDER BY dateIso DESC LIMIT 95")
    fun observeRecentLogs(): Flow<List<DailyLogEntity>>

    @Query("SELECT * FROM daily_logs WHERE dateIso = :dateIso LIMIT 1")
    fun observeDay(dateIso: String): Flow<DailyLogEntity?>

    @Query("SELECT * FROM daily_logs WHERE dateIso = :dateIso LIMIT 1")
    suspend fun getDayOnce(dateIso: String): DailyLogEntity?

    @Query("SELECT * FROM daily_logs ORDER BY dateIso DESC")
    suspend fun getAllOnce(): List<DailyLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(log: DailyLogEntity)
}

@Dao
interface TasbihDao {
    @Query("SELECT * FROM tasbih_items ORDER BY id ASC")
    fun observeAll(): Flow<List<TasbihItemEntity>>

    @Query("SELECT COUNT(*) FROM tasbih_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<TasbihItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: TasbihItemEntity)

    @Update
    suspend fun update(item: TasbihItemEntity)

    @Query("DELETE FROM tasbih_items WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface TawbahDao {
    @Query("SELECT * FROM tawbah_habits ORDER BY id DESC")
    fun observeAll(): Flow<List<TawbahHabitEntity>>

    @Query("SELECT * FROM tawbah_habits")
    suspend fun getAllOnce(): List<TawbahHabitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(habit: TawbahHabitEntity)

    @Query("DELETE FROM tawbah_habits WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface QadaFastingDao {
    @Query("SELECT * FROM qada_fasting WHERE id = 1 LIMIT 1")
    fun observe(): Flow<QadaFastingEntity?>

    @Query("SELECT * FROM qada_fasting WHERE id = 1 LIMIT 1")
    suspend fun getOnce(): QadaFastingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: QadaFastingEntity)
}

@Dao
interface IlmProgressDao {
    @Query("SELECT * FROM mutoon_progress")
    fun observeMutoonProgress(): Flow<List<MutoonProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMutoonProgress(progress: MutoonProgressEntity)

    @Query("SELECT * FROM noorania_progress")
    fun observeNooraniaProgress(): Flow<List<NooraniaProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNooraniaProgress(progress: NooraniaProgressEntity)
}
