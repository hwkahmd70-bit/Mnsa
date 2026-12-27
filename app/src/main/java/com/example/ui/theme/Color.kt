package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Royal Navy & Metallic Gold Identity
val RoyalNavyDeep = Color(0xFF031A3C)
val RoyalNavyMidnight = Color(0xFF061533)
val RoyalNavyPrimary = Color(0xFF0A204A)
val RoyalNavyCard = Color(0xFF0E2656)
val RoyalNavyElevated = Color(0xFF15326C)
val RoyalNavyBorder = Color(0xFF203E78)

val GoldHighlight = Color(0xFFF9E28C)
val GoldLight = Color(0xFFF3CF65)
val GoldPrimary = Color(0xFFD9A936)
val GoldDeep = Color(0xFFA67818)
val GoldBorder = Color(0xFFC99B2E)
val GoldSoftContainer = Color(0xFF2A2417)
val GoldOnLightContainer = Color(0xFFFEF6DD)
val OnGold = Color(0xFF1F1600)

val PureWhite = Color(0xFFFFFFFF)
val SoftAlabaster = Color(0xFFF3F6FC)
val SlateSurface = Color(0xFFE7EDF7)
val SlateMuted = Color(0xFF64748B)
val NavyInk = Color(0xFF0B1F48)
val SoftTextOnNavy = Color(0xFFD4DFF2)
val MutedTextOnNavy = Color(0xFF9BB0D3)

// Semantic feedback colors
val SuccessGreen = Color(0xFF1E9E63)
val SuccessContainer = Color(0xFFD7F5E6)
val OnSuccessContainer = Color(0xFF094429)
val WarningAmber = Color(0xFFF0B429)
val WarningContainer = Color(0xFFFEF3C7)
val OnWarningContainer = Color(0xFF724B00)
val ErrorCrimson = Color(0xFFD93848)
val ErrorSoftContainer = Color(0xFFFCE2E5)
val OnErrorContainer = Color(0xFF6E121B)

// Reusable subject badge accent palette (keeps subject list crisp & scannable like the reference)
val SubjectBlue = Color(0xFF1D6CE0)
val SubjectIndigo = Color(0xFF4F46E5)
val SubjectCrimson = Color(0xFFDC2626)
val SubjectCyan = Color(0xFF0284C7)
val SubjectTeal = Color(0xFF0D9488)
val SubjectAmber = Color(0xFFD97706)
val SubjectEmerald = Color(0xFF16A34A)
val SubjectPurple = Color(0xFF7C3AED)

// Shared luxury gradients
val RoyalBackgroundBrush: Brush = Brush.verticalGradient(
    colors = listOf(RoyalNavyDeep, RoyalNavyPrimary, RoyalNavyMidnight)
)

val RoyalHeaderBrush: Brush = Brush.verticalGradient(
    colors = listOf(RoyalNavyDeep, RoyalNavyPrimary, RoyalNavyCard)
)

val RoyalTileBrush: Brush = Brush.verticalGradient(
    colors = listOf(Color(0xFF122C63), Color(0xFF0A1D44))
)

val GoldMetallicBrush: Brush = Brush.horizontalGradient(
    colors = listOf(GoldDeep, GoldPrimary, GoldHighlight, GoldPrimary, GoldDeep)
)

val GoldPillBrush: Brush = Brush.verticalGradient(
    colors = listOf(GoldHighlight, GoldPrimary, GoldDeep)
)

val GoldBorderBrush: Brush = Brush.linearGradient(
    colors = listOf(GoldHighlight.copy(alpha = 0.85f), GoldPrimary.copy(alpha = 0.5f), GoldDeep.copy(alpha = 0.8f))
)
