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

private val DarkColorScheme = lightColorScheme(
  primary = RoyalNavy,
  secondary = HighlightPurple,
  tertiary = ActivePillBlue,
  background = CleanWhite,
  surface = CardGray,
  onPrimary = CleanWhite,
  onSecondary = CleanWhite,
  onTertiary = DarkPurpleText,
  onBackground = TextDark,
  onSurface = TextDark
)

private val LightColorScheme = lightColorScheme(
  primary = RoyalNavy,
  secondary = HighlightPurple,
  tertiary = ActivePillBlue,
  background = CleanWhite,
  surface = CardGray,
  onPrimary = CleanWhite,
  onSecondary = CleanWhite,
  onTertiary = DarkPurpleText,
  onBackground = TextDark,
  onSurface = TextDark
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = false,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
