package com.kmp.imagegeneratorapp.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val GeniPicColorScheme = lightColorScheme(
    primary = GeniPicColors.Primary,
    onPrimary = GeniPicColors.OnPrimary,
    primaryContainer = GeniPicColors.Primary.copy(alpha = 0.12f),
    onPrimaryContainer = GeniPicColors.Primary,
    secondary = GeniPicColors.Purple,
    onSecondary = GeniPicColors.OnPurple,
    secondaryContainer = GeniPicColors.Purple.copy(alpha = 0.12f),
    onSecondaryContainer = GeniPicColors.Purple,
    background = GeniPicColors.Background,
    onBackground = GeniPicColors.OnSurface,
    surface = GeniPicColors.Surface,
    onSurface = GeniPicColors.OnSurface,
    surfaceVariant = GeniPicColors.Gray5,
    onSurfaceVariant = GeniPicColors.Gray2,
    outline = GeniPicColors.Gray5,
    outlineVariant = GeniPicColors.Divider,
    error = androidx.compose.ui.graphics.Color(0xFFB3261E),
    onError = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
    surfaceContainer = GeniPicColors.Surface,
    surfaceContainerHigh = GeniPicColors.Surface,
    surfaceContainerLow = GeniPicColors.Surface,
)

val GeniPicShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun GeniPicTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GeniPicColorScheme,
        typography = rememberGeniPicTypography(),
        shapes = GeniPicShapes,
        content = content,
    )
}
