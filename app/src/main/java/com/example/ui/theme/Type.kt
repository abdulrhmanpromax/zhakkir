package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.R

val IbmPlexArabicFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Bold)
)

val AmiriReadingFamily = FontFamily(
    Font(R.font.amiri, FontWeight.Normal),
    Font(R.font.amiri, FontWeight.Bold)
)

/**
 * Strict Arabic Diacritic Protection Rules:
 * - Zero letterSpacing on connected Arabic text.
 * - PlatformTextStyle(includeFontPadding = true) to prevent Tashkeel clipping.
 * - LineHeightStyle(Proportional, Trim.None) with generous 1.85em-2.0em lineHeight.
 */
@Suppress("DEPRECATION")
val ArabicSafePlatformStyle = PlatformTextStyle(includeFontPadding = true)

val ArabicSafeLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Proportional,
    trim = LineHeightStyle.Trim.None
)

fun buildAppleTypography(scale: Float): Typography {
    val s = scale.coerceIn(0.85f, 2.0f)
    return Typography(
        // Large Title: 34.sp
        displaySmall = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (34f * s).sp,
            lineHeight = 1.35.em,
            platformStyle = ArabicSafePlatformStyle,
            lineHeightStyle = ArabicSafeLineHeightStyle
        ),
        // Title 1: 28.sp
        headlineMedium = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (28f * s).sp,
            lineHeight = 1.4.em,
            platformStyle = ArabicSafePlatformStyle,
            lineHeightStyle = ArabicSafeLineHeightStyle
        ),
        // Title 2: 22.sp
        titleLarge = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (22f * s).sp,
            lineHeight = 1.45.em,
            platformStyle = ArabicSafePlatformStyle,
            lineHeightStyle = ArabicSafeLineHeightStyle
        ),
        // Headline / Card Title: 17.sp bold
        titleMedium = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (17f * s).sp,
            lineHeight = 1.55.em,
            platformStyle = ArabicSafePlatformStyle,
            lineHeightStyle = ArabicSafeLineHeightStyle
        ),
        // Body: 17.sp
        bodyLarge = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (17f * s).sp,
            lineHeight = 1.65.em,
            platformStyle = ArabicSafePlatformStyle,
            lineHeightStyle = ArabicSafeLineHeightStyle
        ),
        // Subheadline: 14.sp
        bodyMedium = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (14f * s).sp,
            lineHeight = 1.6.em,
            platformStyle = ArabicSafePlatformStyle,
            lineHeightStyle = ArabicSafeLineHeightStyle
        ),
        // Footnote: 12.sp
        bodySmall = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (12f * s).sp,
            lineHeight = 1.55.em,
            platformStyle = ArabicSafePlatformStyle,
            lineHeightStyle = ArabicSafeLineHeightStyle
        ),
        labelLarge = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14f * s).sp,
            lineHeight = 1.45.em,
            platformStyle = ArabicSafePlatformStyle,
            lineHeightStyle = ArabicSafeLineHeightStyle
        ),
        labelMedium = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (12f * s).sp,
            lineHeight = 1.4.em,
            platformStyle = ArabicSafePlatformStyle,
            lineHeightStyle = ArabicSafeLineHeightStyle
        ),
        labelSmall = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (11f * s).sp,
            lineHeight = 1.35.em,
            platformStyle = ArabicSafePlatformStyle,
            lineHeightStyle = ArabicSafeLineHeightStyle
        )
    )
}

/**
 * Dedicated vocalized reading style for Quran, Adhkar, Hadith, and Mutoon:
 * 1.92.em lineHeight + includeFontPadding = true + Trim.None + zero letterSpacing.
 */
fun vocalizedArabicStyle(
    useAmiri: Boolean,
    scale: Float,
    baseSp: Float = 21f,
    bold: Boolean = false
): TextStyle {
    return TextStyle(
        fontFamily = if (useAmiri) AmiriReadingFamily else IbmPlexArabicFamily,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        fontSize = (baseSp * scale.coerceIn(0.80f, 2.0f)).sp,
        lineHeight = 1.92.em,
        platformStyle = ArabicSafePlatformStyle,
        lineHeightStyle = ArabicSafeLineHeightStyle
    )
}

/**
 * Continuous Mushaf Reader style:
 * - 2.12.em lineHeight so Uthmani diacritics (Tashkeel) and superscript signs never collide across lines.
 * - PlatformTextStyle(includeFontPadding = true) + LineHeightStyle.Trim.None.
 * - TextAlign.Justify for authentic side-to-side Mushaf page alignment.
 */
fun mushafContinuousStyle(
    useAmiri: Boolean = true,
    scale: Float = 1.0f,
    baseSp: Float = 24f
): TextStyle {
    return TextStyle(
        fontFamily = if (useAmiri) AmiriReadingFamily else IbmPlexArabicFamily,
        fontWeight = FontWeight.Normal,
        fontSize = (baseSp * scale.coerceIn(0.80f, 2.0f)).sp,
        lineHeight = 2.12.em,
        textAlign = androidx.compose.ui.text.style.TextAlign.Justify,
        platformStyle = ArabicSafePlatformStyle,
        lineHeightStyle = ArabicSafeLineHeightStyle
    )
}

