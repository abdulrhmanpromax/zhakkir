package com.example.data.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.db.AdhkarItemEntity
import com.example.data.db.AppDatabase
import com.example.data.db.DailyLogEntity
import com.example.data.db.MemorizationCardEntity
import com.example.data.db.QadaFastingEntity
import com.example.data.db.QuranBookmarkEntity
import com.example.data.db.QuranReflectionEntity
import com.example.data.db.TawbahHabitEntity
import com.example.data.prefs.PreferencesRepository
import com.example.domain.model.AdaptiveMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Zero-Knowledge Local JSON Backup & Restore Manager.
 * Never transmits any data over the network; exports/imports strictly via local files/SAF.
 */
class LocalBackupManager(
    private val context: Context,
    private val db: AppDatabase,
    private val prefs: PreferencesRepository
) {

    suspend fun exportToJsonString(): String = withContext(Dispatchers.IO) {
        val p = prefs.getSnapshot()
        val root = JSONObject().apply {
            put("schemaVersion", 1)
            put("app", "Dhikr")
            put("exportedAt", System.currentTimeMillis())
            put("preferences", JSONObject().apply {
                put("adaptiveMode", p.adaptiveMode.key)
                put("cityId", p.cityId)
                put("cityNameAr", p.cityNameAr)
                put("latitude", p.latitude)
                put("longitude", p.longitude)
                put("dailySalawatGoal", p.dailySalawatGoal)
                put("hijriOffsetDays", p.hijriOffsetDays)
                put("khatmahTargetDays", p.khatmahTargetDays)
                put("khatmahPagesCompleted", p.khatmahPagesCompleted)
                put("lastReadSurah", p.lastReadSurah)
                put("lastReadPage", p.lastReadPage)
            })
            put("bookmarks", JSONArray().apply {
                db.quranDao().getBookmarksOnce().forEach { b ->
                    put(JSONObject().apply {
                        put("tagType", b.tagType)
                        put("labelAr", b.labelAr)
                        put("surahNumber", b.surahNumber)
                        put("surahNameAr", b.surahNameAr)
                        put("ayahNumber", b.ayahNumber)
                        put("page", b.page)
                    })
                }
            })
            put("reflections", JSONArray().apply {
                db.quranDao().getReflectionsOnce().forEach { r ->
                    put(JSONObject().apply {
                        put("surahNumber", r.surahNumber)
                        put("surahNameAr", r.surahNameAr)
                        put("ayahNumber", r.ayahNumber)
                        put("noteText", r.noteText)
                        put("createdAtMillis", r.createdAtMillis)
                    })
                }
            })
            put("customAdhkar", JSONArray().apply {
                db.adhkarDao().getAllOnce().filter { it.isCustom }.forEach { a ->
                    put(JSONObject().apply {
                        put("titleAr", a.titleAr)
                        put("textAr", a.textAr)
                        put("targetCount", a.targetCount)
                    })
                }
            })
            put("dailyLogs", JSONArray().apply {
                db.dailyLogDao().getAllOnce().forEach { d ->
                    put(JSONObject().apply {
                        put("dateIso", d.dateIso)
                        put("quranPagesRead", d.quranPagesRead)
                        put("adhkarCompleted", d.adhkarCompleted)
                        put("salawatCount", d.salawatCount)
                        put("prayersCompletedMask", d.prayersCompletedMask)
                        put("frozenByExcuse", d.frozenByExcuse)
                    })
                }
            })
            put("memorizationCards", JSONArray().apply {
                db.memorizationDao().getAllOnce().forEach { c ->
                    put(JSONObject().apply {
                        put("key", c.key)
                        put("domainType", c.domainType)
                        put("titleAr", c.titleAr)
                        put("textAr", c.textAr)
                        put("hintAr", c.hintAr)
                        put("tier", c.tier)
                        put("repetitions", c.repetitions)
                        put("easeFactor", c.easeFactor.toDouble())
                        put("intervalDays", c.intervalDays)
                        put("nextReviewEpochDay", c.nextReviewEpochDay)
                    })
                }
            })
            put("tawbahHabits", JSONArray().apply {
                db.tawbahDao().getAllOnce().forEach { t ->
                    put(JSONObject().apply {
                        put("titleAr", t.titleAr)
                        put("guidanceAr", t.guidanceAr)
                        put("practicalStepAr", t.practicalStepAr)
                        put("cleanStartEpochDay", t.cleanStartEpochDay)
                        put("bestStreakDays", t.bestStreakDays)
                        put("resetCount", t.resetCount)
                    })
                }
            })
            db.qadaFastingDao().getOnce()?.let { q ->
                put("qadaFasting", JSONObject().apply {
                    put("totalDaysMissed", q.totalDaysMissed)
                    put("daysCompleted", q.daysCompleted)
                    put("lastUpdatedIso", q.lastUpdatedIso)
                })
            }
        }
        root.toString(2)
    }

    suspend fun exportAndShareFile(): Boolean = withContext(Dispatchers.IO) {
        try {
            val json = exportToJsonString()
            val dir = File(context.cacheDir, "backups").apply { if (!exists()) mkdirs() }
            val file = File(dir, "dhikr_backup_${System.currentTimeMillis()}.json")
            file.writeText(json, Charsets.UTF_8)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "حفظ النسخة الاحتياطية المحلية").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun importFromUri(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: return@withContext false
            val root = JSONObject(raw)
            if (root.optString("app") != "Dhikr") return@withContext false

            root.optJSONObject("preferences")?.let { p ->
                val modeKey = p.optString("adaptiveMode", AdaptiveMode.STANDARD.key)
                AdaptiveMode.entries.firstOrNull { it.key == modeKey }?.let { prefs.updateAdaptiveMode(it) }
                if (p.has("cityNameAr")) {
                    prefs.updateCity(
                        id = p.optString("cityId", "makkah"),
                        nameAr = p.optString("cityNameAr", "مكة المكرمة"),
                        lat = p.optDouble("latitude", 21.4225),
                        lon = p.optDouble("longitude", 39.8262)
                    )
                }
                prefs.updateDailySalawatGoal(p.optInt("dailySalawatGoal", 100))
                prefs.updateHijriOffset(p.optInt("hijriOffsetDays", 0))
                prefs.updateKhatmahPlan(
                    p.optInt("khatmahTargetDays", 30),
                    p.optInt("khatmahPagesCompleted", 0)
                )
                prefs.updateLastQuranPosition(
                    p.optInt("lastReadSurah", 1),
                    p.optInt("lastReadPage", 1)
                )
            }

            root.optJSONArray("bookmarks")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val b = arr.getJSONObject(i)
                    db.quranDao().upsertBookmark(
                        QuranBookmarkEntity(
                            tagType = b.getString("tagType"),
                            labelAr = b.getString("labelAr"),
                            surahNumber = b.getInt("surahNumber"),
                            surahNameAr = b.getString("surahNameAr"),
                            ayahNumber = b.getInt("ayahNumber"),
                            page = b.getInt("page")
                        )
                    )
                }
            }

            root.optJSONArray("reflections")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val r = arr.getJSONObject(i)
                    db.quranDao().insertReflection(
                        QuranReflectionEntity(
                            surahNumber = r.getInt("surahNumber"),
                            surahNameAr = r.getString("surahNameAr"),
                            ayahNumber = r.getInt("ayahNumber"),
                            noteText = r.getString("noteText"),
                            createdAtMillis = r.optLong("createdAtMillis", System.currentTimeMillis())
                        )
                    )
                }
            }

            root.optJSONArray("customAdhkar")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val a = arr.getJSONObject(i)
                    db.adhkarDao().insert(
                        AdhkarItemEntity(
                            categoryKey = "custom",
                            categoryTitleAr = "أذكاري الخاصة",
                            titleAr = a.getString("titleAr"),
                            textAr = a.getString("textAr"),
                            sourceAr = "ذكر مخصص",
                            gradeAr = "شخصي",
                            virtueAr = "مضاف من قِبل المستخدم.",
                            targetCount = a.optInt("targetCount", 33),
                            isCustom = true,
                            sortOrder = 99
                        )
                    )
                }
            }

            root.optJSONArray("dailyLogs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val d = arr.getJSONObject(i)
                    db.dailyLogDao().upsert(
                        DailyLogEntity(
                            dateIso = d.getString("dateIso"),
                            quranPagesRead = d.optInt("quranPagesRead", 0),
                            adhkarCompleted = d.optInt("adhkarCompleted", 0),
                            salawatCount = d.optInt("salawatCount", 0),
                            prayersCompletedMask = d.optInt("prayersCompletedMask", 0),
                            frozenByExcuse = d.optBoolean("frozenByExcuse", false)
                        )
                    )
                }
            }

            root.optJSONArray("memorizationCards")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val c = arr.getJSONObject(i)
                    db.memorizationDao().upsert(
                        MemorizationCardEntity(
                            key = c.getString("key"),
                            domainType = c.optString("domainType", "quran"),
                            titleAr = c.getString("titleAr"),
                            textAr = c.getString("textAr"),
                            hintAr = c.optString("hintAr", ""),
                            tier = c.optString("tier", "sabaq"),
                            repetitions = c.optInt("repetitions", 0),
                            easeFactor = c.optDouble("easeFactor", 2.5).toFloat(),
                            intervalDays = c.optInt("intervalDays", 1),
                            nextReviewEpochDay = c.optLong("nextReviewEpochDay", 0L)
                        )
                    )
                }
            }

            root.optJSONArray("tawbahHabits")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val t = arr.getJSONObject(i)
                    db.tawbahDao().upsert(
                        TawbahHabitEntity(
                            titleAr = t.getString("titleAr"),
                            guidanceAr = t.optString("guidanceAr", ""),
                            practicalStepAr = t.optString("practicalStepAr", ""),
                            cleanStartEpochDay = t.optLong("cleanStartEpochDay", 0L),
                            bestStreakDays = t.optInt("bestStreakDays", 0),
                            resetCount = t.optInt("resetCount", 0)
                        )
                    )
                }
            }

            root.optJSONObject("qadaFasting")?.let { q ->
                db.qadaFastingDao().upsert(
                    QadaFastingEntity(
                        id = 1,
                        totalDaysMissed = q.optInt("totalDaysMissed", 0),
                        daysCompleted = q.optInt("daysCompleted", 0),
                        lastUpdatedIso = q.optString("lastUpdatedIso", "")
                    )
                )
            }
            true
        } catch (_: Exception) {
            false
        }
    }
}
