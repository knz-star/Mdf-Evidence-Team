package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.graphics.Color

private val PremiumDarkColorScheme = darkColorScheme(
    primary = SilverMetallic,
    secondary = PremiumWhite,
    tertiary = AccentBlue,
    background = DarkBackground,
    surface = DarkSurface,
    error = ErrorRed,
    onPrimary = DarkCharcoal,
    onSecondary = DarkCharcoal,
    onBackground = PremiumWhite,
    onSurface = PremiumWhite,
    outline = GlassSilver,
    surfaceVariant = GlassDark
)

@Composable
fun MDFLinksTheme(
    darkTheme: Boolean = true, // Force dark theme as per premium request
    content: @Composable () -> Unit,
) {
  MaterialTheme(colorScheme = PremiumDarkColorScheme, typography = Typography, content = content)
}
