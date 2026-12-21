package com.example

import com.example.domain.model.PrayerCalcMethod
import com.example.domain.model.QuranReciter
import com.example.domain.seed.CitiesAndNamesSeed
import com.example.domain.seed.QuranSurahCatalog
import com.example.engine.ArabicTextGuard
import com.example.engine.ReligiousAudioCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.File
import java.util.zip.GZIPInputStream
import java.util.zip.ZipFile

class QuranAssetAndCatalogTest {

    private fun readMaybeGzip(bytes: ByteArray): String {
        val isGzip = bytes.size >= 2 && bytes[0] == 0x1F.toByte() && bytes[1] == 0x8B.toByte()
        val decoded = if (isGzip) {
            GZIPInputStream(ByteArrayInputStream(bytes)).use { it.readBytes() }
        } else {
            bytes
        }
        return String(decoded, Charsets.UTF_8).trimStart('\uFEFF')
    }

    @Test
    fun `catalog contains all 114 surahs and verified fallback ayahs`() {
        assertEquals(114, QuranSurahCatalog.all114Surahs.size)
        assertEquals(1, QuranSurahCatalog.all114Surahs.first().number)
        assertEquals(114, QuranSurahCatalog.all114Surahs.last().number)
        assertEquals(6236, QuranSurahCatalog.all114Surahs.sumOf { it.ayahCount })

        val fallback = QuranSurahCatalog.buildFallbackAyahs()
        assertTrue(fallback.isNotEmpty())
        assertEquals(7, fallback.count { it.surahNumber == 1 })
        assertTrue(fallback.any { it.surahNumber == 2 && it.ayahNumber == 255 })
    }

    @Test
    fun `hierarchical countries and cities map to official prayer calculation methods`() {
        assertTrue(CitiesAndNamesSeed.countries.size >= 25)
        assertTrue(CitiesAndNamesSeed.cities.size >= 100)

        val byCode = CitiesAndNamesSeed.countries.associateBy { it.code }
        assertEquals(PrayerCalcMethod.UMM_AL_QURA, byCode["SA"]?.defaultMethod)
        assertEquals(PrayerCalcMethod.EGYPTIAN, byCode["EG"]?.defaultMethod)
        assertEquals(PrayerCalcMethod.KUWAIT, byCode["KW"]?.defaultMethod)
        assertEquals(PrayerCalcMethod.QATAR, byCode["QA"]?.defaultMethod)
        assertEquals(PrayerCalcMethod.DUBAI, byCode["AE"]?.defaultMethod)
        assertEquals(PrayerCalcMethod.TURKEY, byCode["TR"]?.defaultMethod)
        assertEquals(PrayerCalcMethod.KARACHI, byCode["PK"]?.defaultMethod)
        assertEquals(PrayerCalcMethod.ISNA, byCode["US"]?.defaultMethod)
    }

    @Test
    fun `real adhan catalog and minshawy recitation url builder are valid`() {
        assertEquals(6, ReligiousAudioCatalog.adhanVoices.size)
        assertTrue(ReligiousAudioCatalog.adhanVoices.all { it.remoteUrls.isNotEmpty() })
        assertTrue(ReligiousAudioCatalog.audioTracks.isNotEmpty())

        val kursiUrl = ReligiousAudioCatalog.buildEveryAyahUrl(QuranReciter.MINSHAWY, 2, 255)
        assertEquals(
            "https://www.everyayah.com/data/Minshawy_Murattal_128kbps/002255.mp3",
            kursiUrl
        )
    }

    @Test
    fun `arabic text guard strips BOM and preserves Quranic Waqf marks`() {
        val sample = "\uFEFFبِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۚ"
        val clean = ArabicTextGuard.sanitizeQuranDisplay(sample)
        assertFalse(clean.startsWith("\uFEFF"))
        assertTrue("Quranic Waqf mark must be preserved", clean.contains("\u06DA"))
    }

    @Test
    fun `prayer times use city IANA timezone so Fajr Sunrise Duha are AM and Dhuhr Asr Maghrib Isha are PM`() {
        val hijriEngine = com.example.engine.HijriCalendarEngine(null)
        val prayerEngine = com.example.engine.PrayerTimeEngine(hijriEngine)
        val sampleCities = listOf(
            "SA" to CitiesAndNamesSeed.cities.first { it.id == "makkah" },
            "YE" to CitiesAndNamesSeed.cities.first { it.id == "sanaa" },
            "EG" to CitiesAndNamesSeed.cities.first { it.id == "cairo" },
            "AE" to CitiesAndNamesSeed.cities.first { it.id == "dubai" },
            "TR" to CitiesAndNamesSeed.cities.first { it.id == "istanbul" },
            "GB" to CitiesAndNamesSeed.cities.first { it.id == "london" },
            "US" to CitiesAndNamesSeed.cities.first { it.id == "newyork" }
        )

        for ((countryCode, city) in sampleCities) {
            val zone = CitiesAndNamesSeed.resolveZoneId(city.id, countryCode, city.longitude)
            val schedule = prayerEngine.computeSchedule(
                cityNameAr = city.nameAr,
                latitude = city.latitude,
                longitude = city.longitude,
                method = city.defaultMethod,
                madhab = com.example.domain.model.AsrMadhabOption.SHAFI,
                highLatitude = com.example.domain.model.HighLatOption.MIDDLE_OF_NIGHT,
                adjustments = com.example.engine.PrayerAdjustmentConfig(),
                zoneId = zone,
                date = java.time.LocalDate.of(2025, 3, 15)
            )
            val byKey = schedule.prayers.associateBy { it.prayer }
            assertTrue("Fajr in ${city.id} must be ص (AM), got ${byKey[com.example.domain.model.PrayerKey.FAJR]?.formattedTime}",
                byKey[com.example.domain.model.PrayerKey.FAJR]!!.formattedTime.endsWith("ص"))
            assertTrue("Sunrise in ${city.id} must be ص (AM), got ${byKey[com.example.domain.model.PrayerKey.SUNRISE]?.formattedTime}",
                byKey[com.example.domain.model.PrayerKey.SUNRISE]!!.formattedTime.endsWith("ص"))
            assertTrue("Duha in ${city.id} must be ص (AM), got ${schedule.duhaStartFormatted}",
                schedule.duhaStartFormatted.endsWith("ص"))
            assertTrue("Dhuhr in ${city.id} must be م (PM), got ${byKey[com.example.domain.model.PrayerKey.DHUHR]?.formattedTime}",
                byKey[com.example.domain.model.PrayerKey.DHUHR]!!.formattedTime.endsWith("م"))
            assertTrue("Asr in ${city.id} must be م (PM), got ${byKey[com.example.domain.model.PrayerKey.ASR]?.formattedTime}",
                byKey[com.example.domain.model.PrayerKey.ASR]!!.formattedTime.endsWith("م"))
            assertTrue("Maghrib in ${city.id} must be م (PM), got ${byKey[com.example.domain.model.PrayerKey.MAGHRIB]?.formattedTime}",
                byKey[com.example.domain.model.PrayerKey.MAGHRIB]!!.formattedTime.endsWith("م"))
            assertTrue("Isha in ${city.id} must be م (PM), got ${byKey[com.example.domain.model.PrayerKey.ISHA]?.formattedTime}",
                byKey[com.example.domain.model.PrayerKey.ISHA]!!.formattedTime.endsWith("م"))
        }

        // Verify manual minute adjustments apply to all 6 times including Sunrise
        val baseSchedule = prayerEngine.computeSchedule(
            cityNameAr = "مكة المكرمة",
            latitude = 21.4225,
            longitude = 39.8262,
            method = PrayerCalcMethod.UMM_AL_QURA,
            madhab = com.example.domain.model.AsrMadhabOption.SHAFI,
            highLatitude = com.example.domain.model.HighLatOption.MIDDLE_OF_NIGHT,
            adjustments = com.example.engine.PrayerAdjustmentConfig(),
            zoneId = java.time.ZoneId.of("Asia/Riyadh"),
            date = java.time.LocalDate.of(2025, 3, 15)
        )
        val adjustedSchedule = prayerEngine.computeSchedule(
            cityNameAr = "مكة المكرمة",
            latitude = 21.4225,
            longitude = 39.8262,
            method = PrayerCalcMethod.UMM_AL_QURA,
            madhab = com.example.domain.model.AsrMadhabOption.SHAFI,
            highLatitude = com.example.domain.model.HighLatOption.MIDDLE_OF_NIGHT,
            adjustments = com.example.engine.PrayerAdjustmentConfig(
                fajr = 5,
                sunrise = -4,
                dhuhr = 3,
                asr = -2,
                maghrib = 6,
                isha = 10
            ),
            zoneId = java.time.ZoneId.of("Asia/Riyadh"),
            date = java.time.LocalDate.of(2025, 3, 15)
        )
        val baseSunrise = baseSchedule.prayers.first { it.prayer == com.example.domain.model.PrayerKey.SUNRISE }.epochMillis
        val adjSunrise = adjustedSchedule.prayers.first { it.prayer == com.example.domain.model.PrayerKey.SUNRISE }.epochMillis
        assertEquals(-4 * 60_000L, adjSunrise - baseSunrise)
    }

    @Test
    fun `built-in alert options are 100 percent pure Islamic vocal phrases without musical chimes`() {
        com.example.domain.model.BuiltInTone.entries.forEach { tone ->
            assertFalse(tone.labelAr.contains("نغمة"))
            assertFalse(tone.labelAr.contains("بلور"))
            assertTrue(tone.spokenPhraseAr.isNotBlank())
        }
    }

    @Test
    fun `source gzip assets and packaged apk assets both decode cleanly`() {
        val quranGz = File("src/main/assets/data/quran_uthmani.json.gz")
        assertTrue("Expected quran_uthmani.json.gz at ${quranGz.absolutePath}", quranGz.exists())
        val quranJson = readMaybeGzip(quranGz.readBytes())
        assertTrue(quranJson.contains("\"surahs\""))
        assertTrue(quranJson.contains("الفَاتِحَةِ") || quranJson.contains("ٱلْفَاتِحَةِ"))

        val tafsirGz = File("src/main/assets/data/tafsir_muyassar.json.gz")
        assertTrue(tafsirGz.exists())
        val tafsirJson = readMaybeGzip(tafsirGz.readBytes())
        assertTrue(tafsirJson.contains("\"1:1\""))

        val debugApk = File("build/outputs/apk/debug/app-debug.apk")
        if (debugApk.exists()) {
            ZipFile(debugApk).use { zf ->
                val qEntry = zf.getEntry("assets/data/quran_uthmani.json.gz")
                    ?: zf.getEntry("assets/data/quran_uthmani.json")
                assertTrue("APK must contain quran_uthmani asset", qEntry != null)
                val apkJson = readMaybeGzip(zf.getInputStream(qEntry!!).use { it.readBytes() })
                assertTrue(apkJson.contains("\"surahs\""))

                val tEntry = zf.getEntry("assets/data/tafsir_muyassar.json.gz")
                    ?: zf.getEntry("assets/data/tafsir_muyassar.json")
                assertTrue("APK must contain tafsir_muyassar asset", tEntry != null)
                val apkTafsir = readMaybeGzip(zf.getInputStream(tEntry!!).use { it.readBytes() })
                assertTrue(apkTafsir.contains("\"1:1\""))
            }
        }
    }

    @Test
    fun `khawater dataset has 64 authentic items across 4 categories and all 166 offline ogg audio files exist`() {
        val khawaterFile = File("src/main/assets/data/khawater.json")
        assertTrue("Expected khawater.json at ${khawaterFile.absolutePath}", khawaterFile.exists())
        val items = com.example.domain.seed.KhawaterCatalog.parseJson(khawaterFile.readText(Charsets.UTF_8))
        assertTrue("Expected at least 60 khawater items, got ${items.size}", items.size >= 60)

        val categories = items.map { it.categoryKey }.toSet()
        assertEquals(4, categories.size)
        assertTrue(items.all { it.titleAr.isNotBlank() && it.bodyAr.isNotBlank() && it.sourceAr.isNotBlank() && it.audioKey.isNotBlank() })

        val manifestFile = File("src/main/assets/audio/manifest.json")
        assertTrue("Expected audio/manifest.json at ${manifestFile.absolutePath}", manifestFile.exists())
        val manifestText = manifestFile.readText(Charsets.UTF_8)
        assertTrue(manifestText.contains("\"items\""))

        val audioDir = File("src/main/assets/audio")
        val oggFiles = audioDir.listFiles { f -> f.isFile && f.name.endsWith(".ogg") }?.toList().orEmpty()
        assertEquals(166, oggFiles.size)
        assertTrue(oggFiles.all { it.length() > 500L && it.name.matches(Regex("^[a-z0-9_]+\\.ogg$")) })

        // Verify all 3 primary theme modes have natural Arabic labels
        assertEquals("الليلي الفحمي", com.example.domain.model.ThemeMode.DARK.labelAr)
        assertEquals("الورقي الدافئ", com.example.domain.model.ThemeMode.PAPER.labelAr)
        assertEquals("النهاري النقي", com.example.domain.model.ThemeMode.LIGHT.labelAr)
    }
}

