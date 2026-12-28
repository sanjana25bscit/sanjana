package com.needora.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = ReliefTealPrimaryLight,
    onPrimary = ReliefTealOnPrimaryLight,
    primaryContainer = ReliefTealContainerLight,
    onPrimaryContainer = ReliefTealOnContainerLight,
    secondary = CompassionCoralSecondaryLight,
    onSecondary = CompassionCoralOnSecondaryLight,
    secondaryContainer = CompassionCoralContainerLight,
    onSecondaryContainer = CompassionCoralOnContainerLight,
    tertiary = ReliefSlateTertiaryLight,
    background = SurfaceMistLight,
    surface = SurfaceMistLight,
    surfaceVariant = SurfaceVariantMistLight,
    onBackground = OnSurfaceLight,
    onSurface = OnSurfaceLight,
    onSurfaceVariant = OnSurfaceVariantLight
)

private val DarkColors = darkColorScheme(
    primary = ReliefTealPrimaryDark,
    onPrimary = ReliefTealOnPrimaryDark,
    primaryContainer = ReliefTealContainerDark,
    onPrimaryContainer = ReliefTealOnContainerDark,
    secondary = CompassionCoralSecondaryDark,
    onSecondary = CompassionCoralOnSecondaryDark,
    secondaryContainer = CompassionCoralContainerDark,
    onSecondaryContainer = CompassionCoralOnContainerDark,
    background = SurfaceSlateDark,
    surface = SurfaceSlateDark,
    surfaceVariant = SurfaceVariantSlateDark,
    onBackground = OnSurfaceDark,
    onSurface = OnSurfaceDark,
    onSurfaceVariant = OnSurfaceVariantDark
)

@Composable
fun NeedoraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NeedoraTypography,
        shapes = NeedoraShapes,
        content = content
    )
}
