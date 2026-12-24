package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val JanSevaColorScheme = lightColorScheme(
    primary = SaffronPrimary,
    onPrimary = CrispWhite,
    primaryContainer = SaffronLight,
    onPrimaryContainer = SaffronDeep,
    secondary = RoyalNavy,
    onSecondary = CrispWhite,
    secondaryContainer = RoyalNavySoft,
    onSecondaryContainer = RoyalNavy,
    tertiary = EmeraldAccent,
    onTertiary = CrispWhite,
    tertiaryContainer = EmeraldLight,
    onTertiaryContainer = EmeraldDeep,
    background = WarmIvory,
    onBackground = InkPrimary,
    surface = CrispWhite,
    onSurface = InkPrimary,
    surfaceVariant = CoolMist,
    onSurfaceVariant = InkSecondary,
    outline = HairlineBorder,
    outlineVariant = HairlineBorder,
    error = StatusError,
    onError = CrispWhite,
    errorContainer = StatusErrorLight,
    onErrorContainer = StatusError
)

private val JanSevaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun JanSevaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = JanSevaColorScheme,
        typography = JanSevaTypography,
        shapes = JanSevaShapes,
        content = content
    )
}
