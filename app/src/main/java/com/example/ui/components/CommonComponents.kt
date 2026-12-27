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
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorSoftContainer
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBorderBrush
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldMetallicBrush
import com.example.ui.theme.GoldPillBrush
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MutedTextOnNavy
import com.example.ui.theme.NavyInk
import com.example.ui.theme.OnErrorContainer
import com.example.ui.theme.OnGold
import com.example.ui.theme.OnSuccessContainer
import com.example.ui.theme.OnWarningContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalNavyCard
import com.example.ui.theme.RoyalNavyDeep
import com.example.ui.theme.RoyalNavyElevated
import com.example.ui.theme.RoyalTileBrush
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
    "biology" -> Icons.Rounded.Eco
    "science" -> Icons.Outlined.Biotech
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
    "physics" -> SubjectIndigo
    "chemistry" -> SubjectCyan
    "biology", "science" -> SubjectEmerald
    "arabic" -> SubjectAmber
    "english", "french" -> SubjectCrimson
    "philosophy" -> SubjectPurple
    "history" -> SubjectTeal
    "geography" -> SubjectEmerald
    "national" -> SubjectIndigo
    else -> GoldPrimary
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
        Brush.horizontalGradient(listOf(MutedTextOnNavy.copy(alpha = 0.4f), MutedTextOnNavy.copy(alpha = 0.4f)))
    }
    Box(
        modifier = activeModifier
            .heightIn(min = height)
            .shadow(
                elevation = if (enabled) 10.dp else 0.dp,
                shape = shape,
                ambientColor = GoldPrimary.copy(alpha = 0.4f),
                spotColor = GoldPrimary.copy(alpha = 0.55f),
            )
            .clip(shape)
            .background(gradient)
            .border(
                width = 1.dp,
                color = if (enabled) GoldHighlight.copy(alpha = 0.7f) else Color.Transparent,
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
                    tint = if (enabled) OnGold else PureWhite.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (enabled) OnGold else PureWhite.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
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
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp),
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

@Composable
fun RoyalGoldCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(20.dp),
    borderWidth: Dp = 1.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit,
) {
    val base = modifier
        .shadow(
            elevation = 8.dp,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = 0.35f),
            spotColor = GoldPrimary.copy(alpha = 0.22f),
        )
        .clip(shape)
        .background(RoyalTileBrush)
        .border(width = borderWidth, brush = GoldBorderBrush, shape = shape)
    val interactive = if (onClick != null) base.clickable(onClick = onClick) else base
    Box(modifier = interactive.padding(contentPadding)) {
        content()
    }
}

@Composable
fun WhiteContentCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(20.dp),
    borderColor: Color = SoftAlabaster,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit,
) {
    Surface(
        color = PureWhite,
        contentColor = NavyInk,
        shape = shape,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, borderColor),
        modifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier,
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

@Composable
fun EmblemLogo(
    size: Dp = 120.dp,
    modifier: Modifier = Modifier,
) {
    val preview = if (LocalInspectionMode.current) painterResource(R.drawable.ic_syrian_exams_fg) else null
    Box(
        modifier = modifier
            .size(size)
            .shadow(16.dp, CircleShape, spotColor = GoldPrimary.copy(alpha = 0.5f))
            .clip(CircleShape)
            .background(RoyalNavyDeep)
            .border(1.5.dp, GoldBorderBrush, CircleShape),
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
                model = R.drawable.ic_syrian_exams_fg,
                contentDescription = stringResource(R.string.cd_app_illustration),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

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
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        StudyTrack.entries.forEach { track ->
            val selected = track == selectedTrack
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (selected) GoldPillBrush else Brush.horizontalGradient(
                            listOf(RoyalNavyCard, RoyalNavyElevated)
                        )
                    )
                    .border(
                        width = if (selected) 1.dp else 1.dp,
                        color = if (selected) GoldHighlight else GoldBorder.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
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
                    color = if (selected) OnGold else PureWhite,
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
        color = if (lightSurface) bg else bg.copy(alpha = 0.92f),
        shape = RoundedCornerShape(8.dp),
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
        color = if (onLightSurface) RoyalNavyPrimaryTint else GoldSoftTint,
        shape = RoundedCornerShape(8.dp),
        border = if (onLightSurface) null else BorderStroke(0.5.dp, GoldBorder.copy(alpha = 0.6f)),
    ) {
        Text(
            text = track.shortLabelAr,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (onLightSurface) NavyInk else GoldHighlight,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

private val RoyalNavyPrimaryTint = Color(0xFFE6ECF7)
private val GoldSoftTint = Color(0xFF282012)

@Composable
fun SubjectIconTile(
    iconKey: String,
    size: Dp = 46.dp,
    modifier: Modifier = Modifier,
) {
    val accent = subjectAccentColor(iconKey)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.14f))
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = subjectIconForKey(iconKey),
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(size * 0.56f),
        )
    }
}

@Composable
fun RoyalSectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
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
                colors = ButtonDefaults.textButtonColors(contentColor = GoldLight),
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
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
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_trophy_gold)
    } else {
        null
    }
    RoyalGoldCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(24.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (LocalInspectionMode.current && previewPainter != null) {
                Image(
                    painter = previewPainter,
                    contentDescription = stringResource(R.string.cd_empty_study),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(132.dp)
                        .clip(CircleShape)
                        .border(1.dp, GoldBorder.copy(alpha = 0.6f), CircleShape),
                )
            } else {
                AsyncImage(
                    model = R.drawable.img_trophy_gold,
                    contentDescription = stringResource(R.string.cd_empty_study),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(132.dp)
                        .clip(CircleShape)
                        .border(1.dp, GoldBorder.copy(alpha = 0.6f), CircleShape),
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = GoldHighlight,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = SoftTextOnNavy,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(18.dp))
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
            color = GoldLight,
            trackColor = RoyalNavyElevated,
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
        border = BorderStroke(1.dp, ErrorCrimson.copy(alpha = 0.35f)),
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
        color = if (isSuccess) SuccessContainer else GoldSoftTint,
        shape = RoundedCornerShape(8.dp),
        border = if (isSuccess) null else BorderStroke(0.5.dp, GoldBorder.copy(alpha = 0.5f)),
        modifier = modifier,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (isSuccess) SuccessGreen else GoldHighlight,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}
