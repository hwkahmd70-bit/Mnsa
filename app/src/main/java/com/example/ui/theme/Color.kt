package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Unified Dark Mode: Obsidian Black + Cosmic Royal Purple + Metallic Gold
val CosmicBlack = Color(0xFF0A0016)
val ObsidianPurple = Color(0xFF13002B)
val RoyalPurpleDeep = Color(0xFF1E0045)
val RoyalPurpleDark = Color(0xFF2B0060)
val RoyalPurplePrimary = Color(0xFF470091)
val RoyalPurpleMid = Color(0xFF5D01A9)
val RoyalPurpleVivid = Color(0xFF8322DE)
val RoyalPurpleGlow = Color(0xFFAE52FF)
val RoyalPurpleSoft = Color(0xFF2C1054)
val RoyalPurplePillBg = Color(0xFF260A4A)

// Dark Glass Card Surfaces (zero harsh white cards!)
val DarkGlassSurface = Color(0xFF1C0638)
val DarkGlassCard = Color(0xFF230A45)
val DarkGlassElevated = Color(0xFF2E0F59)
val DarkInputBg = Color(0xFF14022B)
val DarkPurpleBorder = Color(0xFF6B28B5)
val DarkPurpleBorderBright = Color(0xFF9F4DFF)

// Legacy aliases mapped to unified Dark Mode palette
val RoyalNavyDeep = RoyalPurpleDeep
val RoyalNavyMidnight = ObsidianPurple
val RoyalNavyPrimary = RoyalPurpleDark
val RoyalNavyCard = DarkGlassCard
val RoyalNavyElevated = DarkGlassElevated
val RoyalNavyBorder = DarkPurpleBorder

// Gleaming Metallic Gold accents
val GoldHighlight = Color(0xFFFFEA9A)
val GoldLight = Color(0xFFF8D05B)
val GoldPrimary = Color(0xFFE4AE2F)
val GoldDeep = Color(0xFFA97510)
val GoldBorder = Color(0xFFDDA832)
val GoldSoftContainer = Color(0xFF3A245C)
val GoldOnLightContainer = Color(0xFF311F00)
val OnGold = Color(0xFF241000)

// Text & Surface tokens (high contrast on Dark Mode!)
val PureWhite = Color(0xFFFFFFFF)
val SoftAlabaster = ObsidianPurple
val LavenderSurface = DarkGlassSurface
val LavenderBorder = DarkPurpleBorder
val SlateSurface = DarkGlassElevated
val SlateMuted = Color(0xFFCBB6EB)
val PurpleInk = PureWhite
val NavyInk = PureWhite
val SoftTextOnNavy = Color(0xFFEDE4FF)
val MutedTextOnNavy = Color(0xFFCBB6EB)

// Semantic feedback colors tuned for Dark Mode legibility
val SuccessGreen = Color(0xFF34D399)
val SuccessContainer = Color(0xFF0E3D2C)
val OnSuccessContainer = Color(0xFFA7F3D0)
val WarningAmber = Color(0xFFFBBF24)
val WarningContainer = Color(0xFF422C00)
val OnWarningContainer = Color(0xFFFDE68A)
val ErrorCrimson = Color(0xFFFB7185)
val ErrorSoftContainer = Color(0xFF4A1221)
val OnErrorContainer = Color(0xFFFFCDD6)

// Subject icon accent palette (vibrant against dark royal glass)
val SubjectBlue = Color(0xFF3B82F6)
val SubjectIndigo = Color(0xFF818CF8)
val SubjectCrimson = Color(0xFFF43F5E)
val SubjectCyan = Color(0xFF38BDF8)
val SubjectTeal = Color(0xFF2DD4BF)
val SubjectAmber = Color(0xFFFBBF24)
val SubjectEmerald = Color(0xFF4ADE80)
val SubjectPurple = Color(0xFFC084FC)

// Shared luxury Dark Mode gradients
val CosmicBackgroundBrush: Brush = Brush.verticalGradient(
    colors = listOf(CosmicBlack, ObsidianPurple, RoyalPurpleDeep, ObsidianPurple)
)

val RoyalBackgroundBrush: Brush = Brush.verticalGradient(
    colors = listOf(CosmicBlack, RoyalPurpleDeep, RoyalPurpleDark)
)

// Redirect legacy brush name directly to unified Dark Cosmic backdrop
val LightLavenderBackgroundBrush: Brush = CosmicBackgroundBrush

val RoyalHeaderBrush: Brush = Brush.verticalGradient(
    colors = listOf(Color(0xFF1A003D), Color(0xFF380273), Color(0xFF56089E))
)

val RoyalBottomBarBrush: Brush = Brush.horizontalGradient(
    colors = listOf(Color(0xFF14002E), Color(0xFF2E0066), Color(0xFF14002E))
)

val RoyalTileBrush: Brush = Brush.verticalGradient(
    colors = listOf(Color(0xFF3D0A7A), Color(0xFF200442))
)

val DarkGlassCardBrush: Brush = Brush.verticalGradient(
    colors = listOf(Color(0xFF2B0B54), Color(0xFF1A0436))
)

val RoyalPillHeaderBrush: Brush = Brush.horizontalGradient(
    colors = listOf(Color(0xFF7B16CC), Color(0xFF3F0085))
)

val GoldMetallicBrush: Brush = Brush.horizontalGradient(
    colors = listOf(GoldDeep, GoldPrimary, GoldHighlight, GoldPrimary, GoldDeep)
)

val GoldPillBrush: Brush = Brush.verticalGradient(
    colors = listOf(GoldHighlight, GoldPrimary, GoldDeep)
)

val GoldBorderBrush: Brush = Brush.linearGradient(
    colors = listOf(GoldHighlight, GoldPrimary.copy(alpha = 0.78f), RoyalPurpleGlow.copy(alpha = 0.9f))
)

val PurpleGlowBorderBrush: Brush = Brush.linearGradient(
    colors = listOf(Color(0xFFAE52FF), Color(0xFF6B1EC2), GoldPrimary.copy(alpha = 0.65f))
)

val GooglePillBrush: Brush = Brush.verticalGradient(
    colors = listOf(Color(0xFFFFFFFF), Color(0xFFE7DAFF))
)
