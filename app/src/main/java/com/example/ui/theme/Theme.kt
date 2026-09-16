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

private val DarkColorScheme = darkColorScheme(
    primary = SilverMetallic,
    secondary = PremiumWhite,
    tertiary = SuccessGreen,
    background = DarkBackground,
    surface = DarkSurface,
    error = ErrorRed,
    onPrimary = DarkCharcoal,
    onSecondary = DarkCharcoal,
    onBackground = PremiumWhite,
    onSurface = PremiumWhite
)

private val LightColorScheme = lightColorScheme(
    primary = DarkCharcoal,
    secondary = SilverMetallic,
    tertiary = SuccessGreen,
    background = SoftGray,
    surface = PremiumWhite,
    onPrimary = PremiumWhite,
    onSecondary = DarkCharcoal,
    onBackground = DarkCharcoal,
    onSurface = DarkCharcoal,
    error = ErrorRed,
    secondaryContainer = GlassSilver,
    onSecondaryContainer = DarkCharcoal
)

@Composable
fun MDFLinksTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
