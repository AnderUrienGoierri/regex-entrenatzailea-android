package com.example.regexentrenatzailea.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val LocalAppColors = staticCompositionLocalOf { DarkAppColors }

private val Regex101DarkScheme = darkColorScheme(
    primary = DarkAppColors.accentBlue,
    onPrimary = Color(0xFF0A192F),
    primaryContainer = DarkAppColors.topBar,
    onPrimaryContainer = DarkAppColors.topBarText,
    secondary = DarkAppColors.accentCyan,
    onSecondary = Color(0xFF0A192F),
    secondaryContainer = DarkAppColors.surfaceElevated,
    onSecondaryContainer = DarkAppColors.textPrimary,
    tertiary = DarkAppColors.groupPurple,
    background = DarkAppColors.bg,
    onBackground = DarkAppColors.textPrimary,
    surface = DarkAppColors.surface,
    onSurface = DarkAppColors.textPrimary,
    surfaceVariant = DarkAppColors.surfaceElevated,
    onSurfaceVariant = DarkAppColors.textSecondary,
    outline = DarkAppColors.border,
    error = DarkAppColors.errorRed,
    onError = Color.White,
    errorContainer = DarkAppColors.errorRedBg,
    onErrorContainer = DarkAppColors.errorRed
)

private val Regex101LightScheme = lightColorScheme(
    primary = LightAppColors.accentBlue,
    onPrimary = Color.White,
    primaryContainer = LightAppColors.topBar,
    onPrimaryContainer = LightAppColors.topBarText,
    secondary = LightAppColors.accentCyan,
    onSecondary = Color.White,
    secondaryContainer = LightAppColors.surfaceElevated,
    onSecondaryContainer = LightAppColors.textPrimary,
    tertiary = LightAppColors.groupPurple,
    background = LightAppColors.bg,
    onBackground = LightAppColors.textPrimary,
    surface = LightAppColors.surface,
    onSurface = LightAppColors.textPrimary,
    surfaceVariant = LightAppColors.surfaceElevated,
    onSurfaceVariant = LightAppColors.textSecondary,
    outline = LightAppColors.border,
    error = LightAppColors.errorRed,
    onError = Color.White,
    errorContainer = LightAppColors.errorRedBg,
    onErrorContainer = LightAppColors.errorRed
)

@Composable
fun RegexEntrenatzaileaTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val appColors = if (darkTheme) DarkAppColors else LightAppColors
    val colorScheme = if (darkTheme) Regex101DarkScheme else Regex101LightScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
