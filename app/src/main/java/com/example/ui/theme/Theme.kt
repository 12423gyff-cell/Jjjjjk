package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

val LocalAppPalette = staticCompositionLocalOf { APP_WALLPAPERS.first().palette }
val LocalIsDarkTheme = staticCompositionLocalOf { true }

@Composable
fun HisnAlMuslimTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    palette: AppPalette = APP_WALLPAPERS.first().palette,
    fontOption: AppFontOption = AppFontOption.VESTERBRO,
    content: @Composable () -> Unit
) {
    val colorScheme = remember(darkTheme, palette) {
        if (darkTheme) {
            darkColorScheme(
                primary = palette.primaryDark,
                onPrimary = Color(0xFF0E1117),
                primaryContainer = palette.counterOuterDark,
                onPrimaryContainer = palette.primaryDark,
                secondary = palette.secondaryDark,
                onSecondary = Color(0xFF0E1117),
                secondaryContainer = palette.counterOuterDark.copy(alpha = 0.85f),
                onSecondaryContainer = palette.secondaryDark,
                tertiary = palette.accent,
                onTertiary = Color(0xFF0E1117),
                background = palette.surfaceDark,
                onBackground = SoftCreamText,
                surface = palette.surfaceDark,
                onSurface = SoftCreamText,
                surfaceVariant = palette.cardDark,
                onSurfaceVariant = Color(0xFFC4CCD9),
                outline = palette.accent.copy(alpha = 0.45f),
                outlineVariant = palette.primaryDark.copy(alpha = 0.24f)
            )
        } else {
            lightColorScheme(
                primary = palette.primaryLight,
                onPrimary = Color.White,
                primaryContainer = palette.counterOuterLight,
                onPrimaryContainer = palette.primaryLight,
                secondary = palette.secondaryLight,
                onSecondary = Color.White,
                secondaryContainer = palette.counterOuterLight,
                onSecondaryContainer = palette.secondaryLight,
                tertiary = palette.accent,
                onTertiary = Color.White,
                background = palette.surfaceLight,
                onBackground = InkEspresso,
                surface = palette.surfaceLight,
                onSurface = InkEspresso,
                surfaceVariant = palette.cardLight,
                onSurfaceVariant = InkMuted,
                outline = palette.primaryLight.copy(alpha = 0.35f),
                outlineVariant = palette.primaryLight.copy(alpha = 0.16f)
            )
        }
    }

    val typography = remember(fontOption) { buildAppTypography(fontOption) }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalAppPalette provides palette,
        LocalIsDarkTheme provides darkTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
