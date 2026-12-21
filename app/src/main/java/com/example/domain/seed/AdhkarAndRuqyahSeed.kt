package com.example.domain.seed

import com.example.data.db.AdhkarItemEntity
import com.example.data.db.ReminderRuleEntity
import com.example.data.db.TasbihItemEntity
import com.example.domain.model.DailyWisdomItem
import com.example.domain.model.SanctuaryCategory
import com.example.domain.model.SanctuaryItem

object AdhkarAndRuqyahSeed {

    const val CAT_MORNING = "morning"
    const val CAT_EVENING = "evening"
    const val CAT_AFTER_PRAYER = "after_prayer"
    const val CAT_SLEEP = "sleep"
    const val CAT_WUDU_MOSQUE = "wudu_mosque"
    const val CAT_FOOD_TRAVEL = "food_travel"
    const val CAT_SALAWAT = "salawat"
    const val CAT_CUSTOM = "custom"

    val defaultReminders: List<ReminderRuleEntity> = listOf(
        ReminderRuleEntity(
            key = "salawat",
            titleAr = "منبّه الصلاة على النبي ﷺ",
            subtitleAr = "تذكير دوري منتظم مع مضاعفة الجمعة",
            spokenTextAr = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
            isEnabled = true,
            isIntervalBased = true,
            intervalMinutes = 30,
            fridayBoost = true,
            builtInToneKey = "tone_madinah_chime"
        ),
        ReminderRuleEntity(
            key = "morning_adhkar",
            titleAr = "أذكار الصباح",
            subtitleAr = "حصن يومك بعد صلاة الفجر",
            spokenTextAr = "حان وقت أذكار الصباح",
            isEnabled = true,
            isIntervalBased = false,
            fixedHour = 6,
            fixedMinute = 15,
            builtInToneKey = "tone_fajr_dew"
        ),
        ReminderRuleEntity(
            key = "evening_adhkar",
            titleAr = "أذكار المساء",
            subtitleAr = "سكينة المساء بعد صلاة العصر",
            spokenTextAr = "حان وقت أذكار المساء",
            isEnabled = true,
            isIntervalBased = false,
            fixedHour = 16,
            fixedMinute = 45,
            builtInToneKey = "tone_sakina_drop"
        ),
        ReminderRuleEntity(
            key = "sleep_adhkar",
            titleAr = "أذكار النوم",
            subtitleAr = "ختام اليوم بالطمأنينة والحفظ",
            spokenTextAr = "لا تنسَ أذكار النوم قبل أن تنام",
            isEnabled = true,
            isIntervalBased = false,
            fixedHour = 22,
            fixedMinute = 0,
            builtInToneKey = "tone_soft_crystal"
        ),
        ReminderRuleEntity(
            key = "friday_kahf",
            titleAr = "سنن الجمعة وسورة الكهف",
            subtitleAr = "نور ما بين الجمعتين والإكثار من الصلاة على النبي ﷺ",
            spokenTextAr = "طابت جمعتك، لا تنسَ قراءة سورة الكهف والإكثار من الصلاة على النبي ﷺ",
            isEnabled = true,
            isIntervalBased = false,
            fixedHour = 10,
            fixedMinute = 0,
            fridayOnly = true,
            builtInToneKey = "tone_hijaz_call"
        )
    )

    val defaultTasbihItems: List<TasbihItemEntity> = listOf(
        TasbihItemEntity(phraseAr = "سُبْحَانَ اللَّهِ", target = 33),
        TasbihItemEntity(phraseAr = "الحَمْدُ لِلَّهِ", target = 33),
        TasbihItemEntity(phraseAr = "اللَّهُ أَكْبَرُ", target = 34),
        TasbihItemEntity(phraseAr = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ", target = 100),
        TasbihItemEntity(phraseAr = "أَسْتَغْفِرُ اللَّهَ العَظِيمَ وَأَتُوبُ إِلَيْهِ", target = 100),
        TasbihItemEntity(phraseAr = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ العَظِيمِ", target = 100),
        TasbihItemEntity(phraseAr = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", target = 100)
    )

    val defaultAdhkar: List<AdhkarItemEntity> = listOf(
        // Morning
        AdhkarItemEntity(
            categoryKey = CAT_MORNING, categoryTitleAr = "أذكار الصباح",
            titleAr = "سيد الاستغفار",
            textAr = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ.",
            sourceAr = "صحيح البخاري (6306)", gradeAr = "صحيح",
            virtueAr = "من قالها من النهار موقناً بها فمات من يومه قبل أن يمسي فهو من أهل الجنة.",
            targetCount = 1, sortOrder = 1
        ),
        AdhkarItemEntity(
            categoryKey = CAT_MORNING, categoryTitleAr = "أذكار الصباح",
            titleAr = "ذكر الإصباح",
            textAr = "أَصْبَحْنَا وَأَصْبَحَ المُلْكُ لِلَّهِ، وَالحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ المُلْكُ وَلَهُ الحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            sourceAr = "صحيح مسلم (2723)", gradeAr = "صحيح",
            virtueAr = "تجديد التوحيد والتفويض لله تعالى مطلع كل يوم.",
            targetCount = 1, sortOrder = 2
        ),
        AdhkarItemEntity(
            categoryKey = CAT_MORNING, categoryTitleAr = "أذكار الصباح",
            titleAr = "دعاء العافية والحفظ",
            textAr = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ العَلِيمُ.",
            sourceAr = "سنن أبي داود والترمذي", gradeAr = "صحيح",
            virtueAr = "من قالها ثلاثاً حين يصبح لم تصبه فجأة بلاء حتى يمسي.",
            targetCount = 3, sortOrder = 3
        ),
        AdhkarItemEntity(
            categoryKey = CAT_MORNING, categoryTitleAr = "أذكار الصباح",
            titleAr = "الرضا بالله رباً",
            textAr = "رَضِيتُ بِاللَّهِ رَبَّاً، وَبِالإِسْلَامِ دِينَاً، وَبِمُحَمَّدٍ ﷺ نَبِيَّاً.",
            sourceAr = "مسند أحمد وأبو داود", gradeAr = "حسن صحيح",
            virtueAr = "كان حقاً على الله أن يرضيه يوم القيامة.",
            targetCount = 3, sortOrder = 4
        ),
        AdhkarItemEntity(
            categoryKey = CAT_MORNING, categoryTitleAr = "أذكار الصباح",
            titleAr = "التسبيح والتحميد",
            textAr = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ.",
            sourceAr = "صحيح مسلم (2692)", gradeAr = "صحيح",
            virtueAr = "من قالها مائة مرة حين يصبح وحين يمسي لم يأتِ أحد يوم القيامة بأفضل مما جاء به إلا من قال مثل ذلك أو زاد.",
            targetCount = 100, sortOrder = 5
        ),
        // Evening
        AdhkarItemEntity(
            categoryKey = CAT_EVENING, categoryTitleAr = "أذكار المساء",
            titleAr = "ذكر الإمساء",
            textAr = "أَمْسَيْنَا وَأَمْسَى المُلْكُ لِلَّهِ، وَالحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ المُلْكُ وَلَهُ الحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            sourceAr = "صحيح مسلم (2723)", gradeAr = "صحيح",
            virtueAr = "استقبال المساء بالتوحيد وسؤال خير الليلة والاستعاذة من شرها.",
            targetCount = 1, sortOrder = 10
        ),
        AdhkarItemEntity(
            categoryKey = CAT_EVENING, categoryTitleAr = "أذكار المساء",
            titleAr = "الاستعاذة بكلمات الله التامات",
            textAr = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.",
            sourceAr = "صحيح مسلم (2709)", gradeAr = "صحيح",
            virtueAr = "حفظ ووقاية من الهوام والشرور في المساء.",
            targetCount = 3, sortOrder = 11
        ),
        AdhkarItemEntity(
            categoryKey = CAT_EVENING, categoryTitleAr = "أذكار المساء",
            titleAr = "تفويض الأمر",
            textAr = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ، أَصْلِحْ لِي شَأْنِي كُلَّهُ وَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ.",
            sourceAr = "المستدرك وصحيح الترغيب", gradeAr = "حسن",
            virtueAr = "طلب التوفيق وصلاح الشأن كله برحمة الله.",
            targetCount = 1, sortOrder = 12
        ),
        AdhkarItemEntity(
            categoryKey = CAT_EVENING, categoryTitleAr = "أذكار المساء",
            titleAr = "حفظ المساء",
            textAr = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ العَلِيمُ.",
            sourceAr = "سنن أبي داود والترمذي", gradeAr = "صحيح",
            virtueAr = "لم تصبه فجأة بلاء حتى يصبح بإذن الله.",
            targetCount = 3, sortOrder = 13
        ),
        // After Prayer (hidden automatically in Haid & Nifas mode)
        AdhkarItemEntity(
            categoryKey = CAT_AFTER_PRAYER, categoryTitleAr = "أذكار دبر الصلوات",
            titleAr = "الاستغفار والسلام",
            textAr = "أَسْتَغْفِرُ اللَّهَ (ثلاثاً)، اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الجَلَالِ وَالإِكْرَامِ.",
            sourceAr = "صحيح مسلم (591)", gradeAr = "صحيح",
            virtueAr = "أول ما كان النبي ﷺ يفتتح به الذكر عقب التسليم من الفريضة.",
            targetCount = 1, sortOrder = 20
        ),
        AdhkarItemEntity(
            categoryKey = CAT_AFTER_PRAYER, categoryTitleAr = "أذكار دبر الصلوات",
            titleAr = "دعاء الإعانة على الذكر",
            textAr = "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ.",
            sourceAr = "سنن أبي داود والنسائي", gradeAr = "صحيح",
            virtueAr = "وصية النبي ﷺ لمعاذ بن جبل رضي الله عنه دبر كل صلاة.",
            targetCount = 1, sortOrder = 21
        ),
        AdhkarItemEntity(
            categoryKey = CAT_AFTER_PRAYER, categoryTitleAr = "أذكار دبر الصلوات",
            titleAr = "التسبيح والتحميد والتكبير",
            textAr = "سُبْحَانَ اللَّهِ، وَالحَمْدُ لِلَّهِ، وَاللَّهُ أَكْبَرُ (٣٣ لكلٍّ منها)، ثُمَّ تَمَامُ المِائَةِ: لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ المُلْكُ وَلَهُ الحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            sourceAr = "صحيح مسلم (597)", gradeAr = "صحيح",
            virtueAr = "غُفرت خطاياه وإن كانت مثل زبد البحر.",
            targetCount = 33, sortOrder = 22
        ),
        // Sleep & Waking
        AdhkarItemEntity(
            categoryKey = CAT_SLEEP, categoryTitleAr = "أذكار النوم والاستيقاظ",
            titleAr = "دعاء النوم",
            textAr = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا.",
            sourceAr = "صحيح البخاري (6324)", gradeAr = "صحيح",
            virtueAr = "كان النبي ﷺ إذا أخذ مضجعه قال هذا الذكر المبارك.",
            targetCount = 1, sortOrder = 30
        ),
        AdhkarItemEntity(
            categoryKey = CAT_SLEEP, categoryTitleAr = "أذكار النوم والاستيقاظ",
            titleAr = "التسبيح عند المنام",
            textAr = "سُبْحَانَ اللَّهِ (٣٣)، وَالحَمْدُ لِلَّهِ (٣٣)، وَاللَّهُ أَكْبَرُ (٣٤).",
            sourceAr = "متفق عليه", gradeAr = "صحيح",
            virtueAr = "خير من خادم وسبب للنشاط والبركة في اليوم التالي.",
            targetCount = 33, sortOrder = 31
        ),
        AdhkarItemEntity(
            categoryKey = CAT_SLEEP, categoryTitleAr = "أذكار النوم والاستيقاظ",
            titleAr = "دعاء الاستيقاظ",
            textAr = "الحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ.",
            sourceAr = "صحيح البخاري (6312)", gradeAr = "صحيح",
            virtueAr = "شكر الله على نعمة الحياة المتجددة وتذكّر البعث.",
            targetCount = 1, sortOrder = 32
        ),
        // Wudu & Mosque
        AdhkarItemEntity(
            categoryKey = CAT_WUDU_MOSQUE, categoryTitleAr = "الوضوء والمسجد",
            titleAr = "الذكر بعد الفراغ من الوضوء",
            textAr = "أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ، اللَّهُمَّ اجْعَلْنِي مِنَ التَّوَّابِينَ وَاجْعَلْنِي مِنَ المُتَطَهِّرِينَ.",
            sourceAr = "صحيح مسلم والترمذي", gradeAr = "صحيح",
            virtueAr = "فُتحت له أبواب الجنة الثمانية يدخل من أيها شاء.",
            targetCount = 1, sortOrder = 40
        ),
        AdhkarItemEntity(
            categoryKey = CAT_WUDU_MOSQUE, categoryTitleAr = "الوضوء والمسجد",
            titleAr = "دخول المسجد والخروج منه",
            textAr = "عند الدخول: اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ. وعند الخروج: اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ.",
            sourceAr = "صحيح مسلم (713)", gradeAr = "صحيح",
            virtueAr = "سنّة نبوية مباركة عند إتيان بيوت الله والانصراف منها.",
            targetCount = 1, sortOrder = 41
        ),
        // Food & Travel
        AdhkarItemEntity(
            categoryKey = CAT_FOOD_TRAVEL, categoryTitleAr = "الطعام والسفر والمناسبات",
            titleAr = "الحمد بعد الطعام",
            textAr = "الحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنِي هَذَا وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ.",
            sourceAr = "سنن أبي داود والترمذي", gradeAr = "حسن",
            virtueAr = "غُفر له ما تقدم من ذنبه.",
            targetCount = 1, sortOrder = 50
        ),
        AdhkarItemEntity(
            categoryKey = CAT_FOOD_TRAVEL, categoryTitleAr = "الطعام والسفر والمناسبات",
            titleAr = "دعاء السفر",
            textAr = "اللَّهُ أَكْبَرُ (ثلاثاً)، سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ، اللَّهُمَّ إِنَّا نَسْأَلُكَ فِي سَفَرِنَا هَذَا البِرَّ وَالتَّقْوَى وَمِنَ العَمَلِ مَا تَرْضَى.",
            sourceAr = "صحيح مسلم (1342)", gradeAr = "صحيح",
            virtueAr = "دعاء الحفظ والبركة وتيسير السفر وحفظ الأهل والمال.",
            targetCount = 1, sortOrder = 51
        ),
        // Salawat
        AdhkarItemEntity(
            categoryKey = CAT_SALAWAT, categoryTitleAr = "صيغ الصلاة على النبي ﷺ",
            titleAr = "الصلاة الإبراهيمية",
            textAr = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ، اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ.",
            sourceAr = "متفق عليه", gradeAr = "صحيح",
            virtueAr = "أكمل صيغ الصلاة على النبي ﷺ، ومن صلى عليه واحدة صلى الله عليه بها عشراً.",
            targetCount = 10, sortOrder = 60
        )
    )

    val sanctuaryCategories: List<SanctuaryCategory> = listOf(
        SanctuaryCategory(
            id = "worry", emotionTitleAr = "الهمّ والحزن",
            comfortLineAr = "كل ضيقٍ يعقبه فرج، وفي مناجاة الله انشراح الصدر.",
            items = listOf(
                SanctuaryItem(
                    "دعاء تفريج الهمّ والحزن",
                    "اللَّهُمَّ إِنِّي عَبْدُكَ، ابْنُ عَبْدِكَ، ابْنُ أَمَتِكَ، نَاصِيَتِي بِيَدِكَ، مَاضٍ فِيَّ حُكْمُكَ، عَدْلٌ فِيَّ قَضَاؤُكَ، أَسْأَلُكَ بِكُلِّ اسْمٍ هُوَ لَكَ... أَنْ تَجْعَلَ القُرْآنَ رَبِيعَ قَلْبِي وَنُورَ صَدْرِي وَجَلَاءَ حُزْنِي وَذَهَابَ هَمِّي.",
                    "مسند أحمد (3712)", "صحيح",
                    "أذهب الله همّه وحزنه وأبدله مكانه فرحاً."
                ),
                SanctuaryItem(
                    "الاستعاذة من الهم والعجز",
                    "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الهَمِّ وَالحَزَنِ، وَالعَجْزِ وَالكَسَلِ، وَالبُخْلِ وَالجُبْنِ، وَضَلَعِ الدَّيْنِ وَغَلَبَةِ الرِّجَالِ.",
                    "صحيح البخاري (6369)", "صحيح",
                    "كان النبي ﷺ يكثر من هذا الدعاء الجامع."
                )
            )
        ),
        SanctuaryCategory(
            id = "distress", emotionTitleAr = "الكرب الشديد",
            comfortLineAr = "توحيد الله في الشدة أعظم مفاتيح الفرج.",
            items = listOf(
                SanctuaryItem(
                    "دعاء الكرب العظيم",
                    "لَا إِلَهَ إِلَّا اللَّهُ العَظِيمُ الحَلِيمُ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ العَرْشِ العَظِيمِ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ السَّمَاوَاتِ وَرَبُّ الأَرْضِ وَرَبُّ العَرْشِ الكَرِيمِ.",
                    "متفق عليه", "صحيح",
                    "كان النبي ﷺ يقوله عند الكرب."
                ),
                SanctuaryItem(
                    "دعوة ذي النون",
                    "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ.",
                    "سنن الترمذي (3505)", "صحيح",
                    "ما دعا بها مسلم في شيء قط إلا استجاب الله له."
                )
            )
        ),
        SanctuaryCategory(
            id = "anxiety", emotionTitleAr = "الخوف والقلق",
            comfortLineAr = "ألا بذكر الله تطمئن القلوب.",
            items = listOf(
                SanctuaryItem(
                    "تفويض الأمر والسكينة",
                    "حَسْبُنَا اللَّهُ وَنِعْمَ الوَكِيلُ.",
                    "صحيح البخاري (4563)", "صحيح",
                    "قالها إبراهيم عليه السلام ومحمد ﷺ في مواطن الشدة فكفاهما الله."
                ),
                SanctuaryItem(
                    "دعاء طمأنينة القلب",
                    "اللَّهُمَّ رَحْمَتَكَ أَرْجُو فَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ، وَأَصْلِحْ لِي شَأْنِي كُلَّهُ، لَا إِلَهَ إِلَّا أَنْتَ.",
                    "سنن أبي داود (5090)", "حسن",
                    "يزيل القلق ويعيد السكينة بالتوكل الصادق."
                )
            )
        ),
        SanctuaryCategory(
            id = "repentance", emotionTitleAr = "التوبة والندم",
            comfortLineAr = "باب الله مفتوح لا يُغلق، ورحمته وسعت كل شيء.",
            items = listOf(
                SanctuaryItem(
                    "دعاء المغفرة والرحمة",
                    "اللَّهُمَّ إِنِّي ظَلَمْتُ نَفْسِي ظُلْماً كَثِيراً وَلَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ، فَاغْفِرْ لِي مَغْفِرَةً مِنْ عِنْدِكَ وَارْحَمْنِي إِنَّكَ أَنْتَ الغَفُورُ الرَّحِيمُ.",
                    "متفق عليه", "صحيح",
                    "دعاء علّمه النبي ﷺ لأبي بكر الصديق رضي الله عنه."
                )
            )
        ),
        SanctuaryCategory(
            id = "illness", emotionTitleAr = "المرض والألم",
            comfortLineAr = "ما يصيب المسلم من تعب إلا كفّر الله به من خطاياه.",
            items = listOf(
                SanctuaryItem(
                    "دعاء الشفاء",
                    "اللَّهُمَّ رَبَّ النَّاسِ أَذْهِبِ البَاسَ، اشْفِهِ وَأَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَماً.",
                    "صحيح البخاري (5743)", "صحيح",
                    "دعاء نبوي جامع يُجمع فيه بين الرقية والأخذ بأسباب التداوي الطبي."
                )
            )
        ),
        SanctuaryCategory(
            id = "rizq", emotionTitleAr = "ضيق الرزق والدَّين",
            comfortLineAr = "رزقك مكتوب محفوظ، فاسأل الله من واسع فضله.",
            items = listOf(
                SanctuaryItem(
                    "دعاء كفاية الحلال",
                    "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ.",
                    "سنن الترمذي (3563)", "حسن",
                    "لو كان عليك مثل جبل صبير ديناً أداه الله عنك."
                )
            )
        ),
        SanctuaryCategory(
            id = "gratitude", emotionTitleAr = "الشكر والامتنان",
            comfortLineAr = "لئن شكرتم لأزيدنّكم.",
            items = listOf(
                SanctuaryItem(
                    "حمد النعم كلها",
                    "اللَّهُمَّ مَا أَصْبَحَ بِي مِنْ نِعْمَةٍ أَوْ بِأَحَدٍ مِنْ خَلْقِكَ فَمِنْكَ وَحْدَكَ لَا شَرِيكَ لَكَ، فَلَكَ الحَمْدُ وَلَكَ الشُّكْرُ.",
                    "سنن أبي داود (5073)", "حسن",
                    "أدّى شكر يومه وليلته بإذن الله."
                )
            )
        )
    )

    val ruqyahItems: List<SanctuaryItem> = listOf(
        SanctuaryItem(
            titleAr = "الآيات الثابتة في الرقية (الفاتحة وآية الكرسي وخواتيم البقرة)",
            textAr = "يُفتتح بقراءة سورة الفاتحة (أم الكتاب والرقية)، ثم آية الكرسي (البقرة: ٢٥٥)، ثم الآيتين الأخيرتين من سورة البقرة (٢٨٥–٢٨٦)، فهي كافية وحافظة بإذن الله. (يمكنك قراءتها كاملة من تبويب القرآن بالرسم العثماني المدقق).",
            sourceAr = "متفق عليه", gradeAr = "ثابت صحيح",
            benefitAr = "ثبتت الرقية بالفاتحة في الصحيحين، وثبت حفظ آية الكرسي وخواتيم البقرة.",
            recommendedCount = 1
        ),
        SanctuaryItem(
            titleAr = "المعوّذات ثلاثاً مع النفث والمسح",
            textAr = "قراءة سورة الإخلاص وسورة الفلق وسورة الناس ثلاث مرات، مع جمع الكفين والنفث فيهما برفق ومسح ما استطاع من الجسد بدءاً بالرأس والوجه وما أقبل منه.",
            sourceAr = "صحيح البخاري (5017)", gradeAr = "صحيح",
            benefitAr = "هدي النبي ﷺ عند النوم وعند الشكوى والمرض.",
            recommendedCount = 3
        ),
        SanctuaryItem(
            titleAr = "آيات إبطال السحر (تنبيه أمانة النقل)",
            textAr = "مما يقرؤه أهل العلم في الرقية: آيات سورة الأعراف (١١٧–١٢٢)، ويونس (٨١–٨٢)، وطه (٦٩) — مع التنبيه بأمانة علمية أنها من اجتهاد أهل العلم في الرقية بالقرآن الكريم كله شفاء، وليست مخصصة بنص نبوي مستقل.",
            sourceAr = "القرآن الكريم • اجتهاد أهل العلم", gradeAr = "بيان أمانة نقل",
            benefitAr = "القرآن كله شفاء ورحمة للمؤمنين.",
            recommendedCount = 1
        ),
        SanctuaryItem(
            titleAr = "رقية جبريل عليه السلام",
            textAr = "بِاسْمِ اللَّهِ أَرْقِيكَ، مِنْ كُلِّ شَيْءٍ يُؤْذِيكَ، مِنْ شَرِّ كُلِّ نَفْسٍ أَوْ عَيْنِ حَاسِدٍ، اللَّهُ يَشْفِيكَ، بِاسْمِ اللَّهِ أَرْقِيكَ.",
            sourceAr = "صحيح مسلم (2186)", gradeAr = "صحيح",
            benefitAr = "رقى بها جبريل عليه السلام النبي ﷺ عندما اشتكى.",
            recommendedCount = 3
        ),
        SanctuaryItem(
            titleAr = "وضع اليد على موضع الألم",
            textAr = "ضع يدك على الذي تألَّم من جسدك وقل: «بِسْمِ اللَّهِ» (ثلاثاً)، ثم قل (سبع مرات): «أَعُوذُ بِاللَّهِ وَقُدْرَتِهِ مِنْ شَرِّ مَا أَجِدُ وَأُحَاذِرُ».",
            sourceAr = "صحيح مسلم (2202)", gradeAr = "صحيح",
            benefitAr = "وصفة نبوية مباشرة عند الشعور بألم جسدي، مع الأخذ بأسباب التداوي الطبي المباح.",
            recommendedCount = 7
        ),
        SanctuaryItem(
            titleAr = "دعاء عيادة المريض (سبعاً)",
            textAr = "أَسْأَلُ اللَّهَ العَظِيمَ رَبَّ العَرْشِ العَظِيمِ أَنْ يَشْفِيَكَ.",
            sourceAr = "سنن أبي داود والترمذي", gradeAr = "صحيح",
            benefitAr = "من عاد مريضاً لم يحضر أجله فقالها سبع مرات عافاه الله من ذلك المرض.",
            recommendedCount = 7
        )
    )

    val dailyWisdomVerses: List<DailyWisdomItem> = listOf(
        DailyWisdomItem(
            "آية وفائدة",
            "﴿فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا﴾",
            "سورة الشرح: ٥–٦",
            "التكرار يؤكد أن العسر الواحد محفوف بيسرين عظيمين من الله، فلا ييأس مؤمن أبداً."
        ),
        DailyWisdomItem(
            "آية وفائدة",
            "﴿أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ﴾",
            "سورة الرعد: ٢٨",
            "السكينة الحقيقية ليست في كثرة الأسباب، بل في صلة القلب بخالقه بالذكر والتلاوة."
        ),
        DailyWisdomItem(
            "آية وفائدة",
            "﴿وَمَن يَتَّقِ اللَّهَ يَجْعَل لَّهُ مَخْرَجًا ۝ وَيَرْزُقْهُ مِنْ حَيْثُ لَا يَحْتَسِبُ﴾",
            "سورة الطلاق: ٢–٣",
            "التقوى مفتاح كل مغلاق، والرزق يأتيك من طرق لم تخطر ببالك حين تحفظ حدود الله."
        ),
        DailyWisdomItem(
            "آية وفائدة",
            "﴿وَقُولُوا لِلنَّاسِ حُسْنًا﴾",
            "سورة البقرة: ٨٣",
            "الكلمة الطيبة صدقة جارية تفتح القلوب وتُصلح البيوت وتُكتب لك بها الحسنات."
        )
    )

    val dailyWisdomHadiths: List<DailyWisdomItem> = listOf(
        DailyWisdomItem(
            "حديث اليوم الصحيح",
            "«مَنْ صَلَّى عَلَيَّ صَلَاةً صَلَّى اللَّهُ عَلَيْهِ بِهَا عَشْراً»",
            "صحيح مسلم (408)",
            "أيسر العبادات وأعظمها بركة: عشر صلوات ورحمات من الله مقابل كل صلاة واحدة على نبيه ﷺ."
        ),
        DailyWisdomItem(
            "حديث اليوم الصحيح",
            "«أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ»",
            "متفق عليه",
            "الاستمرار على ورد قليل يومياً أحب وأثبت أثراً في القلب من عمل كثير ينقطع."
        ),
        DailyWisdomItem(
            "حديث اليوم الصحيح",
            "«كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي المِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ العَظِيمِ»",
            "متفق عليه",
            "اغتنم لحظات الانتظار بهذه الكلمات اليسيرة لتثقيل ميزانك."
        ),
        DailyWisdomItem(
            "حديث اليوم الصحيح",
            "«يَسِّرُوا وَلَا تُعَسِّرُوا، وَبَشِّرُوا وَلَا تُنَفِّرُوا»",
            "متفق عليه",
            "منهج الإسلام في التربية والدعوة يقوم على التيسير وبث الأمل والسكينة."
        )
    )
}
