package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

val LocalGlassTokens = staticCompositionLocalOf {
    ThemeTokens.getTokens(isDark = true, theme = AccentTheme.MIDNIGHT)
}

val LocalButtonStyle = staticCompositionLocalOf {
    ButtonStyleOption.PILL
}

@Composable
fun MDFLinksTheme(
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val appearanceMode by ThemePreferences.appearanceFlow.collectAsState()
    val accentTheme by ThemePreferences.themeFlow.collectAsState()
    val buttonStyle by ThemePreferences.buttonStyleFlow.collectAsState()
    val reduceTransparency by ThemePreferences.reduceTransparencyFlow.collectAsState()

    val systemDark = isSystemInDarkTheme()
    val isDark = when (appearanceMode) {
        AppearanceMode.SYSTEM -> systemDark
        AppearanceMode.LIGHT -> false
        AppearanceMode.DARK -> true
    }

    val tokens = remember(isDark, accentTheme, reduceTransparency) {
        ThemeTokens.getTokens(isDark = isDark, theme = accentTheme, reduceTransparency = reduceTransparency)
    }

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = tokens.accent,
            secondary = tokens.textPrimary,
            tertiary = tokens.accentSecondary,
            background = tokens.background,
            surface = tokens.surface,
            error = tokens.danger,
            onPrimary = Color.White,
            onSecondary = tokens.background,
            onBackground = tokens.textPrimary,
            onSurface = tokens.textPrimary,
            outline = tokens.glassCardBorder,
            surfaceVariant = tokens.surfaceSecondary
        )
    } else {
        lightColorScheme(
            primary = tokens.accent,
            secondary = tokens.textSecondary,
            tertiary = tokens.accentSecondary,
            background = tokens.background,
            surface = tokens.surface,
            error = tokens.danger,
            onPrimary = Color.White,
            onSecondary = tokens.textPrimary,
            onBackground = tokens.textPrimary,
            onSurface = tokens.textPrimary,
            outline = tokens.glassCardBorder,
            surfaceVariant = tokens.surfaceSecondary
        )
    }

    CompositionLocalProvider(
        LocalGlassTokens provides tokens,
        LocalButtonStyle provides buttonStyle
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
