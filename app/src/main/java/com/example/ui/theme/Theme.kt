package com.example.ui.theme

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ClkDarkColorScheme = darkColorScheme(
    primary = CyberCyan,
    onPrimary = CyberBlack,
    primaryContainer = CyberCyanContainer,
    onPrimaryContainer = CyberCyanBright,
    secondary = CyberMistGrey,
    onSecondary = CyberBlack,
    secondaryContainer = CyberSurfaceHigh,
    onSecondaryContainer = CyberWhite,
    tertiary = CyberCyanIce,
    onTertiary = CyberBlack,
    tertiaryContainer = CyberCyanDeep,
    onTertiaryContainer = CyberWhite,
    background = CyberBlack,
    onBackground = CyberWhite,
    surface = CyberVoid,
    onSurface = CyberWhite,
    surfaceVariant = CyberSurface,
    onSurfaceVariant = CyberSilverGrey,
    surfaceContainerLowest = CyberBlack,
    surfaceContainerLow = CyberVoid,
    surfaceContainer = CyberSurface,
    surfaceContainerHigh = CyberSurfaceElevated,
    surfaceContainerHighest = CyberSurfaceHigh,
    outline = CyberBorderGrey,
    outlineVariant = CyberSteelGrey,
    error = CyberWhite,
    onError = CyberBlack,
)

val ClkShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
    medium = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp),
    large = CutCornerShape(topStart = 18.dp, bottomEnd = 18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun ClkTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ClkDarkColorScheme,
        typography = ClkTypography,
        shapes = ClkShapes,
        content = content,
    )
}
