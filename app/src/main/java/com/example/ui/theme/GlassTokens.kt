package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class GlassTokens(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceSecondary: Color,
    val glassCardFill: Color,
    val glassCardBorder: Color,
    val glassChromeFill: Color,
    val glassChromeBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val accentSecondary: Color,
    val success: Color,
    val danger: Color,
    val warning: Color,
    val shadowColor: Color
)

object ThemeTokens {
    fun getTokens(isDark: Boolean, theme: AccentTheme, reduceTransparency: Boolean = false): GlassTokens {
        val accentColor = when (theme) {
            AccentTheme.MIDNIGHT -> if (isDark) Color(0xFF0A84FF) else Color(0xFF0066CC)
            AccentTheme.LIGHT_PRO -> if (isDark) Color(0xFF388AF6) else Color(0xFF007AFF)
            AccentTheme.EMERALD -> if (isDark) Color(0xFF30D158) else Color(0xFF28CD41)
            AccentTheme.GLASS -> if (isDark) Color(0xFFE5E5EA) else Color(0xFF1C1C1E)
            AccentTheme.AURORA -> if (isDark) Color(0xFFAF52DE) else Color(0xFF9B51E0)
        }

        val successColor = if (isDark) Color(0xFF34C759) else Color(0xFF28CD41)
        val dangerColor = if (isDark) Color(0xFFFF3B30) else Color(0xFFFF3B30)
        val warningColor = if (isDark) Color(0xFFFFD60A) else Color(0xFFFF9500)

        return if (isDark) {
            // Dark Mode
            val bg = when (theme) {
                AccentTheme.MIDNIGHT -> Color(0xFF0A0E17)
                AccentTheme.LIGHT_PRO -> Color(0xFF121316)
                AccentTheme.EMERALD -> Color(0xFF0A120D)
                AccentTheme.GLASS -> Color(0xFF0F1012)
                AccentTheme.AURORA -> Color(0xFF100A1A)
            }
            val cardFill = if (reduceTransparency) Color(0xFF1C1D22) else Color(0xFF1C1E24).copy(alpha = 0.65f)
            val chromeFill = if (reduceTransparency) Color(0xFF16181D) else Color(0xFF121418).copy(alpha = 0.88f)

            GlassTokens(
                isDark = true,
                background = bg,
                surface = Color(0xFF1C1C1E),
                surfaceSecondary = Color(0xFF2C2C2E),
                glassCardFill = cardFill,
                glassCardBorder = Color.White.copy(alpha = 0.12f),
                glassChromeFill = chromeFill,
                glassChromeBorder = Color.White.copy(alpha = 0.15f),
                textPrimary = Color(0xFFF2F2F7),
                textSecondary = Color(0xFFD1D1D6),
                textTertiary = Color(0xFF8E8E93),
                accent = accentColor,
                accentSecondary = accentColor.copy(alpha = 0.2f),
                success = successColor,
                danger = dangerColor,
                warning = warningColor,
                shadowColor = Color.Black.copy(alpha = 0.5f)
            )
        } else {
            // Light Mode
            val bg = when (theme) {
                AccentTheme.MIDNIGHT -> Color(0xFFF2F5F9)
                AccentTheme.LIGHT_PRO -> Color(0xFFF6F7F9)
                AccentTheme.EMERALD -> Color(0xFFF2F8F4)
                AccentTheme.GLASS -> Color(0xFFF4F4F6)
                AccentTheme.AURORA -> Color(0xFFF7F2FA)
            }
            val cardFill = if (reduceTransparency) Color(0xFFFFFFFF) else Color(0xFFFFFFFF).copy(alpha = 0.78f)
            val chromeFill = if (reduceTransparency) Color(0xFFFFFFFF) else Color(0xFFFFFFFF).copy(alpha = 0.92f)

            GlassTokens(
                isDark = false,
                background = bg,
                surface = Color(0xFFFFFFFF),
                surfaceSecondary = Color(0xFFE5E5EA),
                glassCardFill = cardFill,
                glassCardBorder = Color.Black.copy(alpha = 0.08f),
                glassChromeFill = chromeFill,
                glassChromeBorder = Color.Black.copy(alpha = 0.10f),
                textPrimary = Color(0xFF1C1C1E),
                textSecondary = Color(0xFF3A3A3C),
                textTertiary = Color(0xFF8E8E93),
                accent = accentColor,
                accentSecondary = accentColor.copy(alpha = 0.15f),
                success = successColor,
                danger = dangerColor,
                warning = warningColor,
                shadowColor = Color.Black.copy(alpha = 0.08f)
            )
        }
    }
}
