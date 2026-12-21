package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        QuranAyahEntity::class,
        QuranAyahFtsEntity::class,
        QuranBookmarkEntity::class,
        QuranReflectionEntity::class,
        MemorizationCardEntity::class,
        AdhkarItemEntity::class,
        ReminderRuleEntity::class,
        DailyLogEntity::class,
        TasbihItemEntity::class,
        TawbahHabitEntity::class,
        QadaFastingEntity::class,
        MutoonProgressEntity::class,
        NooraniaProgressEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao
    abstract fun memorizationDao(): MemorizationDao
    abstract fun adhkarDao(): AdhkarDao
    abstract fun reminderDao(): ReminderDao
    abstract fun dailyLogDao(): DailyLogDao
    abstract fun tasbihDao(): TasbihDao
    abstract fun tawbahDao(): TawbahDao
    abstract fun qadaFastingDao(): QadaFastingDao
    abstract fun ilmProgressDao(): IlmProgressDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dhikr_ios18_offline.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
