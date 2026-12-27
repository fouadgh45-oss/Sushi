package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val YanisushiColorScheme = darkColorScheme(
    primary = ImperialGold,
    onPrimary = ObsidianBlack,
    primaryContainer = GoldContainer,
    onPrimaryContainer = BrightGold,
    secondary = BrightGold,
    onSecondary = ObsidianBlack,
    secondaryContainer = ElevatedCardHigh,
    onSecondaryContainer = IvoryText,
    tertiary = CrimsonStamp,
    onTertiary = IvoryText,
    tertiaryContainer = CrimsonContainer,
    onTertiaryContainer = IvoryText,
    background = ObsidianBlack,
    onBackground = IvoryText,
    surface = CharcoalSurface,
    onSurface = IvoryText,
    surfaceVariant = ElevatedCard,
    onSurfaceVariant = MutedSand,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = ElevatedCard,
    surfaceContainerHigh = ElevatedCardHigh,
    surfaceContainerHighest = Color(0xFF2B2822),
    outline = HairlineBorder,
    outlineVariant = Color(0xFF221F1A),
    error = StatusCancelled,
    onError = IvoryText,
    errorContainer = CrimsonContainer,
    onErrorContainer = IvoryText
)

val YanisushiShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun YanisushiTheme(
    isArabic: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = YanisushiColorScheme,
        typography = buildTypography(isArabic),
        shapes = YanisushiShapes,
        content = content
    )
}
