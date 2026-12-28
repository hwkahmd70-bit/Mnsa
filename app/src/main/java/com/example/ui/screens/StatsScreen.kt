package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ExamAttempt
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.EmptyStudyCard
import com.example.ui.components.ErrorBlock
import com.example.ui.components.LoadingBlock
import com.example.ui.components.RoyalGoldCard
import com.example.ui.components.RoyalPageHeader
import com.example.ui.components.RoyalSectionHeader
import com.example.ui.components.TrackBadge
import com.example.ui.components.WhiteContentCard
import com.example.ui.components.formatDurationSeconds
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorSoftContainer
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LightLavenderBackgroundBrush
import com.example.ui.theme.MutedTextOnNavy
import com.example.ui.theme.OnErrorContainer
import com.example.ui.theme.OnSuccessContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleInk
import com.example.ui.theme.RoyalPurplePrimary
import com.example.ui.theme.RoyalPurpleSoft
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen

@Composable
fun StatsScreen(
    profileState: UiState<UserProfile?>,
    attemptsState: UiState<List<ExamAttempt>>,
    onDeleteAttempt: (String) -> Unit,
) {
    val profile = (profileState as? UiState.Success)?.data
    val attempts = (attemptsState as? UiState.Success)?.data.orEmpty()

    val totalCorrect = profile?.totalCorrect ?: attempts.sumOf { it.score }
    val totalAnswered = profile?.totalAnswered ?: attempts.sumOf { it.totalQuestions }
    val overallAccuracy = if (totalAnswered > 0L) ((totalCorrect * 100L) / totalAnswered).toInt().coerceIn(0, 100) else 0

    val masteryBySubject = attempts
        .groupBy { it.subjectName }
        .map { (subject, list) ->
            val correct = list.sumOf { it.score }
            val total = list.sumOf { it.totalQuestions }
            val pct = if (total > 0L) ((correct * 100L) / total).toInt() else 0
            Triple(subject, list.size, pct)
        }
        .sortedByDescending { it.third }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightLavenderBackgroundBrush),
    ) {
        RoyalPageHeader(
            title = "نتائجي وإحصائياتي",
            subtitle = "تابع تطور مستواك عبر المواد وراجع محاولاتك السابقة",
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Royal Purple & Gold Accuracy Ring Hero Card
            item {
                RoyalGoldCard(
                    contentPadding = PaddingValues(20.dp),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "نسبة الدقة الإجمالية",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite,
                            )
                            Text(
                                text = "$totalCorrect إجابة صحيحة من $totalAnswered",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedTextOnNavy,
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                MiniStat(value = "${profile?.totalExamsTaken ?: attempts.size}", label = "اختبار")
                                MiniStat(value = "${profile?.bestScorePercent ?: 0}%", label = "الأفضل")
                            }
                        }

                        Box(
                            modifier = Modifier.size(106.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            val trackColor = Color.White.copy(alpha = 0.2f)
                            val arcColor = GoldLight
                            Canvas(modifier = Modifier.size(98.dp)) {
                                val strokeWidth = 10.dp.toPx()
                                val inset = strokeWidth / 2f
                                drawArc(
                                    color = trackColor,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = Size(size.width - strokeWidth, size.height - strokeWidth),
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                                )
                                drawArc(
                                    color = arcColor,
                                    startAngle = -90f,
                                    sweepAngle = (overallAccuracy / 100f) * 360f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = Size(size.width - strokeWidth, size.height - strokeWidth),
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                                )
                            }
                            Text(
                                text = "$overallAccuracy%",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = GoldHighlight,
                            )
                        }
                    }
                }
            }

            if (masteryBySubject.isNotEmpty()) {
                item { RoyalSectionHeader(title = "إتقان المواد الدراسية", onDarkSurface = false) }
                item {
                    WhiteContentCard(
                        shape = RoundedCornerShape(22.dp),
                        glowingPurpleBorder = true,
                        contentPadding = PaddingValues(18.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            masteryBySubject.forEach { (subject, count, pct) ->
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "$subject ($count)",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = PurpleInk,
                                        )
                                        Text(
                                            text = "$pct%",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (pct >= 65) SuccessGreen else GoldHighlight,
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { (pct / 100f).coerceIn(0f, 1f) },
                                        color = if (pct >= 65) SuccessGreen else GoldLight,
                                        trackColor = RoyalPurpleSoft,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(50)),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { RoyalSectionHeader(title = "سجل المحاولات", onDarkSurface = false) }

            when {
                attemptsState is UiState.Loading -> item { LoadingBlock() }
                attemptsState is UiState.Error -> item { ErrorBlock(attemptsState.message) }
                attempts.isEmpty() -> item {
                    EmptyStudyCard(
                        title = "لا توجد محاولات بعد",
                        message = "ابدأ أول اختبار الآن وستظهر نتائجك التفصيلية وتحليلات أدائك هنا مباشرة.",
                    )
                }
                else -> items(attempts, key = { it.id }) { attempt ->
                    AttemptCard(attempt = attempt, onDelete = { onDeleteAttempt(attempt.id) })
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun MiniStat(value: String, label: String) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = GoldHighlight,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedTextOnNavy,
        )
    }
}

@Composable
private fun AttemptCard(
    attempt: ExamAttempt,
    onDelete: () -> Unit,
) {
    val passed = attempt.scorePercent >= 50L
    WhiteContentCard(
        shape = RoundedCornerShape(18.dp),
        glowingPurpleBorder = false,
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                color = if (passed) SuccessContainer else ErrorSoftContainer,
                shape = RoundedCornerShape(14.dp),
            ) {
                Box(
                    modifier = Modifier.size(54.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${attempt.scorePercent}%",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (passed) OnSuccessContainer else OnErrorContainer,
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = attempt.examTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = PurpleInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TrackBadge(attempt.track, onLightSurface = true)
                    Text(
                        text = "${attempt.score}/${attempt.totalQuestions}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = SlateMuted,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = SlateMuted,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = formatDurationSeconds(attempt.durationSeconds),
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateMuted,
                        )
                    }
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "حذف المحاولة",
                    tint = ErrorCrimson,
                )
            }
        }
    }
}
