package com.example.domain.seed

import android.content.Context
import com.example.domain.model.KhawaterCategory
import com.example.domain.model.KhawaterItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.time.LocalDate

/**
 * Curated offline library of 64+ Faith & Quranic Reflections (خواطر إيمانية وقرآنية)
 * loaded from assets/data/khawater.json on Dispatchers.IO.
 */
object KhawaterCatalog {

    val categories: List<KhawaterCategory> = listOf(
        KhawaterCategory("all", "الكل", "جميع الخواطر والتدبرات الإيمانية"),
        KhawaterCategory("quranic", "خواطر قرآنية وتدبرات", "وقفات لطيفة مع آيات الله ومعانيها في حياتنا"),
        KhawaterCategory("sakina", "طمأنينة وسكينة", "التوكل، حسن الظن بالله، الصبر، وجبر الخواطر"),
        KhawaterCategory("raqaiq", "رقائق وتزكية", "الإخلاص، صلاح القلب، اغتنام العمر، والذكر"),
        KhawaterCategory("seerah", "حِكم ومواقف من السيرة", "دروس عملية مختصرة من هدي النبي ﷺ والصحابة"),
        KhawaterCategory("favorites", "المفضلة", "الخواطر التي حفظتها للرجوع إليها")
    )

    @Volatile
    private var cachedItems: List<KhawaterItem>? = null

    val fallbackSeedItems: List<KhawaterItem> = listOf(
        KhawaterItem(
            id = "kh_01",
            audioKey = "khawater_kh_01",
            categoryKey = "quranic",
            categoryTitleAr = "خواطر قرآنية وتدبرات",
            titleAr = "عُسرٌ واحد ويسران",
            quoteAr = "﴿فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا﴾",
            bodyAr = "تأمل كيف جاء لفظ (العسر) معرّفاً بالألف واللام في الآيتين فهو عسرٌ واحد، بينما جاء لفظ (اليسر) نكرةً مرتين ليدل على يسرين عظيمين؛ فلن يغلبَ عسرٌ يسرين أبداً لمن علّق قلبه بالله.",
            sourceAr = "سورة الشرح: ٥–٦"
        ),
        KhawaterItem(
            id = "kh_17",
            audioKey = "khawater_kh_17",
            categoryKey = "sakina",
            categoryTitleAr = "طمأنينة وسكينة",
            titleAr = "أنا عند ظن عبدي بي",
            quoteAr = "قَالَ اللَّهُ تَعَالَى: «أَنَا عِنْدَ ظَنِّ عَبْدِي بِي، وَأَنَا مَعَهُ إِذَا ذَكَرَنِي»",
            bodyAr = "أحسن ظنك بربك في كل حال؛ ظنَّ به المغفرة حين تتوب، والإجابة حين تدعو، والعوض الجميل حين تفقد، والكفاية حين تتوكل عليه.",
            sourceAr = "متفق عليه"
        ),
        KhawaterItem(
            id = "kh_33",
            audioKey = "khawater_kh_33",
            categoryKey = "raqaiq",
            categoryTitleAr = "رقائق وتزكية",
            titleAr = "سرّ النيات الصالحة",
            quoteAr = "«إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى»",
            bodyAr = "كم من عملٍ صغير تعظّمه النية، وكم من عملٍ كبير تصغّره النية! احتسب نومك وطعامك وسعيك على أهلك يصر يومك كله عبادةً متصلة.",
            sourceAr = "متفق عليه"
        ),
        KhawaterItem(
            id = "kh_49",
            audioKey = "khawater_kh_49",
            categoryKey = "seerah",
            categoryTitleAr = "حِكم ومواقف من السيرة",
            titleAr = "سكينة الغار: لا تحزن إن الله معنا",
            quoteAr = "﴿إِذْ يَقُولُ لِصَاحِبِهِ لَا تَحْزَنْ إِنَّ اللَّهَ مَعَنَا فَأَنزَلَ اللَّهُ سَكِينَتَهُ عَلَيْهِ﴾",
            bodyAr = "في غار ثور حين وقف المشركون على باب الغار وقال أبو بكر رضي الله عنه: لو نظر أحدهم تحت قدميه لأبصرنا، أجابه النبي ﷺ بيقين النبوة: «ما ظنك يا أبا بكر باثنين الله ثالثهما».",
            sourceAr = "سورة التوبة: ٤٠ • متفق عليه"
        )
    )

    suspend fun loadAll(context: Context): List<KhawaterItem> = withContext(Dispatchers.IO) {
        cachedItems?.let { return@withContext it }
        val loaded = try {
            val raw = context.assets.open("data/khawater.json").bufferedReader().use { it.readText() }
            parseJson(raw)
        } catch (_: Exception) {
            fallbackSeedItems
        }
        val finalItems = loaded.ifEmpty { fallbackSeedItems }
        cachedItems = finalItems
        finalItems
    }

    fun parseJson(rawJson: String): List<KhawaterItem> {
        return try {
            val root = JSONObject(rawJson)
            val arr = root.getJSONArray("items")
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val id = obj.getString("id")
                    add(
                        KhawaterItem(
                            id = id,
                            audioKey = obj.optString("audioKey", "khawater_$id"),
                            categoryKey = obj.getString("categoryKey"),
                            categoryTitleAr = obj.getString("categoryTitleAr"),
                            titleAr = obj.getString("titleAr"),
                            quoteAr = obj.optString("quoteAr", ""),
                            bodyAr = obj.getString("bodyAr"),
                            sourceAr = obj.optString("sourceAr", "")
                        )
                    )
                }
            }
        } catch (_: Throwable) {
            // Pure JVM fallback when android.jar org.json.JSONObject is an unmocked stub
            val objRegex = Regex("\\{[^{}]*\"id\"\\s*:\\s*\"([^\"]+)\"[^{}]*\\}")
            fun field(block: String, name: String): String {
                val m = Regex("\"$name\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"").find(block) ?: return ""
                return m.groupValues[1].replace("\\\"", "\"").replace("\\n", "\n")
            }
            objRegex.findAll(rawJson).map { match ->
                val block = match.value
                val id = field(block, "id")
                KhawaterItem(
                    id = id,
                    audioKey = field(block, "audioKey").ifEmpty { "khawater_$id" },
                    categoryKey = field(block, "categoryKey"),
                    categoryTitleAr = field(block, "categoryTitleAr"),
                    titleAr = field(block, "titleAr"),
                    quoteAr = field(block, "quoteAr"),
                    bodyAr = field(block, "bodyAr"),
                    sourceAr = field(block, "sourceAr")
                )
            }.toList()
        }
    }

    fun pickDailyKhawater(items: List<KhawaterItem>, epochDay: Long = LocalDate.now().toEpochDay()): KhawaterItem {
        val list = items.ifEmpty { fallbackSeedItems }
        val idx = ((epochDay % list.size).toInt() + list.size) % list.size
        return list[idx]
    }
}
