package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AsanDarkColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = PureWhite,
    primaryContainer = CrimsonContainer,
    onPrimaryContainer = CrimsonBright,
    secondary = SoftSteel,
    onSecondary = ObsidianBlack,
    secondaryContainer = GraphiteElevated,
    onSecondaryContainer = SoftSteel,
    tertiary = CrimsonBright,
    onTertiary = PureWhite,
    background = ObsidianBlack,
    onBackground = SoftSteel,
    surface = VoidSurface,
    onSurface = SoftSteel,
    surfaceVariant = CarbonCard,
    onSurfaceVariant = MutedSlate,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = VoidSurface,
    surfaceContainer = CarbonCard,
    surfaceContainerHigh = GraphiteElevated,
    outline = HairlineBorder,
    outlineVariant = CrimsonBorder,
    error = CrimsonBright,
    onError = PureWhite,
)

private val AsanShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AsanVpnTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = AsanDarkColorScheme,
        typography = AsanTypography,
        shapes = AsanShapes,
        content = content,
    )
}
