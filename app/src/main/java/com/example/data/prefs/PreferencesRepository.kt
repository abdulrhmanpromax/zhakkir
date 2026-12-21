package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AccentOption
import com.example.domain.model.AdaptiveMode
import com.example.domain.model.AsrMadhabOption
import com.example.domain.model.DarkTone
import com.example.domain.model.HighLatOption
import com.example.domain.model.MushafPaperTheme
import com.example.domain.model.MushafReadingTemplate
import com.example.domain.model.PrayerAlertMode
import com.example.domain.model.PrayerCalcMethod
import com.example.domain.model.PrayerKey
import com.example.domain.model.QuranReciter
import com.example.domain.model.SalawatFormula
import com.example.domain.model.ThemeMode
import com.example.engine.PrayerAdjustmentConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dhikrDataStore: DataStore<Preferences> by preferencesDataStore(name = "dhikr_ios18_prefs")

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val darkTone: DarkTone = DarkTone.APPLE_OLED,
    val accentOption: AccentOption = AccentOption.GREEN,
    val adaptiveMode: AdaptiveMode = AdaptiveMode.STANDARD,
    val fontScale: Float = 1.0f,
    val useAmiriReadingFont: Boolean = true,
    val showDiacritics: Boolean = true,
    val speechRate: Float = 0.88f,
    val preferredMaleVoiceName: String = "",
    val respectSilentMode: Boolean = true,
    val quietHoursEnabled: Boolean = true,
    val quietStartHour: Int = 23,
    val quietEndHour: Int = 5,
    val dailySalawatGoal: Int = 100,
    val dailyQuranPagesGoal: Int = 4,
    val salawatFormula: SalawatFormula = SalawatFormula.SHORT,
    val hijriOffsetDays: Int = 0,
    // Country, City & Prayer calculation
    val countryCode: String = "SA",
    val countryNameAr: String = "السعودية",
    val cityId: String = "makkah",
    val cityNameAr: String = "مكة المكرمة",
    val latitude: Double = 21.4225,
    val longitude: Double = 39.8262,
    val calcMethod: PrayerCalcMethod = PrayerCalcMethod.UMM_AL_QURA,
    val asrMadhab: AsrMadhabOption = AsrMadhabOption.SHAFI,
    val highLatOption: HighLatOption = HighLatOption.MIDDLE_OF_NIGHT,
    val prayerAdjustments: PrayerAdjustmentConfig = PrayerAdjustmentConfig(),
    val prayerAlerts: Map<PrayerKey, PrayerAlertMode> = mapOf(
        PrayerKey.FAJR to PrayerAlertMode.ADHAN,
        PrayerKey.DHUHR to PrayerAlertMode.ADHAN,
        PrayerKey.ASR to PrayerAlertMode.ADHAN,
        PrayerKey.MAGHRIB to PrayerAlertMode.ADHAN,
        PrayerKey.ISHA to PrayerAlertMode.ADHAN
    ),
    val defaultPrayerToneKey: String = "tone_hijaz_call",
    val selectedAdhanVoiceId: String = "adhan_makkah_mulla",
    val selectedAdhanLocalPath: String = "",
    val soundChannelVersion: Int = 1,
    // Quran reading, Mushaf templates & Khatmah
    val lastReadSurah: Int = 1,
    val lastReadPage: Int = 1,
    val lastReadAyah: Int = 1,
    val quranPageMode: Boolean = false,
    val mushafTemplate: MushafReadingTemplate = MushafReadingTemplate.SURAH_VERTICAL_FLOW,
    val mushafPaperTheme: MushafPaperTheme = MushafPaperTheme.OLED_BLACK,
    val quranReciter: QuranReciter = QuranReciter.MINSHAWY,
    val khatmahTargetDays: Int = 30,
    val khatmahPagesCompleted: Int = 0,
    // Zakat Hawl
    val zakatHawlHijriYear: Int = 0,
    val zakatHawlHijriMonth: Int = 0,
    val zakatHawlHijriDay: Int = 0,
    // Modular Optional Feature Toggles
    val showMemorizationLab: Boolean = true,
    val showTawbahRetreat: Boolean = true,
    val showZakatCalculator: Boolean = true,
    val showAllahNames: Boolean = true,
    val favoriteKhawaterIds: Set<String> = emptySet()
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DARK_TONE = stringPreferencesKey("dark_tone")
        val ACCENT = stringPreferencesKey("accent")
        val ADAPTIVE_MODE = stringPreferencesKey("adaptive_mode")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val USE_AMIRI = booleanPreferencesKey("use_amiri")
        val SHOW_DIACRITICS = booleanPreferencesKey("show_diacritics")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val PREFERRED_MALE_VOICE = stringPreferencesKey("preferred_male_voice")
        val RESPECT_SILENT = booleanPreferencesKey("respect_silent")
        val QUIET_ENABLED = booleanPreferencesKey("quiet_enabled")
        val QUIET_START = intPreferencesKey("quiet_start")
        val QUIET_END = intPreferencesKey("quiet_end")
        val SALAWAT_GOAL = intPreferencesKey("salawat_goal")
        val QURAN_PAGES_GOAL = intPreferencesKey("quran_pages_goal")
        val SALAWAT_FORMULA = stringPreferencesKey("salawat_formula")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")

        val COUNTRY_CODE = stringPreferencesKey("country_code")
        val COUNTRY_NAME = stringPreferencesKey("country_name")
        val CITY_ID = stringPreferencesKey("city_id")
        val CITY_NAME = stringPreferencesKey("city_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASR_MADHAB = stringPreferencesKey("asr_madhab")
        val HIGH_LAT = stringPreferencesKey("high_lat")
        val ADJ_FAJR = intPreferencesKey("adj_fajr")
        val ADJ_SUNRISE = intPreferencesKey("adj_sunrise")
        val ADJ_DHUHR = intPreferencesKey("adj_dhuhr")
        val ADJ_ASR = intPreferencesKey("adj_asr")
        val ADJ_MAGHRIB = intPreferencesKey("adj_maghrib")
        val ADJ_ISHA = intPreferencesKey("adj_isha")
        val ALERT_FAJR = stringPreferencesKey("alert_fajr")
        val ALERT_DHUHR = stringPreferencesKey("alert_dhuhr")
        val ALERT_ASR = stringPreferencesKey("alert_asr")
        val ALERT_MAGHRIB = stringPreferencesKey("alert_maghrib")
        val ALERT_ISHA = stringPreferencesKey("alert_isha")
        val PRAYER_TONE = stringPreferencesKey("prayer_tone")
        val SELECTED_ADHAN_ID = stringPreferencesKey("selected_adhan_id")
        val SELECTED_ADHAN_PATH = stringPreferencesKey("selected_adhan_path")
        val CHANNEL_VER = intPreferencesKey("channel_ver")

        val LAST_SURAH = intPreferencesKey("last_surah")
        val LAST_PAGE = intPreferencesKey("last_page")
        val LAST_AYAH = intPreferencesKey("last_ayah")
        val QURAN_PAGE_MODE = booleanPreferencesKey("quran_page_mode")
        val MUSHAF_TEMPLATE = stringPreferencesKey("mushaf_template")
        val MUSHAF_PAPER_THEME = stringPreferencesKey("mushaf_paper_theme")
        val QURAN_RECITER = stringPreferencesKey("quran_reciter")
        val KHATMAH_DAYS = intPreferencesKey("khatmah_days")
        val KHATMAH_COMPLETED = intPreferencesKey("khatmah_completed")

        val HAWL_Y = intPreferencesKey("hawl_y")
        val HAWL_M = intPreferencesKey("hawl_m")
        val HAWL_D = intPreferencesKey("hawl_d")

        val MOD_MEMORIZATION = booleanPreferencesKey("mod_memorization")
        val MOD_TAWBAH = booleanPreferencesKey("mod_tawbah")
        val MOD_ZAKAT = booleanPreferencesKey("mod_zakat")
        val MOD_NAMES = booleanPreferencesKey("mod_names")
        val FAV_KHAWATER = stringSetPreferencesKey("fav_khawater_ids")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dhikrDataStore.data.map { p ->
        val template = MushafReadingTemplate.fromKey(
            p[Keys.MUSHAF_TEMPLATE] ?: if (p[Keys.QURAN_PAGE_MODE] == true) {
                MushafReadingTemplate.PAGE_FLIP_HORIZONTAL.key
            } else {
                MushafReadingTemplate.SURAH_VERTICAL_FLOW.key
            }
        )
        UserPreferences(
            themeMode = ThemeMode.entries.firstOrNull { it.key == p[Keys.THEME_MODE] } ?: ThemeMode.DARK,
            darkTone = DarkTone.entries.firstOrNull { it.key == p[Keys.DARK_TONE] } ?: DarkTone.APPLE_OLED,
            accentOption = AccentOption.entries.firstOrNull { it.key == p[Keys.ACCENT] } ?: AccentOption.GREEN,
            adaptiveMode = AdaptiveMode.entries.firstOrNull { it.key == p[Keys.ADAPTIVE_MODE] } ?: AdaptiveMode.STANDARD,
            fontScale = p[Keys.FONT_SCALE] ?: 1.0f,
            useAmiriReadingFont = p[Keys.USE_AMIRI] ?: true,
            showDiacritics = p[Keys.SHOW_DIACRITICS] ?: true,
            speechRate = p[Keys.SPEECH_RATE] ?: 0.88f,
            preferredMaleVoiceName = p[Keys.PREFERRED_MALE_VOICE] ?: "",
            respectSilentMode = p[Keys.RESPECT_SILENT] ?: true,
            quietHoursEnabled = p[Keys.QUIET_ENABLED] ?: true,
            quietStartHour = p[Keys.QUIET_START] ?: 23,
            quietEndHour = p[Keys.QUIET_END] ?: 5,
            dailySalawatGoal = p[Keys.SALAWAT_GOAL] ?: 100,
            dailyQuranPagesGoal = p[Keys.QURAN_PAGES_GOAL] ?: 4,
            salawatFormula = SalawatFormula.entries.firstOrNull { it.key == p[Keys.SALAWAT_FORMULA] } ?: SalawatFormula.SHORT,
            hijriOffsetDays = p[Keys.HIJRI_OFFSET] ?: 0,
            countryCode = p[Keys.COUNTRY_CODE] ?: "SA",
            countryNameAr = p[Keys.COUNTRY_NAME] ?: "السعودية",
            cityId = p[Keys.CITY_ID] ?: "makkah",
            cityNameAr = p[Keys.CITY_NAME] ?: "مكة المكرمة",
            latitude = p[Keys.LATITUDE] ?: 21.4225,
            longitude = p[Keys.LONGITUDE] ?: 39.8262,
            calcMethod = PrayerCalcMethod.fromKey(p[Keys.CALC_METHOD] ?: PrayerCalcMethod.UMM_AL_QURA.key),
            asrMadhab = AsrMadhabOption.fromKey(p[Keys.ASR_MADHAB] ?: AsrMadhabOption.SHAFI.key),
            highLatOption = HighLatOption.fromKey(p[Keys.HIGH_LAT] ?: HighLatOption.MIDDLE_OF_NIGHT.key),
            prayerAdjustments = PrayerAdjustmentConfig(
                fajr = p[Keys.ADJ_FAJR] ?: 0,
                sunrise = p[Keys.ADJ_SUNRISE] ?: 0,
                dhuhr = p[Keys.ADJ_DHUHR] ?: 0,
                asr = p[Keys.ADJ_ASR] ?: 0,
                maghrib = p[Keys.ADJ_MAGHRIB] ?: 0,
                isha = p[Keys.ADJ_ISHA] ?: 0
            ),
            prayerAlerts = mapOf(
                PrayerKey.FAJR to PrayerAlertMode.fromKey(p[Keys.ALERT_FAJR] ?: PrayerAlertMode.ADHAN.key),
                PrayerKey.DHUHR to PrayerAlertMode.fromKey(p[Keys.ALERT_DHUHR] ?: PrayerAlertMode.ADHAN.key),
                PrayerKey.ASR to PrayerAlertMode.fromKey(p[Keys.ALERT_ASR] ?: PrayerAlertMode.ADHAN.key),
                PrayerKey.MAGHRIB to PrayerAlertMode.fromKey(p[Keys.ALERT_MAGHRIB] ?: PrayerAlertMode.ADHAN.key),
                PrayerKey.ISHA to PrayerAlertMode.fromKey(p[Keys.ALERT_ISHA] ?: PrayerAlertMode.ADHAN.key)
            ),
            defaultPrayerToneKey = p[Keys.PRAYER_TONE] ?: "tone_hijaz_call",
            selectedAdhanVoiceId = p[Keys.SELECTED_ADHAN_ID] ?: "adhan_makkah_mulla",
            selectedAdhanLocalPath = p[Keys.SELECTED_ADHAN_PATH] ?: "",
            soundChannelVersion = p[Keys.CHANNEL_VER] ?: 1,
            lastReadSurah = p[Keys.LAST_SURAH] ?: 1,
            lastReadPage = p[Keys.LAST_PAGE] ?: 1,
            lastReadAyah = p[Keys.LAST_AYAH] ?: 1,
            quranPageMode = template == MushafReadingTemplate.PAGE_FLIP_HORIZONTAL,
            mushafTemplate = template,
            mushafPaperTheme = MushafPaperTheme.fromKey(p[Keys.MUSHAF_PAPER_THEME] ?: MushafPaperTheme.OLED_BLACK.key),
            quranReciter = QuranReciter.fromKey(p[Keys.QURAN_RECITER] ?: QuranReciter.MINSHAWY.folderKey),
            khatmahTargetDays = p[Keys.KHATMAH_DAYS] ?: 30,
            khatmahPagesCompleted = p[Keys.KHATMAH_COMPLETED] ?: 0,
            zakatHawlHijriYear = p[Keys.HAWL_Y] ?: 0,
            zakatHawlHijriMonth = p[Keys.HAWL_M] ?: 0,
            zakatHawlHijriDay = p[Keys.HAWL_D] ?: 0,
            showMemorizationLab = p[Keys.MOD_MEMORIZATION] ?: true,
            showTawbahRetreat = p[Keys.MOD_TAWBAH] ?: true,
            showZakatCalculator = p[Keys.MOD_ZAKAT] ?: true,
            showAllahNames = p[Keys.MOD_NAMES] ?: true,
            favoriteKhawaterIds = p[Keys.FAV_KHAWATER] ?: emptySet()
        )
    }

    suspend fun getSnapshot(): UserPreferences = preferencesFlow.first()

    suspend fun updateThemeMode(mode: ThemeMode) { context.dhikrDataStore.edit { it[Keys.THEME_MODE] = mode.key } }
    suspend fun updateDarkTone(tone: DarkTone) { context.dhikrDataStore.edit { it[Keys.DARK_TONE] = tone.key } }
    suspend fun updateAccent(accent: AccentOption) { context.dhikrDataStore.edit { it[Keys.ACCENT] = accent.key } }
    suspend fun updateAdaptiveMode(mode: AdaptiveMode) { context.dhikrDataStore.edit { it[Keys.ADAPTIVE_MODE] = mode.key } }
    suspend fun updateFontScale(scale: Float) { context.dhikrDataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.80f, 2.0f) } }
    suspend fun updateUseAmiri(enabled: Boolean) { context.dhikrDataStore.edit { it[Keys.USE_AMIRI] = enabled } }
    suspend fun updateShowDiacritics(enabled: Boolean) { context.dhikrDataStore.edit { it[Keys.SHOW_DIACRITICS] = enabled } }
    suspend fun updateSpeechRate(rate: Float) { context.dhikrDataStore.edit { it[Keys.SPEECH_RATE] = rate.coerceIn(0.55f, 1.35f) } }
    suspend fun updatePreferredMaleVoiceName(voiceName: String) {
        context.dhikrDataStore.edit { it[Keys.PREFERRED_MALE_VOICE] = voiceName }
    }
    suspend fun updateRespectSilent(enabled: Boolean) { context.dhikrDataStore.edit { it[Keys.RESPECT_SILENT] = enabled } }
    suspend fun updateQuietHours(enabled: Boolean, start: Int, end: Int) {
        context.dhikrDataStore.edit {
            it[Keys.QUIET_ENABLED] = enabled
            it[Keys.QUIET_START] = start.coerceIn(0, 23)
            it[Keys.QUIET_END] = end.coerceIn(0, 23)
        }
    }
    suspend fun updateDailySalawatGoal(goal: Int) { context.dhikrDataStore.edit { it[Keys.SALAWAT_GOAL] = goal.coerceIn(10, 5000) } }
    suspend fun updateSalawatFormula(formula: SalawatFormula) { context.dhikrDataStore.edit { it[Keys.SALAWAT_FORMULA] = formula.key } }
    suspend fun updateHijriOffset(days: Int) { context.dhikrDataStore.edit { it[Keys.HIJRI_OFFSET] = days.coerceIn(-2, 2) } }

    suspend fun updateCity(
        id: String,
        nameAr: String,
        lat: Double,
        lon: Double,
        method: PrayerCalcMethod? = null,
        countryCode: String? = null,
        countryNameAr: String? = null
    ) {
        context.dhikrDataStore.edit {
            it[Keys.CITY_ID] = id
            it[Keys.CITY_NAME] = nameAr
            it[Keys.LATITUDE] = lat
            it[Keys.LONGITUDE] = lon
            if (method != null) it[Keys.CALC_METHOD] = method.key
            if (countryCode != null) it[Keys.COUNTRY_CODE] = countryCode
            if (countryNameAr != null) it[Keys.COUNTRY_NAME] = countryNameAr
        }
    }

    suspend fun updateCalcMethod(method: PrayerCalcMethod) { context.dhikrDataStore.edit { it[Keys.CALC_METHOD] = method.key } }
    suspend fun updateAsrMadhab(madhab: AsrMadhabOption) { context.dhikrDataStore.edit { it[Keys.ASR_MADHAB] = madhab.key } }
    suspend fun updateHighLat(option: HighLatOption) { context.dhikrDataStore.edit { it[Keys.HIGH_LAT] = option.key } }

    suspend fun updatePrayerAdjustment(prayer: PrayerKey, minutes: Int) {
        val clamped = minutes.coerceIn(-30, 30)
        context.dhikrDataStore.edit {
            when (prayer) {
                PrayerKey.FAJR -> it[Keys.ADJ_FAJR] = clamped
                PrayerKey.SUNRISE -> it[Keys.ADJ_SUNRISE] = clamped
                PrayerKey.DHUHR -> it[Keys.ADJ_DHUHR] = clamped
                PrayerKey.ASR -> it[Keys.ADJ_ASR] = clamped
                PrayerKey.MAGHRIB -> it[Keys.ADJ_MAGHRIB] = clamped
                PrayerKey.ISHA -> it[Keys.ADJ_ISHA] = clamped
            }
        }
    }

    suspend fun updatePrayerAlertMode(prayer: PrayerKey, mode: PrayerAlertMode) {
        context.dhikrDataStore.edit {
            when (prayer) {
                PrayerKey.FAJR -> it[Keys.ALERT_FAJR] = mode.key
                PrayerKey.DHUHR -> it[Keys.ALERT_DHUHR] = mode.key
                PrayerKey.ASR -> it[Keys.ALERT_ASR] = mode.key
                PrayerKey.MAGHRIB -> it[Keys.ALERT_MAGHRIB] = mode.key
                PrayerKey.ISHA -> it[Keys.ALERT_ISHA] = mode.key
                PrayerKey.SUNRISE -> Unit
            }
        }
    }

    suspend fun updateDefaultPrayerTone(toneKey: String): Int {
        var newVer = 1
        context.dhikrDataStore.edit {
            it[Keys.PRAYER_TONE] = toneKey
            newVer = (it[Keys.CHANNEL_VER] ?: 1) + 1
            it[Keys.CHANNEL_VER] = newVer
        }
        return newVer
    }

    suspend fun updateSelectedAdhanVoice(voiceId: String, localPath: String, fallbackToneKey: String): Int {
        var newVer = 1
        context.dhikrDataStore.edit {
            it[Keys.SELECTED_ADHAN_ID] = voiceId
            it[Keys.SELECTED_ADHAN_PATH] = localPath
            it[Keys.PRAYER_TONE] = fallbackToneKey
            newVer = (it[Keys.CHANNEL_VER] ?: 1) + 1
            it[Keys.CHANNEL_VER] = newVer
        }
        return newVer
    }

    suspend fun bumpChannelVersion(): Int {
        var newVer = 1
        context.dhikrDataStore.edit {
            newVer = (it[Keys.CHANNEL_VER] ?: 1) + 1
            it[Keys.CHANNEL_VER] = newVer
        }
        return newVer
    }

    suspend fun updateLastQuranPosition(surah: Int, page: Int, ayah: Int = 1) {
        context.dhikrDataStore.edit {
            it[Keys.LAST_SURAH] = surah.coerceIn(1, 114)
            it[Keys.LAST_PAGE] = page.coerceIn(1, 604)
            it[Keys.LAST_AYAH] = ayah.coerceAtLeast(1)
        }
    }

    suspend fun updateQuranPageMode(pageMode: Boolean) {
        context.dhikrDataStore.edit {
            it[Keys.QURAN_PAGE_MODE] = pageMode
            it[Keys.MUSHAF_TEMPLATE] = if (pageMode) {
                MushafReadingTemplate.PAGE_FLIP_HORIZONTAL.key
            } else {
                MushafReadingTemplate.SURAH_VERTICAL_FLOW.key
            }
        }
    }

    suspend fun updateMushafTemplate(template: MushafReadingTemplate) {
        context.dhikrDataStore.edit {
            it[Keys.MUSHAF_TEMPLATE] = template.key
            it[Keys.QURAN_PAGE_MODE] = template == MushafReadingTemplate.PAGE_FLIP_HORIZONTAL
        }
    }

    suspend fun updateMushafPaperTheme(theme: MushafPaperTheme) {
        context.dhikrDataStore.edit {
            it[Keys.MUSHAF_PAPER_THEME] = theme.key
        }
    }

    suspend fun updateQuranReciter(reciter: QuranReciter) {
        context.dhikrDataStore.edit {
            it[Keys.QURAN_RECITER] = reciter.folderKey
        }
    }

    suspend fun updateKhatmahPlan(days: Int, pagesCompleted: Int) {
        context.dhikrDataStore.edit {
            it[Keys.KHATMAH_DAYS] = days.coerceIn(7, 180)
            it[Keys.KHATMAH_COMPLETED] = pagesCompleted.coerceIn(0, 604)
            it[Keys.QURAN_PAGES_GOAL] = (604 / days.coerceIn(7, 180)).coerceAtLeast(2)
        }
    }

    suspend fun updateZakatHawl(y: Int, m: Int, d: Int) {
        context.dhikrDataStore.edit {
            it[Keys.HAWL_Y] = y
            it[Keys.HAWL_M] = m
            it[Keys.HAWL_D] = d
        }
    }

    suspend fun updateModularToggles(
        memorization: Boolean? = null,
        tawbah: Boolean? = null,
        zakat: Boolean? = null,
        names: Boolean? = null
    ) {
        context.dhikrDataStore.edit {
            if (memorization != null) it[Keys.MOD_MEMORIZATION] = memorization
            if (tawbah != null) it[Keys.MOD_TAWBAH] = tawbah
            if (zakat != null) it[Keys.MOD_ZAKAT] = zakat
            if (names != null) it[Keys.MOD_NAMES] = names
        }
    }

    suspend fun toggleFavoriteKhawater(id: String): Boolean {
        var added = false
        context.dhikrDataStore.edit {
            val current = it[Keys.FAV_KHAWATER] ?: emptySet()
            if (id in current) {
                it[Keys.FAV_KHAWATER] = current - id
                added = false
            } else {
                it[Keys.FAV_KHAWATER] = current + id
                added = true
            }
        }
        return added
    }
}
