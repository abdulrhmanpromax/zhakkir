package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.domain.model.AccentOption
import com.example.domain.model.DarkTone
import com.example.domain.model.ThemeMode

@Immutable
data class DhikrColorTokens(
    val isDark: Boolean,
    val background: Color,          // Main screen background
    val cardBackground: Color,      // Elevated grouped card surface
    val tertiaryBackground: Color,  // Pills / Secondary surface
    val primaryText: Color,         // Primary readable text
    val secondaryText: Color,       // Muted subtitle text
    val separator: Color,           // Subtle hairline border
    val accent: Color,
    val green: Color,
    val blue: Color,
    val gold: Color,
    val purple: Color,
    val destructive: Color,
    val frostedBarBg: Color
)

object AppleColorPalette {

    fun resolve(
        isDark: Boolean,
        darkTone: DarkTone,
        accentOption: AccentOption,
        themeMode: ThemeMode = if (isDark) ThemeMode.DARK else ThemeMode.LIGHT
    ): DhikrColorTokens {
        return when {
            isDark -> {
                val (bg, card, tertiary, frosted) = when (darkTone) {
                    DarkTone.APPLE_OLED -> Quad(
                        Color(0xFF000000),
                        Color(0xFF161618),
                        Color(0xFF242428),
                        Color(0xFF000000)
                    )
                    DarkTone.WARM_CHARCOAL -> Quad(
                        Color(0xFF0D0C0B),
                        Color(0xFF1A1816),
                        Color(0xFF282522),
                        Color(0xFF0D0C0B)
                    )
                    DarkTone.DEEP_NIGHT -> Quad(
                        Color(0xFF050A14),
                        Color(0xFF121A28),
                        Color(0xFF1F2B3F),
                        Color(0xFF050A14)
                    )
                }
                val resolvedAccent = if (accentOption == AccentOption.GREEN) {
                    Color(0xFF2ECC71)
                } else {
                    Color(accentOption.darkHex)
                }
                DhikrColorTokens(
                    isDark = true,
                    background = bg,
                    cardBackground = card,
                    tertiaryBackground = tertiary,
                    primaryText = Color(0xFFFFFFFF),
                    secondaryText = Color(0xFFA0A0AB),
                    separator = Color(0xFF242428),
                    accent = resolvedAccent,
                    green = Color(0xFF2ECC71),
                    blue = Color(0xFF0A84FF),
                    gold = Color(0xFFD4AF37),
                    purple = Color(0xFF5E5CE6),
                    destructive = Color(0xFFFF453A),
                    frostedBarBg = frosted
                )
            }
            themeMode == ThemeMode.PAPER -> {
                val resolvedAccent = if (accentOption == AccentOption.GREEN) {
                    Color(0xFF1E8E4E)
                } else {
                    Color(accentOption.lightHex)
                }
                DhikrColorTokens(
                    isDark = false,
                    background = Color(0xFFFBF7F0),
                    cardBackground = Color(0xFFFFFFFF),
                    tertiaryBackground = Color(0xFFF1EBE0),
                    primaryText = Color(0xFF1C1917),
                    secondaryText = Color(0xFF686057),
                    separator = Color(0x385C5248),
                    accent = resolvedAccent,
                    green = Color(0xFF1E8E4E),
                    blue = Color(0xFF0066CC),
                    gold = Color(0xFFB8860B),
                    purple = Color(0xFF5856D6),
                    destructive = Color(0xFFD93829),
                    frostedBarBg = Color(0xFFFBF7F0)
                )
            }
            else -> {
                val resolvedAccent = if (accentOption == AccentOption.GREEN) {
                    Color(0xFF1F9D55)
                } else {
                    Color(accentOption.lightHex)
                }
                DhikrColorTokens(
                    isDark = false,
                    background = Color(0xFFF4F5F7),
                    cardBackground = Color(0xFFFFFFFF),
                    tertiaryBackground = Color(0xFFE6E8ED),
                    primaryText = Color(0xFF111827),
                    secondaryText = Color(0xFF4B5563),
                    separator = Color(0x333C3C43),
                    accent = resolvedAccent,
                    green = Color(0xFF1F9D55),
                    blue = Color(0xFF007AFF),
                    gold = Color(0xFFC59B27),
                    purple = Color(0xFF5856D6),
                    destructive = Color(0xFFFF3B30),
                    frostedBarBg = Color(0xFFF4F5F7)
                )
            }
        }
    }

    private data class Quad(val a: Color, val b: Color, val c: Color, val d: Color)
}
