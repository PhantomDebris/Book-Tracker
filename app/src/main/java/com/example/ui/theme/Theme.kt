package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/**
 * ColorScheme definitions for all supported app themes.
 */
val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = SecondaryDark,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = OnSecondaryContainerDark,
    tertiary = TertiaryDark,
    onTertiary = OnTertiaryDark,
    tertiaryContainer = TertiaryContainerDark,
    onTertiaryContainer = OnTertiaryContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark
)

val LightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = OnPrimaryLight,
    primaryContainer = PrimaryContainerLight,
    onPrimaryContainer = OnPrimaryContainerLight,
    secondary = SecondaryLight,
    onSecondary = OnSecondaryLight,
    secondaryContainer = SecondaryContainerLight,
    onSecondaryContainer = OnSecondaryContainerLight,
    tertiary = TertiaryLight,
    onTertiary = OnTertiaryLight,
    tertiaryContainer = TertiaryContainerLight,
    onTertiaryContainer = OnTertiaryContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight
)

val MidnightIndigoColorScheme = darkColorScheme(
    primary = PrimaryMidnight,
    onPrimary = OnPrimaryMidnight,
    primaryContainer = PrimaryContainerMidnight,
    onPrimaryContainer = OnPrimaryContainerMidnight,
    secondary = SecondaryMidnight,
    onSecondary = OnSecondaryMidnight,
    secondaryContainer = SecondaryContainerMidnight,
    onSecondaryContainer = OnSecondaryContainerMidnight,
    tertiary = TertiaryMidnight,
    onTertiary = OnTertiaryMidnight,
    tertiaryContainer = TertiaryContainerMidnight,
    onTertiaryContainer = OnTertiaryContainerMidnight,
    background = BackgroundMidnight,
    onBackground = OnBackgroundMidnight,
    surface = SurfaceMidnight,
    onSurface = OnSurfaceMidnight,
    surfaceVariant = SurfaceVariantMidnight,
    onSurfaceVariant = OnSurfaceVariantMidnight,
    outline = OutlineMidnight,
    outlineVariant = OutlineVariantMidnight,
    error = ErrorMidnight,
    onError = OnErrorMidnight,
    errorContainer = ErrorContainerMidnight,
    onErrorContainer = OnErrorContainerMidnight
)

val BordeauxVelvetColorScheme = darkColorScheme(
    primary = PrimaryBordeaux,
    onPrimary = OnPrimaryBordeaux,
    primaryContainer = PrimaryContainerBordeaux,
    onPrimaryContainer = OnPrimaryContainerBordeaux,
    secondary = SecondaryBordeaux,
    onSecondary = OnSecondaryBordeaux,
    secondaryContainer = SecondaryContainerBordeaux,
    onSecondaryContainer = OnSecondaryContainerBordeaux,
    tertiary = TertiaryBordeaux,
    onTertiary = OnTertiaryBordeaux,
    tertiaryContainer = TertiaryContainerBordeaux,
    onTertiaryContainer = OnTertiaryContainerBordeaux,
    background = BackgroundBordeaux,
    onBackground = OnBackgroundBordeaux,
    surface = SurfaceBordeaux,
    onSurface = OnSurfaceBordeaux,
    surfaceVariant = SurfaceVariantBordeaux,
    onSurfaceVariant = OnSurfaceVariantBordeaux,
    outline = OutlineBordeaux,
    outlineVariant = OutlineVariantBordeaux,
    error = ErrorBordeaux,
    onError = OnErrorBordeaux,
    errorContainer = ErrorContainerBordeaux,
    onErrorContainer = OnErrorContainerBordeaux
)

val SepiaColorScheme = lightColorScheme(
    primary = PrimarySepia,
    onPrimary = OnPrimarySepia,
    primaryContainer = PrimaryContainerSepia,
    onPrimaryContainer = OnPrimaryContainerSepia,
    secondary = SecondarySepia,
    onSecondary = OnSecondarySepia,
    secondaryContainer = SecondaryContainerSepia,
    onSecondaryContainer = OnSecondaryContainerSepia,
    tertiary = TertiarySepia,
    onTertiary = OnTertiarySepia,
    tertiaryContainer = TertiaryContainerSepia,
    onTertiaryContainer = OnTertiaryContainerSepia,
    background = BackgroundSepia,
    onBackground = OnBackgroundSepia,
    surface = SurfaceSepia,
    onSurface = OnSurfaceSepia,
    surfaceVariant = SurfaceVariantSepia,
    onSurfaceVariant = OnSurfaceVariantSepia,
    outline = OutlineSepia,
    outlineVariant = OutlineVariantSepia,
    error = ErrorSepia,
    onError = OnErrorSepia,
    errorContainer = ErrorContainerSepia,
    onErrorContainer = OnErrorContainerSepia
)

/**
 * State object provided via CompositionLocal to access theme info down the Compose tree.
 */
data class AppThemeState(
    val mode: AppThemeMode = AppThemeMode.MIDNIGHT_INDIGO,
    val isDark: Boolean = true,
    val useDynamicColor: Boolean = false
)

val LocalAppTheme = compositionLocalOf { AppThemeState() }
val LocalThemeController = staticCompositionLocalOf<(AppThemeMode) -> Unit> { {} }

/**
 * Primary Theme Provider for the application.
 */
@Composable
fun BookTrackerThemeProvider(
    themeMode: AppThemeMode = AppThemeMode.MIDNIGHT_INDIGO,
    dynamicColor: Boolean = false,
    onThemeChange: (AppThemeMode) -> Unit = {},
    content: @Composable () -> Unit
) {
    val systemInDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> systemInDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.MIDNIGHT_INDIGO -> true
        AppThemeMode.BORDEAUX_VELVET -> true
        AppThemeMode.DARK -> true
        AppThemeMode.SEPIA -> false
    }

    val context = LocalContext.current
    val colorScheme: ColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        themeMode == AppThemeMode.MIDNIGHT_INDIGO -> MidnightIndigoColorScheme
        themeMode == AppThemeMode.BORDEAUX_VELVET -> BordeauxVelvetColorScheme
        themeMode == AppThemeMode.SEPIA -> SepiaColorScheme
        themeMode == AppThemeMode.DARK -> DarkColorScheme
        themeMode == AppThemeMode.LIGHT -> LightColorScheme
        else -> if (systemInDark) MidnightIndigoColorScheme else LightColorScheme
    }

    val themeState = AppThemeState(
        mode = themeMode,
        isDark = isDark,
        useDynamicColor = dynamicColor
    )

    CompositionLocalProvider(
        LocalAppTheme provides themeState,
        LocalThemeController provides onThemeChange
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

/**
 * Backward compatibility alias for BookTrackerTheme.
 */
@Composable
fun BookTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    BookTrackerThemeProvider(
        themeMode = if (darkTheme) AppThemeMode.MIDNIGHT_INDIGO else AppThemeMode.LIGHT,
        dynamicColor = dynamicColor,
        content = content
    )
}
