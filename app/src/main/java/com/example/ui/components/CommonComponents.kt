package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DifficultyLevel
import com.example.data.StudyTrack
import com.example.ui.theme.DarkGlassCard
import com.example.ui.theme.DarkGlassElevated
import com.example.ui.theme.DarkGlassSurface
import com.example.ui.theme.DarkPurpleBorder
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorSoftContainer
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldMetallicBrush
import com.example.ui.theme.GoldOnLightContainer
import com.example.ui.theme.GoldPillBrush
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LavenderBorder
import com.example.ui.theme.MutedTextOnNavy
import com.example.ui.theme.OnErrorContainer
import com.example.ui.theme.OnGold
import com.example.ui.theme.OnSuccessContainer
import com.example.ui.theme.OnWarningContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleGlowBorderBrush
import com.example.ui.theme.PurpleInk
import com.example.ui.theme.RoyalHeaderBrush
import com.example.ui.theme.RoyalPurpleDark
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.RoyalPurplePillBg
import com.example.ui.theme.RoyalPurplePrimary
import com.example.ui.theme.RoyalPurpleSoft
import com.example.ui.theme.RoyalPurpleVivid
import com.example.ui.theme.RoyalTileBrush
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftAlabaster
import com.example.ui.theme.SoftTextOnNavy
import com.example.ui.theme.SubjectAmber
import com.example.ui.theme.SubjectBlue
import com.example.ui.theme.SubjectCrimson
import com.example.ui.theme.SubjectCyan
import com.example.ui.theme.SubjectEmerald
import com.example.ui.theme.SubjectIndigo
import com.example.ui.theme.SubjectPurple
import com.example.ui.theme.SubjectTeal
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningContainer
import java.util.Locale

fun formatDurationSeconds(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

fun formatDurationSeconds(totalSeconds: Long): String = formatDurationSeconds(totalSeconds.toInt())

fun subjectIconForKey(key: String): ImageVector = when (key.lowercase()) {
    "math" -> Icons.Outlined.Calculate
    "physics" -> Icons.Rounded.Bolt
    "chemistry" -> Icons.Outlined.Science
    "biology", "science" -> Icons.Outlined.Biotech
    "arabic" -> Icons.Outlined.MenuBook
    "english", "french" -> Icons.Outlined.Translate
    "philosophy" -> Icons.Outlined.Psychology
    "history" -> Icons.Rounded.HistoryEdu
    "geography" -> Icons.Outlined.Public
    "national" -> Icons.Outlined.AccountBalance
    else -> Icons.Rounded.School
}

fun subjectAccentColor(key: String): Color = when (key.lowercase()) {
    "math" -> SubjectBlue
    "physics" -> SubjectPurple
    "chemistry" -> SubjectCyan
    "biology", "science" -> SubjectTeal
    "arabic" -> SubjectAmber
    "english" -> SubjectCrimson
    "french" -> SubjectIndigo
    "philosophy" -> SubjectPurple
    "history" -> Color(0xFFB4833E)
    "geography" -> SubjectEmerald
    "national" -> SubjectIndigo
    else -> RoyalPurplePrimary
}

@Composable
fun MetallicGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 52.dp,
    shape: Shape = RoundedCornerShape(16.dp),
    testTag: String? = null,
) {
    val activeModifier = if (testTag != null) modifier.testTag(testTag) else modifier
    val gradient = if (enabled) {
        GoldMetallicBrush
    } else {
        Brush.horizontalGradient(listOf(MutedTextOnNavy.copy(alpha = 0.5f), MutedTextOnNavy.copy(alpha = 0.5f)))
    }
    Box(
        modifier = activeModifier
            .heightIn(min = height)
            .shadow(
                elevation = if (enabled) 10.dp else 0.dp,
                shape = shape,
                ambientColor = GoldPrimary.copy(alpha = 0.35f),
                spotColor = GoldPrimary.copy(alpha = 0.5f),
            )
            .clip(shape)
            .background(gradient)
            .border(
                width = 1.dp,
                color = if (enabled) GoldHighlight.copy(alpha = 0.85f) else Color.Transparent,
                shape = shape,
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) OnGold else PureWhite.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (enabled) OnGold else PureWhite.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun RoyalPurpleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 50.dp,
    shape: Shape = RoundedCornerShape(16.dp),
    testTag: String? = null,
) {
    val activeModifier = if (testTag != null) modifier.testTag(testTag) else modifier
    Box(
        modifier = activeModifier
            .heightIn(min = height)
            .shadow(
                elevation = if (enabled) 8.dp else 0.dp,
                shape = shape,
                spotColor = RoyalPurpleVivid.copy(alpha = 0.4f),
            )
            .clip(shape)
            .background(if (enabled) RoyalHeaderBrush else Brush.horizontalGradient(listOf(SlateMuted, SlateMuted)))
            .border(1.dp, if (enabled) GoldLight.copy(alpha = 0.65f) else Color.Transparent, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = GoldHighlight,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = PureWhite,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun GoldPillBadge(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(50),
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(50), spotColor = GoldPrimary.copy(alpha = 0.45f))
            .clip(RoundedCornerShape(50))
            .background(GoldPillBrush),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = OnGold,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = OnGold,
            )
        }
    }
}

/** Deep Royal Purple card with luminous gold-purple border */
@Composable
fun RoyalGoldCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(22.dp),
    borderWidth: Dp = 1.2.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit,
) {
    val base = modifier
        .shadow(
            elevation = 10.dp,
            shape = shape,
            ambientColor = RoyalPurpleDeep.copy(alpha = 0.35f),
            spotColor = RoyalPurpleVivid.copy(alpha = 0.35f),
        )
        .clip(shape)
        .background(RoyalTileBrush)
        .border(
            width = borderWidth,
            brush = Brush.linearGradient(listOf(GoldHighlight.copy(alpha = 0.85f), RoyalPurpleVivid.copy(alpha = 0.7f), GoldPrimary)),
            shape = shape,
        )
    val interactive = if (onClick != null) base.clickable(onClick = onClick) else base
    Box(modifier = interactive.padding(contentPadding)) {
        content()
    }
}

/** Dark royal purple glass content card with luminous border */
@Composable
fun WhiteContentCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(20.dp),
    borderColor: Color = DarkPurpleBorder.copy(alpha = 0.7f),
    glowingPurpleBorder: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit,
) {
    val borderStroke = if (glowingPurpleBorder) {
        BorderStroke(1.5.dp, PurpleGlowBorderBrush)
    } else {
        BorderStroke(1.dp, borderColor)
    }
    Surface(
        color = DarkGlassCard,
        contentColor = PureWhite,
        shape = shape,
        shadowElevation = if (glowingPurpleBorder) 10.dp else 5.dp,
        border = borderStroke,
        modifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier,
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

/** Signature curved royal purple header with gold accent stripe used on inner screens */
@Composable
fun RoyalPageHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp), spotColor = RoyalPurpleDeep.copy(alpha = 0.55f))
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(RoyalHeaderBrush)
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(listOf(GoldPrimary.copy(alpha = 0.2f), GoldHighlight.copy(alpha = 0.85f), GoldPrimary.copy(alpha = 0.2f))),
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
            )
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite,
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldHighlight,
                    )
                }
            }
            if (trailing != null) {
                trailing()
            }
        }
    }
}

@Composable
fun EmblemLogo(
    size: Dp = 112.dp,
    modifier: Modifier = Modifier,
) {
    val preview = if (LocalInspectionMode.current) painterResource(R.drawable.ic_emblem_book_star) else null
    Box(
        modifier = modifier
            .size(size)
            .shadow(18.dp, CircleShape, spotColor = GoldPrimary.copy(alpha = 0.65f))
            .clip(CircleShape)
            .background(RoyalPurpleDeep)
            .border(2.dp, Brush.linearGradient(listOf(GoldHighlight, GoldPrimary, RoyalPurpleGlowProxy)), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (LocalInspectionMode.current && preview != null) {
            Image(
                painter = preview,
                contentDescription = stringResource(R.string.cd_app_illustration),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            AsyncImage(
                model = R.drawable.ic_emblem_book_star,
                contentDescription = stringResource(R.string.cd_app_illustration),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

private val RoyalPurpleGlowProxy = Color(0xFFAE52FF)

@Composable
fun TrackSelectorRow(
    selectedTrack: StudyTrack,
    onSelectTrack: (StudyTrack) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StudyTrack.entries.forEach { track ->
            val selected = track == selectedTrack
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (selected) GoldPillBrush else Brush.horizontalGradient(
                            listOf(DarkGlassCard, DarkGlassElevated)
                        )
                    )
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) GoldHighlight else DarkPurpleBorder.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(50),
                    )
                    .clickable { onSelectTrack(track) }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("track_chip_${track.code}"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = track.labelAr,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    ),
                    color = if (selected) OnGold else SoftTextOnNavy,
                )
            }
        }
    }
}

@Composable
fun DifficultyBadge(
    difficultyCode: String,
    lightSurface: Boolean = false,
) {
    val level = DifficultyLevel.fromCode(difficultyCode)
    val (bg, fg) = when (level) {
        DifficultyLevel.EASY -> SuccessContainer to OnSuccessContainer
        DifficultyLevel.MEDIUM -> WarningContainer to OnWarningContainer
        DifficultyLevel.HARD -> ErrorSoftContainer to OnErrorContainer
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(0.6.dp, fg.copy(alpha = 0.3f)),
    ) {
        Text(
            text = level.labelAr,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun TrackBadge(
    trackCode: String,
    onLightSurface: Boolean = false,
) {
    val track = StudyTrack.fromCode(trackCode)
    Surface(
        color = RoyalPurpleSoft,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(0.6.dp, GoldBorder.copy(alpha = 0.65f)),
    ) {
        Text(
            text = track.shortLabelAr,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = GoldHighlight,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun SubjectIconTile(
    iconKey: String,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier,
) {
    val accent = subjectAccentColor(iconKey)
    Box(
        modifier = modifier
            .size(size)
            .shadow(6.dp, RoundedCornerShape(14.dp), spotColor = accent.copy(alpha = 0.45f))
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    listOf(accent.copy(alpha = 0.28f), DarkGlassSurface)
                )
            )
            .border(1.3.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = subjectIconForKey(iconKey),
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(size * 0.58f),
        )
    }
}

@Composable
fun RoyalSectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onDarkSurface: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(width = 4.dp, height = 20.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(GoldPillBrush),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = PureWhite,
            )
        }
        if (actionLabel != null && onAction != null) {
            TextButton(
                onClick = onAction,
                colors = ButtonDefaults.textButtonColors(contentColor = GoldHighlight),
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
fun EmptyStudyCard(
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    WhiteContentCard(
        modifier = modifier.fillMaxWidth(),
        glowingPurpleBorder = true,
        contentPadding = PaddingValues(24.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(RoyalPurpleSoft)
                    .border(1.5.dp, GoldPrimary.copy(alpha = 0.8f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = stringResource(R.string.cd_empty_study),
                    tint = GoldHighlight,
                    modifier = Modifier.size(34.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = PureWhite,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = SlateMuted,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(16.dp))
                MetallicGoldButton(
                    text = actionLabel,
                    onClick = onAction,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "empty_action_button",
                )
            }
        }
    }
}

@Composable
fun LoadingBlock(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            color = GoldHighlight,
            trackColor = DarkPurpleBorder,
            strokeWidth = 3.dp,
        )
    }
}

@Composable
fun ErrorBlock(
    message: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = ErrorSoftContainer,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ErrorCrimson.copy(alpha = 0.5f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = ErrorCrimson,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = OnErrorContainer,
            )
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    isSuccess: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = if (isSuccess) SuccessContainer else GoldOnLightContainer,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(0.6.dp, if (isSuccess) SuccessGreen.copy(alpha = 0.55f) else GoldPrimary.copy(alpha = 0.65f)),
        modifier = modifier,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (isSuccess) OnSuccessContainer else GoldHighlight,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

/** Quick pill button used at bottom of Home screen (بنك الأسئلة / الإحصائيات / التحديات) */
@Composable
fun LavenderQuickPill(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = DarkGlassCard,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.2.dp, PurpleGlowBorderBrush),
        shadowElevation = 6.dp,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = PureWhite,
                maxLines = 1,
            )
            Icon(
                imageVector = Icons.Rounded.ChevronLeft,
                contentDescription = null,
                tint = GoldHighlight,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
