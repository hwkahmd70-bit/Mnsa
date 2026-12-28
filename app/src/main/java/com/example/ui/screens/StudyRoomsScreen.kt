package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.MetallicGoldButton
import com.example.ui.components.RoyalGoldCard
import com.example.ui.components.RoyalPageHeader
import com.example.ui.components.RoyalSectionHeader
import com.example.ui.components.WhiteContentCard
import com.example.ui.components.formatDurationSeconds
import com.example.ui.theme.DarkGlassCard
import com.example.ui.theme.DarkGlassElevated
import com.example.ui.theme.DarkPurpleBorder
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LightLavenderBackgroundBrush
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleInk
import com.example.ui.theme.SlateMuted
import kotlinx.coroutines.delay

/**
 * «غرف الدراسة» (Study Rooms & Focus Pomodoro Timer) matching the reference bottom bar.
 * Provides a real working countdown focus timer with presets & study session counter.
 */
@Composable
fun StudyRoomsScreen(
    onStartQuickQuiz: () -> Unit,
) {
    val presets = remember {
        listOf(
            "تركيز سريع" to 15 * 60,
            "بومودورو" to 25 * 60,
            "مراجعة عميقة" to 45 * 60,
            "استراحة قصيرة" to 5 * 60,
        )
    }
    var selectedPresetIdx by remember { mutableIntStateOf(1) }
    var totalSeconds by remember { mutableIntStateOf(presets[1].second) }
    var remainingSeconds by remember { mutableIntStateOf(presets[1].second) }
    var isRunning by remember { mutableStateOf(false) }
    var completedSessions by remember { mutableIntStateOf(0) }

    LaunchedEffect(isRunning, remainingSeconds) {
        if (isRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        } else if (isRunning && remainingSeconds == 0) {
            isRunning = false
            completedSessions += 1
        }
    }

    val progress = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds.toFloat() else 0f

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightLavenderBackgroundBrush),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            RoyalPageHeader(
                title = "غرف الدراسة",
                subtitle = "مؤقت تركيز ذكي لمساعدتك على إنهاء وحداتك بهدوء",
                trailing = {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SelfImprovement,
                            contentDescription = null,
                            tint = GoldHighlight,
                        )
                    }
                },
            )
        }

        // Royal Purple Timer Hero Card with glowing gold arc
        item {
            RoyalGoldCard(
                shape = RoundedCornerShape(28.dp),
                contentPadding = PaddingValues(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = presets[selectedPresetIdx].first,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = GoldHighlight,
                    )
                    Spacer(Modifier.height(18.dp))

                    Box(
                        modifier = Modifier.size(190.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.size(180.dp)) {
                            val stroke = 12.dp.toPx()
                            val inset = stroke / 2f
                            drawArc(
                                color = Color.White.copy(alpha = 0.18f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - stroke, size.height - stroke),
                                style = Stroke(width = stroke, cap = StrokeCap.Round),
                            )
                            drawArc(
                                color = GoldHighlight,
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - stroke, size.height - stroke),
                                style = Stroke(width = stroke, cap = StrokeCap.Round),
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = formatDurationSeconds(remainingSeconds),
                                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite,
                                modifier = Modifier.testTag("study_timer_display"),
                            )
                            Text(
                                text = if (isRunning) "جارٍ التركيز..." else "جاهز للبدء",
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldHighlight,
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MetallicGoldButton(
                            text = if (isRunning) "إيقاف مؤقت" else "ابدأ الجلسة",
                            icon = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            onClick = { isRunning = !isRunning },
                            testTag = "study_timer_toggle_button",
                            modifier = Modifier.weight(1.3f),
                        )
                        OutlinedButton(
                            onClick = {
                                isRunning = false
                                remainingSeconds = totalSeconds
                            },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.2.dp, GoldHighlight.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldHighlight),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("study_timer_reset_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "إعادة ضبط المؤقت",
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "الجلسات المكتملة اليوم: $completedSessions",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
            }
        }

        item {
            Box(Modifier.padding(horizontal = 16.dp)) {
                RoyalSectionHeader(title = "اختر مدة الجلسة")
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                presets.chunked(2).forEachIndexed { rowIdx, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        pair.forEachIndexed { colIdx, (label, secs) ->
                            val idx = rowIdx * 2 + colIdx
                            val selected = idx == selectedPresetIdx
                            Surface(
                                color = if (selected) DarkGlassElevated else DarkGlassCard,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    width = if (selected) 1.8.dp else 1.dp,
                                    color = if (selected) GoldLight else DarkPurpleBorder,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 60.dp)
                                    .clickable {
                                        selectedPresetIdx = idx
                                        isRunning = false
                                        totalSeconds = secs
                                        remainingSeconds = secs
                                    },
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = PurpleInk,
                                    )
                                    Text(
                                        text = "${secs / 60} دقيقة",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SlateMuted,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            WhiteContentCard(
                onClick = onStartQuickQuiz,
                glowingPurpleBorder = true,
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(DarkGlassElevated),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lightbulb,
                            contentDescription = null,
                            tint = GoldHighlight,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "اختبر فهمك بعد الجلسة",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = PurpleInk,
                        )
                        Text(
                            text = "اضغط لبدء تدريب سريع يثبّت المعلومات",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted,
                        )
                    }
                }
            }
        }
    }
}
