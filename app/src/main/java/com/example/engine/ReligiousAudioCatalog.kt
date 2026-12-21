package com.example.engine

import com.example.domain.model.AdhanVoiceCatalogItem
import com.example.domain.model.BuiltInTone
import com.example.domain.model.QuranReciter
import com.example.domain.model.ReligiousAudioTrack
import java.util.Locale

object ReligiousAudioCatalog {

    val adhanVoices: List<AdhanVoiceCatalogItem> = listOf(
        AdhanVoiceCatalogItem(
            id = "adhan_makkah_mulla",
            titleAr = "أذان الحرم المكي الشريف",
            muezzinAr = "الشيخ علي أحمد ملا",
            placeAr = "مكة المكرمة",
            remoteUrls = listOf(
                "https://cdn.aladhan.com/audio/adhans/a1.mp3",
                "https://www.islamcan.com/audio/adhan/azan1.mp3"
            ),
            fallbackTone = BuiltInTone.HARAM_ECHO
        ),
        AdhanVoiceCatalogItem(
            id = "adhan_madinah_hijazi",
            titleAr = "أذان المسجد النبوي / الحجازي",
            muezzinAr = "مؤذن المسجد النبوي الشريف",
            placeAr = "المدينة المنورة",
            remoteUrls = listOf(
                "https://cdn.aladhan.com/audio/adhans/a2.mp3",
                "https://www.islamcan.com/audio/adhan/azan2.mp3"
            ),
            fallbackTone = BuiltInTone.MADINAH_CHIME
        ),
        AdhanVoiceCatalogItem(
            id = "adhan_alaqsa_quds",
            titleAr = "أذان المسجد الأقصى المبارك",
            muezzinAr = "نداء بيت المقدس",
            placeAr = "القدس الشريف",
            remoteUrls = listOf(
                "https://cdn.aladhan.com/audio/adhans/a3.mp3",
                "https://www.islamcan.com/audio/adhan/azan3.mp3"
            ),
            fallbackTone = BuiltInTone.HIJAZ_CALL
        ),
        AdhanVoiceCatalogItem(
            id = "adhan_mishary_alafasy",
            titleAr = "أذان الشيخ مشاري راشد العفاسي",
            muezzinAr = "الشيخ مشاري راشد العفاسي",
            placeAr = "الكويت",
            remoteUrls = listOf(
                "https://cdn.aladhan.com/audio/adhans/a4.mp3",
                "https://www.islamcan.com/audio/adhan/azan11.mp3"
            ),
            fallbackTone = BuiltInTone.HIJAZ_CALL
        ),
        AdhanVoiceCatalogItem(
            id = "adhan_nasser_alqatami",
            titleAr = "أذان الشيخ ناصر القطامي",
            muezzinAr = "الشيخ ناصر القطامي",
            placeAr = "الرياض",
            remoteUrls = listOf(
                "https://cdn.aladhan.com/audio/adhans/a7.mp3",
                "https://www.islamcan.com/audio/adhan/azan12.mp3"
            ),
            fallbackTone = BuiltInTone.SAKINA_DROP
        ),
        AdhanVoiceCatalogItem(
            id = "adhan_fajr_special",
            titleAr = "أذان الفجر (الصلاة خير من النوم)",
            muezzinAr = "نداء الفجر الخاشع",
            placeAr = "خاص بصلاة الفجر",
            remoteUrls = listOf(
                "https://cdn.aladhan.com/audio/adhans/a9.mp3",
                "https://www.islamcan.com/audio/adhan/azan6.mp3"
            ),
            fallbackTone = BuiltInTone.FAJR_DEW,
            isFajrSpecial = true
        )
    )

    val audioTracks: List<ReligiousAudioTrack> = listOf(
        ReligiousAudioTrack(
            id = "hub_minshawy_kursi",
            titleAr = "آية الكرسي وخواتيم البقرة",
            reciterAr = "الشيخ محمد صديق المنشاوي",
            categoryAr = "تلاوات خاشعة",
            durationLabel = "تلاوة مرتلة",
            remoteUrls = listOf(
                "https://www.everyayah.com/data/Minshawy_Murattal_128kbps/002255.mp3"
            ),
            fallbackSpokenTextAr = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ",
            fallbackTone = BuiltInTone.HARAM_ECHO
        ),
        ReligiousAudioTrack(
            id = "hub_minshawy_fatiha",
            titleAr = "سورة الفاتحة — تلاوة المنشاوي",
            reciterAr = "الشيخ محمد صديق المنشاوي",
            categoryAr = "تلاوات خاشعة",
            durationLabel = "المصحف المرتل",
            remoteUrls = listOf(
                "https://server10.mp3quran.net/minsh/001.mp3",
                "https://www.everyayah.com/data/Minshawy_Murattal_128kbps/001001.mp3"
            ),
            fallbackSpokenTextAr = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ . الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ . الرَّحْمَٰنِ الرَّحِيمِ . مَالِكِ يَوْمِ الدِّينِ",
            fallbackTone = BuiltInTone.MADINAH_CHIME
        ),
        ReligiousAudioTrack(
            id = "hub_minshawy_mulk",
            titleAr = "سورة الملك (المنجية قبل النوم)",
            reciterAr = "الشيخ محمد صديق المنشاوي",
            categoryAr = "ورد المساء والنوم",
            durationLabel = "المصحف المرتل",
            remoteUrls = listOf(
                "https://server10.mp3quran.net/minsh/067.mp3",
                "https://www.everyayah.com/data/Minshawy_Murattal_128kbps/067001.mp3"
            ),
            fallbackSpokenTextAr = "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ . الَّذِي خَلَقَ الْمَوْتَ وَالْحَيَاةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًا",
            fallbackTone = BuiltInTone.SAKINA_DROP
        ),
        ReligiousAudioTrack(
            id = "hub_minshawy_ikhlas_muawwidhat",
            titleAr = "سورة الإخلاص والمعوذتين",
            reciterAr = "الشيخ محمد صديق المنشاوي",
            categoryAr = "التحصين اليومي",
            durationLabel = "تلاوة مرتلة",
            remoteUrls = listOf(
                "https://server10.mp3quran.net/minsh/112.mp3",
                "https://www.everyayah.com/data/Minshawy_Murattal_128kbps/112001.mp3"
            ),
            fallbackSpokenTextAr = "قُلْ هُوَ اللَّهُ أَحَدٌ . اللَّهُ الصَّمَدُ . لَمْ يَلِدْ وَلَمْ يُولَدْ . وَلَمْ يَكُنْ لَهُ كُفُوًا أَحَدٌ",
            fallbackTone = BuiltInTone.FAJR_DEW
        ),
        ReligiousAudioTrack(
            id = "hub_morning_adhkar_audio",
            titleAr = "ورد أذكار الصباح المسموع",
            reciterAr = "قراءة صوتية هادئة",
            categoryAr = "الأذكار اليومية",
            durationLabel = "تحصين الصباح",
            remoteUrls = listOf(
                "https://www.everyayah.com/data/Minshawy_Murattal_128kbps/002255.mp3"
            ),
            fallbackSpokenTextAr = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            fallbackTone = BuiltInTone.FAJR_DEW
        ),
        ReligiousAudioTrack(
            id = "hub_ruqyah_shariah",
            titleAr = "الرقية الشرعية الميسرة من القرآن والسنة",
            reciterAr = "الشيخ محمد صديق المنشاوي + الدعاء المأثور",
            categoryAr = "الرقية والسكينة",
            durationLabel = "شفاء وطمأنينة",
            remoteUrls = listOf(
                "https://www.everyayah.com/data/Minshawy_Murattal_128kbps/002285.mp3"
            ),
            fallbackSpokenTextAr = "بِسْمِ اللَّهِ أَرْقِيكَ، مِنْ كُلِّ شَيْءٍ يُؤْذِيكَ، مِنْ شَرِّ كُلِّ نَفْسٍ أَوْ عَيْنِ حَاسِدٍ اللَّهُ يَشْفِيكَ، بِسْمِ اللَّهِ أَرْقِيكَ",
            fallbackTone = BuiltInTone.SAKINA_DROP
        ),
        ReligiousAudioTrack(
            id = "hub_salawat_calm",
            titleAr = "الصلاة على النبي ﷺ — تذكير هادئ",
            reciterAr = "صيغة الصلاة الإبراهيمية والمختصرة",
            categoryAr = "الصلاة على النبي ﷺ",
            durationLabel = "ذكر وسكينة",
            remoteUrls = emptyList(),
            fallbackSpokenTextAr = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى نَبِيِّنَا مُحَمَّدٍ، اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
            fallbackTone = BuiltInTone.MADINAH_CHIME
        )
    )

    fun buildEveryAyahUrl(reciter: QuranReciter, surahNumber: Int, ayahNumber: Int): String {
        val code = String.format(Locale.US, "%03d%03d", surahNumber.coerceIn(1, 114), ayahNumber.coerceAtLeast(1))
        return "https://www.everyayah.com/data/${reciter.folderKey}/$code.mp3"
    }

    fun buildAyahCacheId(reciter: QuranReciter, surahNumber: Int, ayahNumber: Int): String {
        val code = String.format(Locale.US, "%03d%03d", surahNumber.coerceIn(1, 114), ayahNumber.coerceAtLeast(1))
        return "ayah_${reciter.folderKey}_$code"
    }
}
