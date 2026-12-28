package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val RoyalPurpleDarkColorScheme = darkColorScheme(
    primary = RoyalPurpleVivid,
    onPrimary = PureWhite,
    primaryContainer = RoyalPurpleSoft,
    onPrimaryContainer = GoldHighlight,
    secondary = GoldPrimary,
    onSecondary = OnGold,
    secondaryContainer = GoldSoftContainer,
    onSecondaryContainer = GoldHighlight,
    tertiary = RoyalPurpleGlow,
    onTertiary = PureWhite,
    background = ObsidianPurple,
    onBackground = PureWhite,
    surface = DarkGlassSurface,
    onSurface = PureWhite,
    surfaceVariant = DarkGlassCard,
    onSurfaceVariant = SlateMuted,
    surfaceContainerLowest = CosmicBlack,
    surfaceContainerLow = ObsidianPurple,
    surfaceContainer = DarkGlassSurface,
    surfaceContainerHigh = DarkGlassCard,
    surfaceContainerHighest = DarkGlassElevated,
    outline = DarkPurpleBorder,
    outlineVariant = DarkPurpleBorder.copy(alpha = 0.55f),
    error = ErrorCrimson,
    onError = PureWhite,
    errorContainer = ErrorSoftContainer,
    onErrorContainer = OnErrorContainer,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun SyrianExamsTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = RoyalPurpleDarkColorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content,
        )
    }
}
