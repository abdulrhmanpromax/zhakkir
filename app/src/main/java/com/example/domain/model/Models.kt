package com.example.domain.model

import androidx.annotation.RawRes
import androidx.compose.runtime.Immutable
import com.example.R

enum class MainTab(val route: String, val labelAr: String) {
    TODAY("today", "اليوم"),
    QURAN("quran", "القرآن"),
    ADHKAR("adhkar", "الأذكار"),
    ILM("ilm", "العلم"),
    PRAYER_TOOLS("prayer_tools", "الصلاة والأدوات")
}

enum class ThemeMode(val key: String, val labelAr: String) {
    DARK("dark", "الليلي الفحمي"),
    PAPER("paper", "الورقي الدافئ"),
    LIGHT("light", "النهاري النقي"),
    SYSTEM("system", "تلقائي")
}

enum class DarkTone(val key: String, val labelAr: String) {
    APPLE_OLED("apple_oled", "فحمي داكن"),
    WARM_CHARCOAL("warm_charcoal", "فحمي دافئ"),
    DEEP_NIGHT("deep_night", "ليلي هادئ")
}

enum class AccentOption(val key: String, val labelAr: String, val darkHex: Long, val lightHex: Long) {
    GREEN("green", "أخضر زمردي", 0xFF2ECC71, 0xFF1E8E5A),
    GOLD("gold", "ذهبي وقور", 0xFFD4AF37, 0xFFB58922),
    BLUE("blue", "أزرق هادئ", 0xFF38BDF8, 0xFF0284C7),
    PURPLE("purple", "بنفسجي هادئ", 0xFF818CF8, 0xFF4F46E5)
}

enum class AdaptiveMode(val key: String, val labelAr: String, val subtitleAr: String) {
    STANDARD("standard", "الوضع المعتاد", "عرض كامل ومتوازن لجميع الأقسام"),
    SENIORS("seniors", "الخط الكبير (لكبار السن)", "خطوط كبيرة وواضحة وتصفح مبسّط"),
    HAID_NIFAS("haid_nifas", "وضع العذر الشرعي", "حفظ سلسلة الالتزام ومتابعة الأذكار والقضاء"),
    TRAVELER("traveler", "وضع السفر", "أحكام القصر والجمع وأذكار المسافر")
}

enum class SalawatFormula(val key: String, val titleAr: String, val textAr: String) {
    SHORT("short", "المختصرة", "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ ﷺ"),
    IBRAHIMI("ibrahimi", "الصلاة الإبراهيمية", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ، اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ"),
    BLESSED("blessed", "الجامعة", "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى عَبْدِكَ وَرَسُولِكَ مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِينَ")
}

enum class BuiltInTone(
    val key: String,
    val labelAr: String,
    val subtitleAr: String,
    val spokenPhraseAr: String,
    @RawRes val rawResId: Int
) {
    MADINAH_CHIME(
        "tone_madinah_chime",
        "تكبيرة الإحرام والنداء",
        "تكبير شرعي مسموع بدون موسيقى",
        "اللَّهُ أَكْبَرُ اللَّهُ أَكْبَرُ، لَا إِلَهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ اللَّهُ أَكْبَرُ، وَلِلَّهِ الْحَمْدُ",
        R.raw.tone_madinah_chime
    ),
    HIJAZ_CALL(
        "tone_hijaz_call",
        "تكبير الأذان التام",
        "حيّ على الصلاة حيّ على الفلاح بصوت وقور",
        "اللَّهُ أَكْبَرُ اللَّهُ أَكْبَرُ، حَيَّ عَلَى الصَّلَاةِ، حَيَّ عَلَى الْفَلَاحِ، اللَّهُ أَكْبَرُ اللَّهُ أَكْبَرُ، لَا إِلَهَ إِلَّا اللَّهُ",
        R.raw.tone_hijaz_call
    ),
    FAJR_DEW(
        "tone_fajr_dew",
        "تذكير أذكار الصباح والمساء",
        "أصبحنا وأصبح الملك لله بصوت واضح",
        "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
        R.raw.tone_fajr_dew
    ),
    HARAM_ECHO(
        "tone_haram_echo",
        "الصلاة على النبي ﷺ",
        "اللهم صلّ وسلّم وبارك على نبينا محمد ﷺ",
        "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى نَبِيِّنَا مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِينَ",
        R.raw.tone_haram_echo
    ),
    SAKINA_DROP(
        "tone_sakina_drop",
        "تسبيح واستغفار خاشع",
        "سبحان الله وبحمده سبحان الله العظيم",
        "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ، أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ",
        R.raw.tone_sakina_drop
    ),
    SOFT_CRYSTAL(
        "tone_soft_crystal",
        "حوقلة وذكر موجز",
        "لا حول ولا قوة إلا بالله العلي العظيم",
        "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ الْعَلِيِّ الْعَظِيمِ",
        R.raw.tone_soft_crystal
    );

    companion object {
        fun fromKey(key: String): BuiltInTone = entries.firstOrNull { it.key == key } ?: MADINAH_CHIME
    }
}

enum class PrayerCalcMethod(val key: String, val labelAr: String) {
    UMM_AL_QURA("umm_al_qura", "أم القرى (مكة المكرمة)"),
    MWL("mwl", "رابطة العالم الإسلامي"),
    EGYPTIAN("egyptian", "الهيئة المصرية العامة للمساحة"),
    KARACHI("karachi", "جامعة العلوم الإسلامية بكراتشي"),
    ISNA("isna", "الجمعية الإسلامية بأمريكا الشمالية"),
    KUWAIT("kuwait", "الكويت"),
    QATAR("qatar", "قطر"),
    DUBAI("dubai", "دبي"),
    TURKEY("turkey", "رئاسة الشؤون الدينية التركية"),
    MALAYSIA("malaysia", "ماليزيا"),
    INDONESIA("indonesia", "إندونيسيا");

    companion object {
        fun fromKey(key: String): PrayerCalcMethod = entries.firstOrNull { it.key == key } ?: UMM_AL_QURA
    }
}

enum class AsrMadhabOption(val key: String, val labelAr: String) {
    SHAFI("shafi", "الجمهور (الشافعي والمالكي والحنبلي)"),
    HANAFI("hanafi", "المذهب الحنفي");

    companion object {
        fun fromKey(key: String): AsrMadhabOption = entries.firstOrNull { it.key == key } ?: SHAFI
    }
}

enum class HighLatOption(val key: String, val labelAr: String) {
    MIDDLE_OF_NIGHT("middle", "منتصف الليل"),
    SEVENTH_OF_NIGHT("seventh", "سُبع الليل"),
    TWILIGHT_ANGLE("twilight", "زاوية الشفق");

    companion object {
        fun fromKey(key: String): HighLatOption = entries.firstOrNull { it.key == key } ?: MIDDLE_OF_NIGHT
    }
}

enum class PrayerAlertMode(val key: String, val labelAr: String) {
    ADHAN("adhan", "أذان حقيقي / تكبير"),
    PRE_15("pre_15", "تذكير قبل ١٥ د"),
    PRE_10("pre_10", "تذكير قبل ١٠ د"),
    PRE_5("pre_5", "تذكير قبل ٥ د"),
    SILENT_BANNER("silent", "إشعار صامت"),
    OFF("off", "إيقاف");

    companion object {
        fun fromKey(key: String): PrayerAlertMode = entries.firstOrNull { it.key == key } ?: ADHAN
    }
}

@Immutable
data class OfflineCity(
    val id: String,
    val nameAr: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double,
    val defaultMethod: PrayerCalcMethod
)

@Immutable
data class HijriDateInfo(
    val year: Int,
    val month: Int,
    val day: Int,
    val monthNameAr: String,
    val monthLength: Int,
    val formattedAr: String,
    val gregorianFormattedAr: String,
    val virtuousBadges: List<VirtuousDayBadge>
)

@Immutable
data class VirtuousDayBadge(
    val titleAr: String,
    val detailAr: String,
    val isGolden: Boolean = false
)

enum class PrayerKey(val key: String, val nameAr: String) {
    FAJR("fajr", "الفجر"),
    SUNRISE("sunrise", "الشروق"),
    DHUHR("dhuhr", "الظهر"),
    ASR("asr", "العصر"),
    MAGHRIB("maghrib", "المغرب"),
    ISHA("isha", "العشاء")
}

@Immutable
data class PrayerTimeEntry(
    val prayer: PrayerKey,
    val epochMillis: Long,
    val formattedTime: String,
    val isNext: Boolean = false,
    val isObligatory: Boolean = true
)

@Immutable
data class DailyPrayerSchedule(
    val cityNameAr: String,
    val methodNameAr: String,
    val isRamadanUmmAlQuraAdjusted: Boolean,
    val prayers: List<PrayerTimeEntry>,
    val nextPrayer: PrayerTimeEntry,
    val countdownText: String,
    val duhaStartFormatted: String,
    val midnightFormatted: String,
    val lastThirdFormatted: String,
    val qiblaDirectionDegrees: Double
)

@Immutable
data class QiblaCompassState(
    val hasHardwareSensor: Boolean = false,
    val usingFallbackSensors: Boolean = false,
    val headingTrueNorth: Float = 0f,
    val qiblaBearing: Float = 0f,
    val relativeAngle: Float = 0f,
    val isAligned: Boolean = false,
    val needsCalibration: Boolean = false,
    val magneticInterference: Boolean = false,
    val distanceKmToKaaba: Int = 0,
    val isInsideMakkah: Boolean = false
)

@Immutable
data class SurahSummary(
    val number: Int,
    val nameAr: String,
    val englishName: String,
    val revelationAr: String,
    val ayahCount: Int,
    val startPage: Int,
    val startJuz: Int
)

@Immutable
data class QuranAyahModel(
    val surahNumber: Int,
    val surahNameAr: String,
    val ayahNumber: Int,
    val textUthmani: String,
    val juz: Int,
    val page: Int,
    val hizbQuarter: Int,
    val isSajdah: Boolean
)

@Immutable
data class GhareebWord(
    val word: String,
    val meaning: String
)

@Immutable
data class MutoonLevelInfo(
    val level: Int,
    val titleAr: String,
    val subtitleAr: String
)

@Immutable
data class MutoonBook(
    val id: String,
    val level: Int,
    val subjectAr: String,
    val titleAr: String,
    val authorAr: String,
    val zubdahPoints: List<String>,
    val sections: List<MutoonSection>
)

@Immutable
data class MutoonSection(
    val id: String,
    val headingAr: String,
    val textAr: String,
    val glossary: Map<String, String> = emptyMap(),
    val audioKey: String = ""
)

@Immutable
data class HadithCollectionBook(
    val id: String,
    val titleAr: String,
    val authorAr: String,
    val countLabel: String,
    val items: List<HadithItem>
)

@Immutable
data class HadithItem(
    val id: String,
    val bookId: String,
    val titleAr: String,
    val textAr: String,
    val narratorAr: String,
    val sourceAr: String,
    val gradeAr: String,
    val benefitsAr: String,
    val audioKey: String = "hadith_$id"
)

@Immutable
data class WeakHadithCheckItem(
    val id: String,
    val spreadTextAr: String,
    val rulingAr: String,
    val explanationAr: String,
    val authenticAlternativeAr: String,
    val authenticSourceAr: String
)

@Immutable
data class NooraniaLesson(
    val number: Int,
    val titleAr: String,
    val objectiveAr: String,
    val htmlExamples: List<NooraniaExample>,
    val quizPromptAr: String,
    val quizSpokenAr: String,
    val quizOptions: List<String>,
    val correctOptionIndex: Int
)

@Immutable
data class NooraniaExample(
    val labelAr: String,
    val spokenAr: String,
    val coloredHtml: String,
    val ruleHintAr: String
)

@Immutable
data class AllahNameItem(
    val number: Int,
    val nameAr: String,
    val meaningAr: String
)

@Immutable
data class DailyWisdomItem(
    val titleAr: String,
    val bodyAr: String,
    val sourceAr: String,
    val benefitAr: String
)

@Immutable
data class SanctuaryCategory(
    val id: String,
    val emotionTitleAr: String,
    val comfortLineAr: String,
    val items: List<SanctuaryItem>
)

@Immutable
data class SanctuaryItem(
    val titleAr: String,
    val textAr: String,
    val sourceAr: String,
    val gradeAr: String,
    val benefitAr: String,
    val recommendedCount: Int = 1,
    val audioKey: String = ""
)

@Immutable
data class KhawaterCategory(
    val key: String,
    val titleAr: String,
    val subtitleAr: String
)

@Immutable
data class KhawaterItem(
    val id: String,
    val audioKey: String,
    val categoryKey: String,
    val categoryTitleAr: String,
    val titleAr: String,
    val quoteAr: String,
    val bodyAr: String,
    val sourceAr: String
)

@Immutable
data class ZakatInput(
    val cashAmount: Double = 0.0,
    val goldGrams24k: Double = 0.0,
    val goldPricePerGram: Double = 320.0,
    val silverGrams: Double = 0.0,
    val silverPricePerGram: Double = 4.0,
    val tradeGoodsValue: Double = 0.0,
    val stocksValue: Double = 0.0,
    val debtsDeductible: Double = 0.0,
    val cropValue: Double = 0.0,
    val cropRainIrrigated: Boolean = true,
    val livestockSheepCount: Int = 0,
    val useHijriYearRate: Boolean = true
)

@Immutable
data class ZakatResult(
    val totalZakatableWealth: Double,
    val goldNisabValue: Double,
    val silverNisabValue: Double,
    val meetsGoldNisab: Boolean,
    val wealthZakatDue: Double,
    val cropZakatDue: Double,
    val livestockZakatText: String,
    val totalCashDue: Double,
    val rateLabel: String
)

@Immutable
data class ShareCardPayload(
    val categoryLabel: String,
    val bodyText: String,
    val sourceText: String
)

enum class MushafReadingTemplate(val key: String, val labelAr: String, val subtitleAr: String) {
    PAGE_FLIP_HORIZONTAL("page_flip", "تقليب صفحات", "تصفح صفحات المصحف يميناً ويساراً (١–٦٠٤)"),
    SURAH_VERTICAL_FLOW("vertical_flow", "سورة متصلة", "نص مصحفي متصل للسورة كاملة من الأعلى للأسفل"),
    FOCUS_LARGE("focus_large", "تركيز مكبّر", "نص مصحفي متصل بحجم كبير جداً ومريح للقراءة الطويلة");

    companion object {
        fun fromKey(key: String): MushafReadingTemplate =
            entries.firstOrNull { it.key == key } ?: SURAH_VERTICAL_FLOW
    }
}

enum class MushafPaperTheme(
    val key: String,
    val labelAr: String,
    val backgroundHex: Long,
    val textHex: Long,
    val accentHex: Long,
    val bannerSurfaceHex: Long
) {
    OLED_BLACK("oled_black", "الليلي الفحمي", 0xFF000000, 0xFFF5F5F7, 0xFFD4AF37, 0xFF161618),
    WARM_CREAM("warm_cream", "الورقي الدافئ", 0xFFFBF7F0, 0xFF1C1917, 0xFF8C6218, 0xFFF2ECE1),
    PURE_WHITE("pure_white", "النهاري النقي", 0xFFF4F5F7, 0xFF111827, 0xFF1E8E5A, 0xFFE8EAEE);

    companion object {
        fun fromKey(key: String): MushafPaperTheme =
            entries.firstOrNull { it.key == key } ?: OLED_BLACK
    }
}

enum class QuranReciter(val folderKey: String, val labelAr: String, val styleAr: String) {
    MINSHAWY("Minshawy_Murattal_128kbps", "الشيخ محمد صديق المنشاوي", "المصحف المرتل الخاشع"),
    ALAFASY("Alafasy_128kbps", "الشيخ مشاري راشد العفاسي", "تلاوة مرتلة ندية"),
    HUSARY("Husary_128kbps", "الشيخ محمود خليل الحصري", "المصحف المرتل المتقن");

    companion object {
        fun fromKey(key: String): QuranReciter =
            entries.firstOrNull { it.folderKey == key } ?: MINSHAWY
    }
}

@Immutable
data class CountryCatalogItem(
    val code: String,
    val nameAr: String,
    val nameEn: String,
    val flagEmoji: String,
    val defaultMethod: PrayerCalcMethod,
    val cities: List<OfflineCity>
)

@Immutable
data class AdhanVoiceCatalogItem(
    val id: String,
    val titleAr: String,
    val muezzinAr: String,
    val placeAr: String,
    val remoteUrls: List<String>,
    val fallbackTone: BuiltInTone,
    val isFajrSpecial: Boolean = false
)

@Immutable
data class ReligiousAudioTrack(
    val id: String,
    val titleAr: String,
    val reciterAr: String,
    val categoryAr: String,
    val durationLabel: String,
    val remoteUrls: List<String>,
    val fallbackSpokenTextAr: String,
    val fallbackTone: BuiltInTone
)

enum class AudioRepeatMode(val targetCount: Int, val labelAr: String) {
    ONCE(1, "1×"),
    THREE(3, "3×"),
    FIVE(5, "5×"),
    INFINITE(-1, "مستمر");

    fun next(): AudioRepeatMode = when (this) {
        ONCE -> THREE
        THREE -> FIVE
        FIVE -> INFINITE
        INFINITE -> ONCE
    }
}

@Immutable
data class MiniPlayerState(
    val isActive: Boolean = false,
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val isLooping: Boolean = false,
    val repeatMode: AudioRepeatMode = AudioRepeatMode.ONCE,
    val currentRepeatIteration: Int = 1,
    val playbackSpeed: Float = 1.0f,
    val trackId: String = "",
    val titleAr: String = "",
    val subtitleAr: String = "",
    val progressFraction: Float = 0f,
    val isOfflineCached: Boolean = true,
    val statusNoteAr: String? = null
)
