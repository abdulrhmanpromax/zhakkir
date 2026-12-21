package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.data.prefs.UserPreferences
import com.example.domain.model.AccentOption
import com.example.domain.model.AdaptiveMode
import com.example.domain.model.DarkTone
import com.example.domain.model.ThemeMode

val LocalDhikrColors = staticCompositionLocalOf {
    AppleColorPalette.resolve(
        isDark = true,
        darkTone = DarkTone.APPLE_OLED,
        accentOption = AccentOption.GREEN,
        themeMode = ThemeMode.DARK
    )
}

val LocalReadingScale = staticCompositionLocalOf { 1.0f }
val LocalUseAmiri = staticCompositionLocalOf { true }
val LocalShowDiacritics = staticCompositionLocalOf { true }
val LocalAdaptiveMode = staticCompositionLocalOf { AdaptiveMode.STANDARD }

@Composable
fun DhikrAppTheme(
    prefs: UserPreferences,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (prefs.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.PAPER -> false
        ThemeMode.DARK -> true
    }

    val tokens = AppleColorPalette.resolve(
        isDark = isDark,
        darkTone = prefs.darkTone,
        accentOption = prefs.accentOption,
        themeMode = prefs.themeMode
    )
    val effectiveScale = if (prefs.adaptiveMode == AdaptiveMode.SENIORS) {
        maxOf(prefs.fontScale, 1.55f)
    } else {
        prefs.fontScale
    }

    val m3Scheme = if (isDark) {
        darkColorScheme(
            primary = tokens.accent,
            onPrimary = tokens.background,
            secondary = tokens.gold,
            background = tokens.background,
            surface = tokens.cardBackground,
            surfaceVariant = tokens.tertiaryBackground,
            onBackground = tokens.primaryText,
            onSurface = tokens.primaryText,
            onSurfaceVariant = tokens.secondaryText,
            error = tokens.destructive
        )
    } else {
        lightColorScheme(
            primary = tokens.accent,
            onPrimary = tokens.cardBackground,
            secondary = tokens.gold,
            background = tokens.background,
            surface = tokens.cardBackground,
            surfaceVariant = tokens.tertiaryBackground,
            onBackground = tokens.primaryText,
            onSurface = tokens.primaryText,
            onSurfaceVariant = tokens.secondaryText,
            error = tokens.destructive
        )
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalDhikrColors provides tokens,
        LocalReadingScale provides effectiveScale,
        LocalUseAmiri provides prefs.useAmiriReadingFont,
        LocalShowDiacritics provides prefs.showDiacritics,
        LocalAdaptiveMode provides prefs.adaptiveMode
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = buildAppleTypography(effectiveScale),
            content = content
        )
    }
}
