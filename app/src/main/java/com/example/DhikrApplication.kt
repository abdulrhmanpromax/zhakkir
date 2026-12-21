package com.example

import android.app.Application
import com.example.data.backup.LocalBackupManager
import com.example.data.db.AppDatabase
import com.example.data.prefs.PreferencesRepository
import com.example.data.repository.DhikrRepository
import com.example.engine.AudioPlaybackEngine
import com.example.engine.HijriCalendarEngine
import com.example.engine.PrayerTimeEngine
import com.example.engine.QiblaCompassEngine
import com.example.worker.NotificationManagerHelper

class DhikrApplication : Application() {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(this) }
    val dhikrRepository: DhikrRepository by lazy { DhikrRepository(this, database) }
    val hijriEngine: HijriCalendarEngine by lazy { HijriCalendarEngine(this) }
    val prayerTimeEngine: PrayerTimeEngine by lazy { PrayerTimeEngine(hijriEngine) }
    val qiblaEngine: QiblaCompassEngine by lazy { QiblaCompassEngine(this) }
    val audioEngine: AudioPlaybackEngine by lazy { AudioPlaybackEngine(this) }
    val backupManager: LocalBackupManager by lazy { LocalBackupManager(this, database, preferencesRepository) }

    override fun onCreate() {
        super.onCreate()
        NotificationManagerHelper.ensureChannels(this, 1, "tone_madinah_chime")
    }
}
