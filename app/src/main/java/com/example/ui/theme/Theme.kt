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

private val DarkColorScheme =
  darkColorScheme(
    primary = PolishDarkPrimary,
    primaryContainer = PolishMsgOutBgDark,
    onPrimaryContainer = PolishMsgOutTextDark,
    secondary = PolishDarkSecondary,
    tertiary = PolishDarkTertiary,
    background = PolishDarkBg,
    surface = PolishDarkSurface,
    onPrimary = Color(0xFF141218),
    onSecondary = Color(0xFF141218),
    onTertiary = Color(0xFF141218),
    onBackground = Color(0xFFE6E1E5),
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = PolishDarkSurfaceVariant,
    onSurfaceVariant = PolishDarkOnSurfaceVariant,
    outline = PolishDarkOutline,
    outlineVariant = PolishDarkOutlineVariant
  )

private val LightColorScheme =
  lightColorScheme(
    primary = PolishLightPrimary,
    primaryContainer = PolishMsgOutBgLight,
    onPrimaryContainer = PolishMsgOutTextLight,
    secondary = PolishLightSecondary,
    tertiary = PolishLightTertiary,
    background = PolishLightBg,
    surface = PolishLightSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1D1B20),
    onSurface = Color(0xFF1D1B20),
    surfaceVariant = PolishLightSurfaceVariant,
    onSurfaceVariant = PolishLightOnSurfaceVariant,
    outline = PolishLightOutline,
    outlineVariant = PolishLightOutlineVariant
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is disabled by default to honor custom premium theme colors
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
