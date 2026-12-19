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
    primary = ForestPrimary,
    onPrimary = ForestOnPrimary,
    primaryContainer = SagePrimaryContainer,
    onPrimaryContainer = ForestOnPrimaryContainer,
    secondary = MossSecondary,
    onSecondary = MossOnSecondary,
    secondaryContainer = LinenSecondaryContainer,
    onSecondaryContainer = EarthOnSecondaryContainer,
    tertiary = TerracottaTertiary,
    onTertiary = TerracottaOnTertiary,
    tertiaryContainer = SunriseTertiaryContainer,
    onTertiaryContainer = SunriseOnTertiaryContainer,
    background = IvoryBackground,
    onBackground = CharcoalOnBackground,
    surface = WarmSurface,
    onSurface = CharcoalOnBackground,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = MutedOnSurfaceVariant,
    surfaceContainerLow = WarmSurfaceContainerLow,
    surfaceContainer = WarmSurfaceContainer,
    surfaceContainerHigh = WarmSurfaceContainerHigh,
    outline = SoftOutline,
    outlineVariant = SoftOutlineVariant,
    error = ErrorRed,
    errorContainer = ErrorContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkSagePrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkForestContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkMossSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkLinenContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTerracottaTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkSunriseContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = MidnightPineBackground,
    onBackground = MistOnBackground,
    surface = DeepMossSurface,
    onSurface = MistOnBackground,
    surfaceVariant = DeepMossSurfaceVariant,
    onSurfaceVariant = DarkMutedOnSurfaceVariant,
    surfaceContainerLow = DeepMossSurfaceContainerLow,
    surfaceContainer = DeepMossSurfaceContainer,
    surfaceContainerHigh = DeepMossSurfaceContainerHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

val YogaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun YogaLifeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = YogaTypography,
        shapes = YogaShapes,
        content = content
    )
}
