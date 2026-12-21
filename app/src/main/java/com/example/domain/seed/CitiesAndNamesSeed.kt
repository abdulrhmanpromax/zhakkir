package com.example.domain.seed

import com.example.domain.model.AllahNameItem
import com.example.domain.model.CountryCatalogItem
import com.example.domain.model.OfflineCity
import com.example.domain.model.PrayerCalcMethod

object CitiesAndNamesSeed {

    val countries: List<CountryCatalogItem> = listOf(
        CountryCatalogItem(
            code = "SA",
            nameAr = "المملكة العربية السعودية",
            nameEn = "Saudi Arabia",
            flagEmoji = "🇸🇦",
            defaultMethod = PrayerCalcMethod.UMM_AL_QURA,
            cities = listOf(
                OfflineCity("makkah", "مكة المكرمة", "السعودية", 21.4225, 39.8262, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("madinah", "المدينة المنورة", "السعودية", 24.4672, 39.6111, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("riyadh", "الرياض", "السعودية", 24.7136, 46.6753, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("jeddah", "جدة", "السعودية", 21.5433, 39.1728, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("dammam", "الدمام", "السعودية", 26.4207, 50.0888, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("khobar", "الخبر", "السعودية", 26.2172, 50.1971, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("taif", "الطائف", "السعودية", 21.2703, 40.4158, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("abha", "أبها", "السعودية", 18.2164, 42.5053, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("buraidah", "بريدة", "السعودية", 26.3260, 43.9750, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("tabuk", "تبوك", "السعودية", 28.3838, 36.5550, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("hail", "حائل", "السعودية", 27.5114, 41.7208, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("jazan", "جازان", "السعودية", 16.8892, 42.5511, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("najran", "نجران", "السعودية", 17.4924, 44.1277, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("yanbu", "ينبع", "السعودية", 24.0895, 38.0618, PrayerCalcMethod.UMM_AL_QURA)
            )
        ),
        CountryCatalogItem(
            code = "YE",
            nameAr = "اليمن",
            nameEn = "Yemen",
            flagEmoji = "🇾🇪",
            defaultMethod = PrayerCalcMethod.UMM_AL_QURA,
            cities = listOf(
                OfflineCity("sanaa", "صنعاء", "اليمن", 15.3694, 44.1910, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("aden", "عدن", "اليمن", 12.7855, 45.0187, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("taiz", "تعز", "اليمن", 13.5795, 44.0209, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("mukalla", "المكلا", "اليمن", 14.5425, 49.1242, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("ibb", "إب", "اليمن", 13.9667, 44.1833, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("hodeidah", "الحديدة", "اليمن", 14.7978, 42.9545, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("marib", "مأرب", "اليمن", 15.4625, 45.3258, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("seiyun", "سيئون", "اليمن", 15.9431, 48.7872, PrayerCalcMethod.UMM_AL_QURA)
            )
        ),
        CountryCatalogItem(
            code = "EG",
            nameAr = "مصر",
            nameEn = "Egypt",
            flagEmoji = "🇪🇬",
            defaultMethod = PrayerCalcMethod.EGYPTIAN,
            cities = listOf(
                OfflineCity("cairo", "القاهرة", "مصر", 30.0444, 31.2357, PrayerCalcMethod.EGYPTIAN),
                OfflineCity("alexandria", "الإسكندرية", "مصر", 31.2001, 29.9187, PrayerCalcMethod.EGYPTIAN),
                OfflineCity("giza", "الجيزة", "مصر", 30.0131, 31.2089, PrayerCalcMethod.EGYPTIAN),
                OfflineCity("mansoura", "المنصورة", "مصر", 31.0409, 31.3785, PrayerCalcMethod.EGYPTIAN),
                OfflineCity("tanta", "طنطا", "مصر", 30.7865, 31.0004, PrayerCalcMethod.EGYPTIAN),
                OfflineCity("asyut", "أسيوط", "مصر", 27.1809, 31.1837, PrayerCalcMethod.EGYPTIAN),
                OfflineCity("aswan", "أسوان", "مصر", 24.0889, 32.8998, PrayerCalcMethod.EGYPTIAN),
                OfflineCity("luxor", "الأقصر", "مصر", 25.6872, 32.6396, PrayerCalcMethod.EGYPTIAN),
                OfflineCity("portsaid", "بورسعيد", "مصر", 31.2653, 32.3019, PrayerCalcMethod.EGYPTIAN)
            )
        ),
        CountryCatalogItem(
            code = "AE",
            nameAr = "الإمارات العربية المتحدة",
            nameEn = "United Arab Emirates",
            flagEmoji = "🇦🇪",
            defaultMethod = PrayerCalcMethod.DUBAI,
            cities = listOf(
                OfflineCity("dubai", "دبي", "الإمارات", 25.2048, 55.2708, PrayerCalcMethod.DUBAI),
                OfflineCity("abudhabi", "أبوظبي", "الإمارات", 24.4539, 54.3773, PrayerCalcMethod.DUBAI),
                OfflineCity("sharjah", "الشارقة", "الإمارات", 25.3463, 55.4209, PrayerCalcMethod.DUBAI),
                OfflineCity("alain", "العين", "الإمارات", 24.1302, 55.8023, PrayerCalcMethod.DUBAI),
                OfflineCity("ajman", "عجمان", "الإمارات", 25.4052, 55.5136, PrayerCalcMethod.DUBAI),
                OfflineCity("rasalkhaimah", "رأس الخيمة", "الإمارات", 25.7895, 55.9432, PrayerCalcMethod.DUBAI),
                OfflineCity("fujairah", "الفجيرة", "الإمارات", 25.1288, 56.3265, PrayerCalcMethod.DUBAI)
            )
        ),
        CountryCatalogItem(
            code = "KW",
            nameAr = "الكويت",
            nameEn = "Kuwait",
            flagEmoji = "🇰🇼",
            defaultMethod = PrayerCalcMethod.KUWAIT,
            cities = listOf(
                OfflineCity("kuwait", "مدينة الكويت", "الكويت", 29.3759, 47.9774, PrayerCalcMethod.KUWAIT),
                OfflineCity("hawalli", "حولي", "الكويت", 29.3328, 48.0286, PrayerCalcMethod.KUWAIT),
                OfflineCity("farwaniya", "الفروانية", "الكويت", 29.2775, 47.9586, PrayerCalcMethod.KUWAIT),
                OfflineCity("jahra", "الجهراء", "الكويت", 29.3375, 47.6581, PrayerCalcMethod.KUWAIT),
                OfflineCity("ahmadi", "الأحمدي", "الكويت", 29.0769, 48.0839, PrayerCalcMethod.KUWAIT)
            )
        ),
        CountryCatalogItem(
            code = "QA",
            nameAr = "قطر",
            nameEn = "Qatar",
            flagEmoji = "🇶🇦",
            defaultMethod = PrayerCalcMethod.QATAR,
            cities = listOf(
                OfflineCity("doha", "الدوحة", "قطر", 25.2854, 51.5310, PrayerCalcMethod.QATAR),
                OfflineCity("alrayyan", "الريان", "قطر", 25.2919, 51.4244, PrayerCalcMethod.QATAR),
                OfflineCity("alwakrah", "الوكرة", "قطر", 25.1715, 51.6034, PrayerCalcMethod.QATAR),
                OfflineCity("alkhor", "الخور", "قطر", 25.6804, 51.4969, PrayerCalcMethod.QATAR)
            )
        ),
        CountryCatalogItem(
            code = "BH",
            nameAr = "البحرين",
            nameEn = "Bahrain",
            flagEmoji = "🇧🇭",
            defaultMethod = PrayerCalcMethod.UMM_AL_QURA,
            cities = listOf(
                OfflineCity("manama", "المنامة", "البحرين", 26.2285, 50.5860, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("muharraq", "المحرق", "البحرين", 26.2572, 50.6119, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("riffa", "الرفاع", "البحرين", 26.1300, 50.5550, PrayerCalcMethod.UMM_AL_QURA)
            )
        ),
        CountryCatalogItem(
            code = "OM",
            nameAr = "سلطنة عُمان",
            nameEn = "Oman",
            flagEmoji = "🇴🇲",
            defaultMethod = PrayerCalcMethod.UMM_AL_QURA,
            cities = listOf(
                OfflineCity("muscat", "مسقط", "عُمان", 23.5880, 58.3829, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("salalah", "صلالة", "عُمان", 17.0151, 54.0924, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("sohar", "صحار", "عُمان", 24.3461, 56.7075, PrayerCalcMethod.UMM_AL_QURA),
                OfflineCity("nizwa", "نزوى", "عُمان", 22.9333, 57.5333, PrayerCalcMethod.UMM_AL_QURA)
            )
        ),
        CountryCatalogItem(
            code = "JO",
            nameAr = "الأردن",
            nameEn = "Jordan",
            flagEmoji = "🇯🇴",
            defaultMethod = PrayerCalcMethod.MWL,
            cities = listOf(
                OfflineCity("amman", "عمّان", "الأردن", 31.9454, 35.9284, PrayerCalcMethod.MWL),
                OfflineCity("irbid", "إربد", "الأردن", 32.5568, 35.8469, PrayerCalcMethod.MWL),
                OfflineCity("zarqa", "الزرقاء", "الأردن", 32.0608, 36.0942, PrayerCalcMethod.MWL),
                OfflineCity("aqaba", "العقبة", "الأردن", 29.5321, 35.0063, PrayerCalcMethod.MWL)
            )
        ),
        CountryCatalogItem(
            code = "PS",
            nameAr = "فلسطين",
            nameEn = "Palestine",
            flagEmoji = "🇵🇸",
            defaultMethod = PrayerCalcMethod.MWL,
            cities = listOf(
                OfflineCity("jerusalem", "القدس", "فلسطين", 31.7683, 35.2137, PrayerCalcMethod.MWL),
                OfflineCity("gaza", "غزة", "فلسطين", 31.5017, 34.4668, PrayerCalcMethod.MWL),
                OfflineCity("hebron", "الخليل", "فلسطين", 31.5326, 35.0998, PrayerCalcMethod.MWL),
                OfflineCity("nablus", "نابلس", "فلسطين", 32.2211, 35.2544, PrayerCalcMethod.MWL),
                OfflineCity("ramallah", "رام الله", "فلسطين", 31.9038, 35.2034, PrayerCalcMethod.MWL)
            )
        ),
        CountryCatalogItem(
            code = "SY",
            nameAr = "سوريا",
            nameEn = "Syria",
            flagEmoji = "🇸🇾",
            defaultMethod = PrayerCalcMethod.MWL,
            cities = listOf(
                OfflineCity("damascus", "دمشق", "سوريا", 33.5138, 36.2765, PrayerCalcMethod.MWL),
                OfflineCity("aleppo", "حلب", "سوريا", 36.2021, 37.1343, PrayerCalcMethod.MWL),
                OfflineCity("homs", "حمص", "سوريا", 34.7324, 36.7137, PrayerCalcMethod.MWL),
                OfflineCity("latakia", "اللاذقية", "سوريا", 35.5317, 35.7918, PrayerCalcMethod.MWL)
            )
        ),
        CountryCatalogItem(
            code = "IQ",
            nameAr = "العراق",
            nameEn = "Iraq",
            flagEmoji = "🇮🇶",
            defaultMethod = PrayerCalcMethod.MWL,
            cities = listOf(
                OfflineCity("baghdad", "بغداد", "العراق", 33.3152, 44.3661, PrayerCalcMethod.MWL),
                OfflineCity("basra", "البصرة", "العراق", 30.5081, 47.7835, PrayerCalcMethod.MWL),
                OfflineCity("mosul", "الموصل", "العراق", 36.3489, 43.1577, PrayerCalcMethod.MWL),
                OfflineCity("erbil", "أربيل", "العراق", 36.1901, 44.0091, PrayerCalcMethod.MWL),
                OfflineCity("kirkuk", "كركوك", "العراق", 35.4681, 44.3922, PrayerCalcMethod.MWL)
            )
        ),
        CountryCatalogItem(
            code = "LB",
            nameAr = "لبنان",
            nameEn = "Lebanon",
            flagEmoji = "🇱🇧",
            defaultMethod = PrayerCalcMethod.MWL,
            cities = listOf(
                OfflineCity("beirut", "بيروت", "لبنان", 33.8938, 35.5018, PrayerCalcMethod.MWL),
                OfflineCity("tripoli_lb", "طرابلس", "لبنان", 34.4367, 35.8497, PrayerCalcMethod.MWL),
                OfflineCity("sidon", "صيدا", "لبنان", 33.5571, 35.3729, PrayerCalcMethod.MWL)
            )
        ),
        CountryCatalogItem(
            code = "MA",
            nameAr = "المغرب",
            nameEn = "Morocco",
            flagEmoji = "🇲🇦",
            defaultMethod = PrayerCalcMethod.MWL,
            cities = listOf(
                OfflineCity("rabat", "الرباط", "المغرب", 34.0209, -6.8416, PrayerCalcMethod.MWL),
                OfflineCity("casablanca", "الدار البيضاء", "المغرب", 33.5731, -7.5898, PrayerCalcMethod.MWL),
                OfflineCity("marrakesh", "مراكش", "المغرب", 31.6295, -7.9811, PrayerCalcMethod.MWL),
                OfflineCity("fes", "فاس", "المغرب", 34.0181, -5.0078, PrayerCalcMethod.MWL),
                OfflineCity("tangier", "طنجة", "المغرب", 35.7595, -5.8340, PrayerCalcMethod.MWL)
            )
        ),
        CountryCatalogItem(
            code = "DZ",
            nameAr = "الجزائر",
            nameEn = "Algeria",
            flagEmoji = "🇩🇿",
            defaultMethod = PrayerCalcMethod.MWL,
            cities = listOf(
                OfflineCity("algiers", "الجزائر العاصمة", "الجزائر", 36.7538, 3.0588, PrayerCalcMethod.MWL),
                OfflineCity("oran", "وهران", "الجزائر", 35.6971, -0.6308, PrayerCalcMethod.MWL),
                OfflineCity("constantine", "قسنطينة", "الجزائر", 36.3650, 6.6147, PrayerCalcMethod.MWL),
                OfflineCity("annaba", "عنابة", "الجزائر", 36.9000, 7.7667, PrayerCalcMethod.MWL)
            )
        ),
        CountryCatalogItem(
            code = "TN",
            nameAr = "تونس",
            nameEn = "Tunisia",
            flagEmoji = "🇹🇳",
            defaultMethod = PrayerCalcMethod.MWL,
            cities = listOf(
                OfflineCity("tunis", "تونس العاصمة", "تونس", 36.8065, 10.1815, PrayerCalcMethod.MWL),
                OfflineCity("sfax", "صفاقس", "تونس", 34.7406, 10.7603, PrayerCalcMethod.MWL),
                OfflineCity("sousse", "سوسة", "تونس", 35.8256, 10.6084, PrayerCalcMethod.MWL),
                OfflineCity("kairouan", "القيروان", "تونس", 35.6781, 10.0963, PrayerCalcMethod.MWL)
            )
        ),
        CountryCatalogItem(
            code = "LY",
            nameAr = "ليبيا",
            nameEn = "Libya",
            flagEmoji = "🇱🇾",
            defaultMethod = PrayerCalcMethod.MWL,
            cities = listOf(
                OfflineCity("tripoli", "طرابلس", "ليبيا", 32.8872, 13.1913, PrayerCalcMethod.MWL),
                OfflineCity("benghazi", "بنغازي", "ليبيا", 32.1194, 20.0868, PrayerCalcMethod.MWL),
                OfflineCity("misrata", "مصراتة", "ليبيا", 32.3754, 15.0925, PrayerCalcMethod.MWL)
            )
        ),
        CountryCatalogItem(
            code = "SD",
            nameAr = "السودان",
            nameEn = "Sudan",
            flagEmoji = "🇸🇩",
            defaultMethod = PrayerCalcMethod.MWL,
            cities = listOf(
                OfflineCity("khartoum", "الخرطوم", "السودان", 15.5007, 32.5599, PrayerCalcMethod.MWL),
                OfflineCity("omdurman", "أم درمان", "السودان", 15.6445, 32.4777, PrayerCalcMethod.MWL),
                OfflineCity("portsudan", "بورتسودان", "السودان", 19.6158, 37.2164, PrayerCalcMethod.MWL)
            )
        ),
        CountryCatalogItem(
            code = "TR",
            nameAr = "تركيا",
            nameEn = "Turkey",
            flagEmoji = "🇹🇷",
            defaultMethod = PrayerCalcMethod.TURKEY,
            cities = listOf(
                OfflineCity("istanbul", "إسطنبول", "تركيا", 41.0082, 28.9784, PrayerCalcMethod.TURKEY),
                OfflineCity("ankara", "أنقرة", "تركيا", 39.9334, 32.8597, PrayerCalcMethod.TURKEY),
                OfflineCity("izmir", "إزمير", "تركيا", 38.4237, 27.1428, PrayerCalcMethod.TURKEY),
                OfflineCity("bursa", "بورصة", "تركيا", 40.1885, 29.0610, PrayerCalcMethod.TURKEY),
                OfflineCity("antalya", "أنطاليا", "تركيا", 36.8969, 30.7133, PrayerCalcMethod.TURKEY),
                OfflineCity("trabzon", "طرابزون", "تركيا", 41.0027, 39.7168, PrayerCalcMethod.TURKEY)
            )
        ),
        CountryCatalogItem(
            code = "PK",
            nameAr = "باكستان",
            nameEn = "Pakistan",
            flagEmoji = "🇵🇰",
            defaultMethod = PrayerCalcMethod.KARACHI,
            cities = listOf(
                OfflineCity("karachi", "كراتشي", "باكستان", 24.8607, 67.0011, PrayerCalcMethod.KARACHI),
                OfflineCity("lahore", "لاهور", "باكستان", 31.5204, 74.3587, PrayerCalcMethod.KARACHI),
                OfflineCity("islamabad", "إسلام آباد", "باكستان", 33.6844, 73.0479, PrayerCalcMethod.KARACHI)
            )
        ),
        CountryCatalogItem(
            code = "IN",
            nameAr = "الهند",
            nameEn = "India",
            flagEmoji = "🇮🇳",
            defaultMethod = PrayerCalcMethod.KARACHI,
            cities = listOf(
                OfflineCity("newdelhi", "نيودلهي", "الهند", 28.6139, 77.2090, PrayerCalcMethod.KARACHI),
                OfflineCity("mumbai", "مومباي", "الهند", 19.0760, 72.8777, PrayerCalcMethod.KARACHI),
                OfflineCity("hyderabad", "حيدر آباد", "الهند", 17.3850, 78.4867, PrayerCalcMethod.KARACHI)
            )
        ),
        CountryCatalogItem(
            code = "MY",
            nameAr = "ماليزيا",
            nameEn = "Malaysia",
            flagEmoji = "🇲🇾",
            defaultMethod = PrayerCalcMethod.MALAYSIA,
            cities = listOf(
                OfflineCity("kualalumpur", "كوالالمبور", "ماليزيا", 3.1390, 101.6869, PrayerCalcMethod.MALAYSIA),
                OfflineCity("putrajaya", "بوتراجايا", "ماليزيا", 2.9264, 101.6964, PrayerCalcMethod.MALAYSIA),
                OfflineCity("penang", "بينانغ", "ماليزيا", 5.4141, 100.3288, PrayerCalcMethod.MALAYSIA)
            )
        ),
        CountryCatalogItem(
            code = "ID",
            nameAr = "إندونيسيا",
            nameEn = "Indonesia",
            flagEmoji = "🇮🇩",
            defaultMethod = PrayerCalcMethod.INDONESIA,
            cities = listOf(
                OfflineCity("jakarta", "جاكرتا", "إندونيسيا", -6.2088, 106.8456, PrayerCalcMethod.INDONESIA),
                OfflineCity("surabaya", "سورابايا", "إندونيسيا", -7.2575, 112.7521, PrayerCalcMethod.INDONESIA),
                OfflineCity("bandung", "باندونغ", "إندونيسيا", -6.9175, 107.6191, PrayerCalcMethod.INDONESIA)
            )
        ),
        CountryCatalogItem(
            code = "GB",
            nameAr = "المملكة المتحدة",
            nameEn = "United Kingdom",
            flagEmoji = "🇬🇧",
            defaultMethod = PrayerCalcMethod.MWL,
            cities = listOf(
                OfflineCity("london", "لندن", "المملكة المتحدة", 51.5072, -0.1276, PrayerCalcMethod.MWL),
                OfflineCity("birmingham", "برمنغهام", "المملكة المتحدة", 52.4862, -1.8904, PrayerCalcMethod.MWL),
                OfflineCity("manchester", "مانشستر", "المملكة المتحدة", 53.4808, -2.2426, PrayerCalcMethod.MWL)
            )
        ),
        CountryCatalogItem(
            code = "FR",
            nameAr = "فرنسا",
            nameEn = "France",
            flagEmoji = "🇫🇷",
            defaultMethod = PrayerCalcMethod.MWL,
            cities = listOf(
                OfflineCity("paris", "باريس", "فرنسا", 48.8566, 2.3522, PrayerCalcMethod.MWL),
                OfflineCity("lyon", "ليون", "فرنسا", 45.7640, 4.8357, PrayerCalcMethod.MWL),
                OfflineCity("marseille", "مرسيليا", "فرنسا", 43.2965, 5.3698, PrayerCalcMethod.MWL)
            )
        ),
        CountryCatalogItem(
            code = "DE",
            nameAr = "ألمانيا",
            nameEn = "Germany",
            flagEmoji = "🇩🇪",
            defaultMethod = PrayerCalcMethod.MWL,
            cities = listOf(
                OfflineCity("berlin", "برلين", "ألمانيا", 52.5200, 13.4050, PrayerCalcMethod.MWL),
                OfflineCity("munich", "ميونخ", "ألمانيا", 48.1351, 11.5820, PrayerCalcMethod.MWL),
                OfflineCity("frankfurt", "فرانكفورت", "ألمانيا", 50.1109, 8.6821, PrayerCalcMethod.MWL)
            )
        ),
        CountryCatalogItem(
            code = "US",
            nameAr = "الولايات المتحدة الأمريكية",
            nameEn = "United States",
            flagEmoji = "🇺🇸",
            defaultMethod = PrayerCalcMethod.ISNA,
            cities = listOf(
                OfflineCity("newyork", "نيويورك", "الولايات المتحدة", 40.7128, -74.0060, PrayerCalcMethod.ISNA),
                OfflineCity("chicago", "شيكاغو", "الولايات المتحدة", 41.8781, -87.6298, PrayerCalcMethod.ISNA),
                OfflineCity("losangeles", "لوس أنجلوس", "الولايات المتحدة", 34.0522, -118.2437, PrayerCalcMethod.ISNA),
                OfflineCity("houston", "هيوستن", "الولايات المتحدة", 29.7604, -95.3698, PrayerCalcMethod.ISNA),
                OfflineCity("dearborn", "ديربورن (ميشيغان)", "الولايات المتحدة", 42.3223, -83.1763, PrayerCalcMethod.ISNA),
                OfflineCity("washington", "واشنطن العاصمة", "الولايات المتحدة", 38.9072, -77.0369, PrayerCalcMethod.ISNA)
            )
        ),
        CountryCatalogItem(
            code = "CA",
            nameAr = "كندا",
            nameEn = "Canada",
            flagEmoji = "🇨🇦",
            defaultMethod = PrayerCalcMethod.ISNA,
            cities = listOf(
                OfflineCity("toronto", "تورنتو", "كندا", 43.6532, -79.3832, PrayerCalcMethod.ISNA),
                OfflineCity("montreal", "مونتريال", "كندا", 45.5017, -73.5673, PrayerCalcMethod.ISNA),
                OfflineCity("vancouver", "فانكوفر", "كندا", 49.2827, -123.1207, PrayerCalcMethod.ISNA),
                OfflineCity("ottawa", "أوتاوا", "كندا", 45.4215, -75.6972, PrayerCalcMethod.ISNA)
            )
        )
    )

    val cities: List<OfflineCity> = countries.flatMap { it.cities }

    fun findCountryForCity(cityId: String): CountryCatalogItem {
        return countries.firstOrNull { country -> country.cities.any { it.id == cityId } } ?: countries.first()
    }

    /**
     * Resolves the exact IANA TimeZone for any selected city or country so prayer times
     * always display with accurate local AM/PM (ص/م) regardless of device/emulator system timezone.
     */
    fun resolveZoneId(
        cityId: String = "",
        countryCode: String = "",
        longitude: Double = 39.8262
    ): java.time.ZoneId {
        val normalizedCity = cityId.trim().lowercase()
        // City-specific overrides for multi-timezone countries
        when (normalizedCity) {
            "chicago", "houston" -> return java.time.ZoneId.of("America/Chicago")
            "losangeles" -> return java.time.ZoneId.of("America/Los_Angeles")
            "vancouver" -> return java.time.ZoneId.of("America/Vancouver")
            "newyork", "dearborn", "washington" -> return java.time.ZoneId.of("America/New_York")
            "toronto", "montreal", "ottawa" -> return java.time.ZoneId.of("America/Toronto")
        }

        // Resolve country code from cityId if countryCode is blank
        val effectiveCountryCode = if (countryCode.isNotBlank()) {
            countryCode.trim().uppercase()
        } else {
            countries.firstOrNull { c -> c.cities.any { it.id == normalizedCity } }?.code ?: ""
        }

        if (normalizedCity != "gps_local" && effectiveCountryCode.isNotBlank()) {
            val zoneName = when (effectiveCountryCode) {
                "SA" -> "Asia/Riyadh"
                "YE" -> "Asia/Aden"
                "EG" -> "Africa/Cairo"
                "AE" -> "Asia/Dubai"
                "KW" -> "Asia/Kuwait"
                "QA" -> "Asia/Qatar"
                "BH" -> "Asia/Bahrain"
                "OM" -> "Asia/Muscat"
                "JO" -> "Asia/Amman"
                "PS" -> "Asia/Jerusalem"
                "SY" -> "Asia/Damascus"
                "IQ" -> "Asia/Baghdad"
                "LB" -> "Asia/Beirut"
                "MA" -> "Africa/Casablanca"
                "DZ" -> "Africa/Algiers"
                "TN" -> "Africa/Tunis"
                "LY" -> "Africa/Tripoli"
                "SD" -> "Africa/Khartoum"
                "TR" -> "Europe/Istanbul"
                "PK" -> "Asia/Karachi"
                "IN" -> "Asia/Kolkata"
                "MY" -> "Asia/Kuala_Lumpur"
                "ID" -> "Asia/Jakarta"
                "GB" -> "Europe/London"
                "FR" -> "Europe/Paris"
                "DE" -> "Europe/Berlin"
                "US" -> "America/New_York"
                "CA" -> "America/Toronto"
                else -> null
            }
            if (zoneName != null) {
                return java.time.ZoneId.of(zoneName)
            }
        }

        // Try matching nearest catalog city within ~1.5 degrees if coordinates match a known city
        val matchedCityCountry = countries.firstOrNull { c ->
            c.cities.any { city ->
                kotlin.math.abs(city.latitude - 0.0) >= 0.0 &&
                    kotlin.math.abs(city.longitude - longitude) < 1.0 &&
                    c.code != "US" && c.code != "CA"
            }
        }
        if (matchedCityCountry != null && normalizedCity != "gps_local") {
            return resolveZoneId(cityId = "", countryCode = matchedCityCountry.code, longitude = longitude)
        }

        // Solar longitude offset fallback for arbitrary GPS coordinates
        val offsetHours = kotlin.math.round(longitude / 15.0).toInt().coerceIn(-12, 14)
        return java.time.ZoneOffset.ofHours(offsetHours)
    }

    val allahNames: List<AllahNameItem> = listOf(
        AllahNameItem(1, "الرَّحْمَنُ", "ذو الرحمة الواسعة الشاملة لجميع الخلق"),
        AllahNameItem(2, "الرَّحِيمُ", "المتفضل بالرحمة الخاصة على المؤمنين"),
        AllahNameItem(3, "المَلِكُ", "المتصرف في ملكه كيف يشاء دون شريك"),
        AllahNameItem(4, "القُدُّوسُ", "المنزَّه عن كل نقص وعيب"),
        AllahNameItem(5, "السَّلَامُ", "السالم من كل عيب وواهب السلام والأمان"),
        AllahNameItem(6, "المُؤْمِنُ", "المصدق لرسله والمؤمِّن لعباده من الخوف"),
        AllahNameItem(7, "المُهَيْمِنُ", "الرقيب الشاهد الحافظ لكل شيء"),
        AllahNameItem(8, "العَزِيزُ", "القوي الغالب الذي لا يُقهر"),
        AllahNameItem(9, "الجَبَّارُ", "القاهر العالي وجابر القلوب المنكسرة"),
        AllahNameItem(10, "المُتَكَبِّرُ", "المتفرد بالعظمة والكبرياء"),
        AllahNameItem(11, "الخَالِقُ", "المبدع للمخلوقات على غير مثال سابق"),
        AllahNameItem(12, "البَارِئُ", "الموجد للأشياء بريئة من التفاوت والخلل"),
        AllahNameItem(13, "المُصَوِّرُ", "الذي أعطى كل مخلوق صورته وهيئته"),
        AllahNameItem(14, "الغَفَّارُ", "كثير المغفرة والستر لذنوب عباده"),
        AllahNameItem(15, "القَهَّارُ", "الذي خضعت له الرقاب وذلَّت له الجبابرة"),
        AllahNameItem(16, "الوَهَّابُ", "كثير العطاء والمنح بلا عوض"),
        AllahNameItem(17, "الرَّزَّاقُ", "المتكفل بأرزاق جميع الكائنات"),
        AllahNameItem(18, "الفَتَّاحُ", "الحاكم بالحق وفاتح أبواب الخير والرحمة"),
        AllahNameItem(19, "العَلِيمُ", "المحيط علمه بالظواهر والبواطن"),
        AllahNameItem(20, "القَابِضُ", "الذي يقبض الأرزاق والأرواح بحكمته"),
        AllahNameItem(21, "البَاسِطُ", "الذي يبسط الرزق والرحمة لمن يشاء"),
        AllahNameItem(22, "الخَافِضُ", "الذي يخفض من استحق الخفض بعدله"),
        AllahNameItem(23, "الرَّافِعُ", "الذي يرفع أهل الإيمان والعلم درجات"),
        AllahNameItem(24, "المُعِزُّ", "واهب العزة والتمكين لمن يشاء"),
        AllahNameItem(25, "المُذِلُّ", "الذي يُذلّ من طغى وتكبر بحكمته"),
        AllahNameItem(26, "السَّمِيعُ", "الذي أحاط سمعه بجميع الأصوات والهمسات"),
        AllahNameItem(27, "البَصِيرُ", "الذي يرى كل شيء مهما دقّ وخفي"),
        AllahNameItem(28, "الحَكَمُ", "الذي يفصل بين عباده بالعدل التام"),
        AllahNameItem(29, "العَدْلُ", "المنزّه عن الظلم والجور في قضائه"),
        AllahNameItem(30, "اللَّطِيفُ", "البرّ بعباده الخبير بدقائق مصالحهم"),
        AllahNameItem(31, "الخَبِيرُ", "العالم ببواطن الأمور وخفاياها"),
        AllahNameItem(32, "الحَلِيمُ", "الذي لا يعاجل العصاة بالعقوبة مع قدرته"),
        AllahNameItem(33, "العَظِيمُ", "الذي بلغ المنتهى في العظمة والجلال"),
        AllahNameItem(34, "الغَفُورُ", "الساتر للذنوب والمتجاوز عن السيئات"),
        AllahNameItem(35, "الشَّكُورُ", "المجازي على العمل القليل بالأجر الجزيل"),
        AllahNameItem(36, "العَلِيُّ", "المتعالي بذاته وقدره وقهره فوق خلقه"),
        AllahNameItem(37, "الكَبِيرُ", "العظيم الشأن الذي يصغر دونه كل كبير"),
        AllahNameItem(38, "الحَفِيظُ", "الحافظ للكون ولأعمال عباده وأوليائه"),
        AllahNameItem(39, "المُقِيتُ", "الموصل للأقوات والقدير الحفيظ على كل شيء"),
        AllahNameItem(40, "الحَسِيبُ", "الكافي لعباده والمحاسب لهم بعدله"),
        AllahNameItem(41, "الجَلِيلُ", "الموصوف بصفات الجلال والكمال"),
        AllahNameItem(42, "الكَرِيمُ", "واسع الجود والعطاء والفضل"),
        AllahNameItem(43, "الرَّقِيبُ", "المطلع الذي لا يغيب عن علمه شيء"),
        AllahNameItem(44, "المُجِيبُ", "الذي يجيب دعوة الداعي إذا دعاه"),
        AllahNameItem(45, "الوَاسِعُ", "الذي وسعت رحمته وعلمه وغناه كل شيء"),
        AllahNameItem(46, "الحَكِيمُ", "الذي يضع كل شيء في موضعه اللائق"),
        AllahNameItem(47, "الوَدُودُ", "المحبّ لأوليائه والمحبوب في قلوبهم"),
        AllahNameItem(48, "المَجِيدُ", "ذو الشرف والعظمة والكرم الواسع"),
        AllahNameItem(49, "البَاعِثُ", "الذي يبعث الموتى يوم القيامة ويرسل الرسل"),
        AllahNameItem(50, "الشَّهِيدُ", "الحاضر المطلع الذي لا يغيب عنه شيء"),
        AllahNameItem(51, "الحَقُّ", "الثابت وجوده وصدقه ووعده بلا ريب"),
        AllahNameItem(52, "الوَكِيلُ", "الكفيل بأمور المتوكلين عليه"),
        AllahNameItem(53, "القَوِيُّ", "ذو القوة الكاملة التي لا يعتريها ضعف"),
        AllahNameItem(54, "المَتِينُ", "شديد القوة والقدرة الذي لا يلحقه تعب"),
        AllahNameItem(55, "الوَلِيُّ", "الناصر والمعين والمتولي لأمر المؤمنين"),
        AllahNameItem(56, "الحَمِيدُ", "المستحق للحمد والثناء في كل حال"),
        AllahNameItem(57, "المُحْصِي", "الذي أحصى كل شيء عدداً وعلماً"),
        AllahNameItem(58, "المُبْدِئُ", "الذي بدأ الخلق وأنشأه ابتداءً"),
        AllahNameItem(59, "المُعِيدُ", "الذي يعيد الخلق بعد الفناء للحساب"),
        AllahNameItem(60, "المُحْيِي", "واهب الحياة للأجساد والقلوب"),
        AllahNameItem(61, "المُمِيتُ", "مقدّر الموت وقابض الأرواح بأجله"),
        AllahNameItem(62, "الحَيُّ", "ذو الحياة الدائمة الأزلية الأبدية"),
        AllahNameItem(63, "القَيُّومُ", "القائم بنفسه المقيم لكل ما سواه"),
        AllahNameItem(64, "الوَاجِدُ", "الغني الذي لا يعوزه شيء"),
        AllahNameItem(65, "المَاجِدُ", "عظيم المجد والشرف والإحسان"),
        AllahNameItem(66, "الوَاحِدُ", "المتفرد في ذاته وصفاته وألوهيته"),
        AllahNameItem(67, "الأَحَدُ", "المنفرد بالكمال الذي لا نظير له"),
        AllahNameItem(68, "الصَّمَدُ", "المقصود في الحوائج كلها الغني عن غيره"),
        AllahNameItem(69, "القَادِرُ", "ذو القدرة التامة على فعل ما يشاء"),
        AllahNameItem(70, "المُقْتَدِرُ", "البالغ في القدرة الذي لا يعجزه شيء"),
        AllahNameItem(71, "المُقَدِّمُ", "الذي يقدم من يشاء بفضله وحكمته"),
        AllahNameItem(72, "المُؤَخِّرُ", "الذي يؤخر ما يشاء بعدله وحكمته"),
        AllahNameItem(73, "الأَوَّلُ", "الذي ليس قبله شيء"),
        AllahNameItem(74, "الآخِرُ", "الذي ليس بعده شيء"),
        AllahNameItem(75, "الظَّاهِرُ", "العالي فوق كل شيء وظاهر الأدلة"),
        AllahNameItem(76, "البَاطِنُ", "القريب العالم بخفايا كل شيء"),
        AllahNameItem(77, "الوَالِي", "المالك للأشياء المتصرف فيها كلها"),
        AllahNameItem(78, "المُتَعَالِي", "المرتفع بعظمته فوق كل وصف ناقص"),
        AllahNameItem(79, "البَرُّ", "العطوف المحسن واسع الفضل بعباده"),
        AllahNameItem(80, "التَّوَّابُ", "الموفق للتوبة والقابل لها من عباده"),
        AllahNameItem(81, "المُنْتَقِمُ", "المعاقب للظالمين بعد قيام الحجة"),
        AllahNameItem(82, "العَفُوُّ", "الذي يمحو السيئات ويتجاوز عن الزلات"),
        AllahNameItem(83, "الرَّؤُوفُ", "شديد الرحمة والرأفة بخلقه"),
        AllahNameItem(84, "مَالِكُ المُلْكِ", "صاحب الملك المطلق يؤتيه من يشاء"),
        AllahNameItem(85, "ذُو الجَلَالِ وَالإِكْرَامِ", "أهل التعظيم والإجلال والفضل"),
        AllahNameItem(86, "المُقْسِطُ", "العادل المنصف للمظلومين"),
        AllahNameItem(87, "الجَامِعُ", "الجامع للخلق يوم القيامة ولصفات الكمال"),
        AllahNameItem(88, "الغَنِيُّ", "المستغني بذاته عن جميع المخلوقات"),
        AllahNameItem(89, "المُغْنِي", "الذي يغني عباده بفضله وكرمه"),
        AllahNameItem(90, "المَانِعُ", "الذي يمنع البلاء أو العطاء بحكمة"),
        AllahNameItem(91, "الضَّارُّ", "المقدّر للابتلاء بحكمته البالغة"),
        AllahNameItem(92, "النَّافِعُ", "الموصل للنفع والخير لمن يشاء"),
        AllahNameItem(93, "النُّورُ", "منوّر السماوات والأرض وهادي القلوب"),
        AllahNameItem(94, "الهَادِي", "المرشد لعباده إلى طريق الحق"),
        AllahNameItem(95, "البَدِيعُ", "المنفرد بالإبداع على غير مثال سابق"),
        AllahNameItem(96, "البَاقِي", "الدائم الذي لا يلحقه فناء"),
        AllahNameItem(97, "الوَارِثُ", "الباقي بعد فناء الخلق وإليه المرجع"),
        AllahNameItem(98, "الرَّشِيدُ", "المرشد للصواب الحكيم في تدبيره"),
        AllahNameItem(99, "الصَّبُورُ", "الذي لا يعجّل بالعقوبة ويُمهل بحلمه")
    )
}
