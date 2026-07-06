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
    primary = DarkPrimaryPurp,
    secondary = DarkSecondaryContainerPurp,
    tertiary = AccentPinkContainer,
    background = DarkBackgroundPurp,
    surface = DarkSurfacePurp,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onBackground = DarkOnSurfacePurp,
    onSurface = DarkOnSurfacePurp,
    primaryContainer = DarkPrimaryContainerPurp,
    onPrimaryContainer = DarkOnPrimaryContainerPurp
  )

private val LightColorScheme =
  lightColorScheme(
    primary = PrimaryPurp,
    secondary = SecondaryPurp,
    tertiary = AccentPink,
    background = BackgroundPurp,
    surface = SurfacePurp,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = OnSurfacePurp,
    onSurface = OnSurfacePurp,
    primaryContainer = PrimaryContainerPurp,
    onPrimaryContainer = OnPrimaryContainerPurp,
    surfaceVariant = OutlineVariantPurp,
    onSurfaceVariant = Color(0xFF49454F),
    outline = OutlinePurp
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is disabled by default to prioritize our beautiful custom theme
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
