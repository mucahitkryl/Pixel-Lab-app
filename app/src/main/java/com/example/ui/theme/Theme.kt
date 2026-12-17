package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = CobaltOnPrimary,
    primaryContainer = CobaltPrimaryContainer,
    onPrimaryContainer = CobaltOnPrimaryContainer,
    secondary = OpticalCyanSecondary,
    onSecondary = OpticalCyanOnSecondary,
    secondaryContainer = OpticalCyanContainer,
    onSecondaryContainer = OpticalCyanOnSecondaryContainer,
    tertiary = SpectralAmberTertiary,
    onTertiary = SpectralAmberOnTertiary,
    tertiaryContainer = SpectralAmberContainer,
    onTertiaryContainer = SpectralAmberOnTertiaryContainer,
    error = LabErrorLight,
    onError = LabOnErrorLight,
    errorContainer = LabErrorContainerLight,
    onErrorContainer = LabOnErrorContainerLight,
    background = LabBackgroundLight,
    onBackground = LabOnBackgroundLight,
    surface = LabSurfaceLight,
    onSurface = LabOnSurfaceLight,
    surfaceVariant = LabSurfaceVariantLight,
    onSurfaceVariant = LabOnSurfaceVariantLight,
    outline = LabOutlineLight,
    outlineVariant = LabOutlineVariantLight,
    surfaceContainerLowest = LabSurfaceContainerLowestLight,
    surfaceContainerLow = LabSurfaceContainerLowLight,
    surfaceContainer = LabSurfaceContainerLight,
    surfaceContainerHigh = LabSurfaceContainerHighLight,
    surfaceContainerHighest = LabSurfaceContainerHighestLight
)

private val DarkColorScheme = darkColorScheme(
    primary = CobaltPrimaryDark,
    onPrimary = CobaltOnPrimaryDark,
    primaryContainer = CobaltPrimaryContainerDark,
    onPrimaryContainer = CobaltOnPrimaryContainerDark,
    secondary = OpticalCyanSecondaryDark,
    onSecondary = OpticalCyanOnSecondaryDark,
    secondaryContainer = OpticalCyanContainerDark,
    onSecondaryContainer = OpticalCyanOnSecondaryContainerDark,
    tertiary = SpectralAmberTertiaryDark,
    onTertiary = SpectralAmberOnTertiaryDark,
    tertiaryContainer = SpectralAmberContainerDark,
    onTertiaryContainer = SpectralAmberOnTertiaryContainerDark,
    error = LabErrorDark,
    onError = LabOnErrorDark,
    errorContainer = LabErrorContainerDark,
    onErrorContainer = LabOnErrorContainerDark,
    background = LabBackgroundDark,
    onBackground = LabOnBackgroundDark,
    surface = LabSurfaceDark,
    onSurface = LabOnSurfaceDark,
    surfaceVariant = LabSurfaceVariantDark,
    onSurfaceVariant = LabOnSurfaceVariantDark,
    outline = LabOutlineDark,
    outlineVariant = LabOutlineVariantDark,
    surfaceContainerLowest = LabSurfaceContainerLowestDark,
    surfaceContainerLow = LabSurfaceContainerLowDark,
    surfaceContainer = LabSurfaceContainerDark,
    surfaceContainerHigh = LabSurfaceContainerHighDark,
    surfaceContainerHighest = LabSurfaceContainerHighestDark
)

val PikselLabShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PikselLabTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PikselLabTypography,
        shapes = PikselLabShapes,
        content = content
    )
}
