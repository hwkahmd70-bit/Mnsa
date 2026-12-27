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

private val RoyalNavyColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = OnGold,
    primaryContainer = RoyalNavyElevated,
    onPrimaryContainer = GoldHighlight,
    secondary = GoldLight,
    onSecondary = OnGold,
    secondaryContainer = GoldSoftContainer,
    onSecondaryContainer = GoldHighlight,
    tertiary = SubjectBlue,
    onTertiary = PureWhite,
    background = RoyalNavyDeep,
    onBackground = PureWhite,
    surface = RoyalNavyPrimary,
    onSurface = PureWhite,
    surfaceVariant = RoyalNavyCard,
    onSurfaceVariant = SoftTextOnNavy,
    surfaceContainerLowest = RoyalNavyCard,
    surfaceContainerLow = RoyalNavyPrimary,
    surfaceContainer = RoyalNavyElevated,
    surfaceContainerHigh = ColorTokens.NavyContainerHigh,
    surfaceContainerHighest = RoyalNavyBorder,
    outline = GoldBorder,
    outlineVariant = RoyalNavyBorder,
    error = ErrorCrimson,
    onError = PureWhite,
    errorContainer = ErrorSoftContainer,
    onErrorContainer = OnErrorContainer,
)

private object ColorTokens {
    val NavyContainerHigh = androidx.compose.ui.graphics.Color(0xFF1A3A7A)
}

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SyrianExamsTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = RoyalNavyColorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content,
        )
    }
}
