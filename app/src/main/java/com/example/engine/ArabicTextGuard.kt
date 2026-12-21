package com.example.engine

/**
 * Arabic text safety utilities:
 * - Preserves the 7 Quranic Waqf marks (\u06D6..\u06DC) while stripping only orphan symbols.
 * - Normalizes Arabic text for diacritic- and hamza-insensitive Room FTS search.
 * - Escapes HTML safely for TajweedHtmlView.
 */
object ArabicTextGuard {

    // Clean ONLY orphan Unicode marks & UTF-8 BOM while strictly preserving \u06D6..\u06DC Quranic Waqf signs.
    private val ORPHAN_MARKS_REGEX = Regex("[\uFEFF\u06DF\u06E0\u06E2\u06EA-\u06EC\u25CC]")

    // Full Tashkeel & Quranic annotations for FTS search normalization only
    private val SEARCH_TASHKEEL_REGEX = Regex("[\uFEFF\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06ED\u0640]")

    // Standard Tashkeel for optional non-Quranic plain reading mode
    private val STANDARD_TASHKEEL_REGEX = Regex("[\u064B-\u065F\u0670]")

    fun sanitizeQuranDisplay(uthmaniText: String): String {
        return ORPHAN_MARKS_REGEX.replace(uthmaniText, "").trim()
    }

    fun formatArabicDisplay(text: String, showDiacritics: Boolean): String {
        return if (showDiacritics) text else STANDARD_TASHKEEL_REGEX.replace(text, "")
    }

    fun normalizeForSearch(input: String): String {
        val noMarks = SEARCH_TASHKEEL_REGEX.replace(input, "")
        return noMarks
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ى', 'ي')
            .replace('ة', 'ه')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
            .trim()
            .replace(Regex("\\s+"), " ")
    }

    fun escapeHtml(raw: String): String {
        return raw
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
    }

    fun toArabicDigits(value: Int): String = toArabicDigits(value.toString())

    fun toArabicDigits(input: String): String {
        val arabic = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') sb.append(arabic[ch - '0']) else sb.append(ch)
        }
        return sb.toString()
    }
}
