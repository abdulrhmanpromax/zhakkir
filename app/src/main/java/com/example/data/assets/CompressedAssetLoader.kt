package com.example.data.assets

import android.content.Context
import android.util.Log
import com.example.data.db.QuranAyahEntity
import com.example.domain.model.GhareebWord
import com.example.engine.ArabicTextGuard
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.FileNotFoundException
import java.security.MessageDigest
import java.util.zip.GZIPInputStream

data class QuranAssetBundle(
    val sourceName: String,
    val sha256Verified: Boolean,
    val assetPathUsed: String,
    val ayahs: List<QuranAyahEntity>
)

/**
 * Loads Islamic text assets from assets/data/:
 * - quran_uthmani.json.gz OR quran_uthmani.json (Android AAPT2 automatically strips .gz and
 *   decompresses .gz files when packaging APKs, so this loader checks both paths and inspects
 *   GZIP magic bytes 0x1F 0x8B to support both raw GZIP and plain UTF-8 JSON transparently).
 * - tafsir_muyassar.json.gz OR tafsir_muyassar.json
 * - ghareeb_quran.json.gz OR ghareeb_quran.json
 */
class CompressedAssetLoader(private val context: Context) {

    companion object {
        private const val TAG = "CompressedAssetLoader"
    }

    /**
     * Tries `$basePath.json.gz` then `$basePath.json`, auto-detecting GZIP magic bytes (0x1F, 0x8B).
     */
    private fun readJsonAssetBytes(basePath: String): Pair<String, ByteArray> {
        val candidates = listOf("$basePath.json.gz", "$basePath.json")
        var lastError: Exception? = null
        for (path in candidates) {
            try {
                val raw = context.assets.open(path).use { it.readBytes() }
                val decompressed = if (isGzipBytes(raw)) {
                    GZIPInputStream(ByteArrayInputStream(raw)).use { it.readBytes() }
                } else {
                    raw
                }
                Log.i(TAG, "Loaded asset '$path' (raw=${raw.size}B, json=${decompressed.size}B, gzip=${isGzipBytes(raw)})")
                return path to decompressed
            } catch (e: FileNotFoundException) {
                lastError = e
            } catch (e: Exception) {
                Log.e(TAG, "Failed reading asset '$path'", e)
                lastError = e
            }
        }
        throw lastError ?: FileNotFoundException("Asset not found for $basePath (.json.gz or .json)")
    }

    private fun isGzipBytes(bytes: ByteArray): Boolean {
        return bytes.size >= 2 && bytes[0] == 0x1F.toByte() && bytes[1] == 0x8B.toByte()
    }

    fun loadQuranAsset(): QuranAssetBundle {
        val (assetPath, rawBytes) = readJsonAssetBytes("data/quran_uthmani")

        val expectedSha = try {
            context.assets.open("data/quran_uthmani.sha256").bufferedReader().use { it.readText().trim() }
        } catch (_: Exception) {
            null
        }

        val actualSha = MessageDigest.getInstance("SHA-256")
            .digest(rawBytes)
            .joinToString("") { "%02x".format(it) }
        val verified = expectedSha == null || expectedSha.equals(actualSha, ignoreCase = true)
        if (!verified) {
            Log.w(TAG, "SHA-256 mismatch for $assetPath: expected=$expectedSha actual=$actualSha")
        }

        val jsonText = String(rawBytes, Charsets.UTF_8).trimStart('\uFEFF')
        val root = JSONObject(jsonText)
        val source = root.optString("source", "Tanzil Uthmani (Hafs)")
        val surahs = root.getJSONArray("surahs")
        val list = ArrayList<QuranAyahEntity>(6240)

        for (i in 0 until surahs.length()) {
            val s = surahs.getJSONObject(i)
            val sNum = if (s.has("n")) s.getInt("n") else s.getInt("number")
            val sName = if (s.has("name")) s.getString("name") else s.getString("nameAr")
            val sEn = s.optString("en", s.optString("englishName", ""))
            val sRev = s.optString("rev", s.optString("revelation", "مكية"))
            val ayahs = s.getJSONArray("ayahs")
            for (j in 0 until ayahs.length()) {
                val a = ayahs.getJSONObject(j)
                val aNum = if (a.has("n")) a.getInt("n") else a.getInt("number")
                val rawText = if (a.has("t")) a.getString("t") else a.getString("text")
                val cleanDisplay = ArabicTextGuard.sanitizeQuranDisplay(rawText)
                val normalized = ArabicTextGuard.normalizeForSearch(cleanDisplay)
                val juz = if (a.has("j")) a.getInt("j") else a.optInt("juz", 1)
                val page = if (a.has("p")) a.getInt("p") else a.optInt("page", 1)
                val hizb = if (a.has("h")) a.getInt("h") else a.optInt("hizbQuarter", 1)
                val sajdah = if (a.has("s")) a.optInt("s", 0) == 1 else a.optBoolean("sajdah", false)
                list.add(
                    QuranAyahEntity(
                        id = sNum * 1000 + aNum,
                        surahNumber = sNum,
                        surahNameAr = sName,
                        surahNameEn = sEn,
                        revelationAr = sRev,
                        ayahNumber = aNum,
                        textUthmani = cleanDisplay,
                        textNormalized = normalized,
                        juz = juz,
                        page = page,
                        hizbQuarter = hizb,
                        isSajdah = sajdah
                    )
                )
            }
        }
        Log.i(TAG, "Parsed ${surahs.length()} surahs / ${list.size} ayahs from $assetPath")
        return QuranAssetBundle(
            sourceName = source,
            sha256Verified = verified,
            assetPathUsed = assetPath,
            ayahs = list
        )
    }

    fun loadTafsirMuyassar(): Map<String, String> {
        return try {
            val (_, bytes) = readJsonAssetBytes("data/tafsir_muyassar")
            val jsonStr = String(bytes, Charsets.UTF_8).trimStart('\uFEFF')
            val obj = JSONObject(jsonStr)
            val map = HashMap<String, String>(obj.length().coerceAtLeast(16))
            if (obj.has("surahs")) {
                val surahs = obj.getJSONArray("surahs")
                for (i in 0 until surahs.length()) {
                    val s = surahs.getJSONObject(i)
                    val sNum = if (s.has("n")) s.getInt("n") else s.getInt("number")
                    val ayahs = s.getJSONArray("ayahs")
                    for (j in 0 until ayahs.length()) {
                        val a = ayahs.getJSONObject(j)
                        val aNum = if (a.has("n")) a.getInt("n") else a.getInt("number")
                        val txt = if (a.has("t")) a.getString("t") else a.getString("text")
                        map["$sNum:$aNum"] = txt
                    }
                }
            } else {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    map[k] = obj.getString(k)
                }
            }
            Log.i(TAG, "Loaded Tafsir Muyassar entries: ${map.size}")
            map
        } catch (e: Exception) {
            Log.e(TAG, "Failed loading Tafsir Muyassar asset", e)
            emptyMap()
        }
    }

    fun loadGhareebMap(): Map<String, List<GhareebWord>> {
        return try {
            val (_, bytes) = readJsonAssetBytes("data/ghareeb_quran")
            val jsonStr = String(bytes, Charsets.UTF_8).trimStart('\uFEFF')
            val obj = JSONObject(jsonStr)
            val map = HashMap<String, List<GhareebWord>>(obj.length().coerceAtLeast(16))
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val arr = obj.getJSONArray(k)
                val words = buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val item = arr.getJSONObject(i)
                        add(GhareebWord(item.getString("w"), item.getString("m")))
                    }
                }
                map[k] = words
            }
            map
        } catch (e: Exception) {
            Log.e(TAG, "Failed loading Ghareeb Quran asset", e)
            emptyMap()
        }
    }

    fun listMutoonAssetFiles(): List<String> {
        return try {
            context.assets.list("data/mutoon")?.toList().orEmpty()
        } catch (e: Exception) {
            Log.e(TAG, "Failed listing data/mutoon assets", e)
            emptyList()
        }
    }
}
