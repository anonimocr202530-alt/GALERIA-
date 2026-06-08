package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = NarutoOrange,
    secondary = ChakraBlue,
    tertiary = SharinganRed,
    background = InkBlack,
    surface = CharcoalBlue,
    onPrimary = InkBlack,
    onSecondary = InkBlack,
    onBackground = ScrollPaper,
    onSurface = ScrollPaper
  )

private val LightColorScheme =
  lightColorScheme(
    primary = NarutoOrange,
    secondary = KonohaGreen,
    tertiary = ChakraBlue,
    background = ScrollPaper,
    surface = Color(0xFFFBF1DF),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = InkBlack,
    onSurface = InkBlack
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disables dynamic color so the Naruto-themed UI is consistent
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
