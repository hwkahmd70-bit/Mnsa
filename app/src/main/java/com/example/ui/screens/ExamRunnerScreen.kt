package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ExamResultSummary
import com.example.ui.ActiveExamSession
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.MetallicGoldButton
import com.example.ui.components.RoyalGoldCard
import com.example.ui.components.WhiteContentCard
import com.example.ui.components.formatDurationSeconds
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorSoftContainer
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldOnLightContainer
import com.example.ui.theme.GoldPillBrush
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MutedTextOnNavy
import com.example.ui.theme.NavyInk
import com.example.ui.theme.OnErrorContainer
import com.example.ui.theme.OnGold
import com.example.ui.theme.OnSuccessContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBackgroundBrush
import com.example.ui.theme.RoyalNavyCard
import com.example.ui.theme.RoyalNavyDeep
import com.example.ui.theme.RoyalNavyElevated
import com.example.ui.theme.RoyalNavyMidnight
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftAlabaster
import com.example.ui.theme.SoftTextOnNavy
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen

@Composable
fun ExamRunnerScreen(
    session: ActiveExamSession,
    onSelectAnswer: (String, Int) -> Unit,
    onGoToQuestion: (Int) -> Unit,
    onSubmit: () -> Unit,
    onExit: () -> Unit,
) {
    var showExitDialog by remember { mutableStateOf(false) }
    var showSubmitDialog by remember { mutableStateOf(false) }

    BackHandler { showExitDialog = true }

    val question = session.questions.getOrNull(session.currentIndex) ?: return
    val selectedOption = session.selectedAnswers[question.id]
    val answeredCount = session.selectedAnswers.size
    val isUrgent = session.remainingSeconds <= 120
    val timerBg by animateColorAsState(
        targetValue = if (isUrgent) ErrorSoftContainer else RoyalNavyElevated,
        label = "timerBg",
    )
    val timerFg by animateColorAsState(
        targetValue = if (isUrgent) OnErrorContainer else GoldHighlight,
        label = "timerFg",
    )

    val arabicOptionLabels = listOf("أ", "ب", "ج", "د", "هـ", "و")

    Scaffold(
        containerColor = RoyalNavyDeep,
        topBar = {
            Surface(
                color = RoyalNavyMidnight,
                shadowElevation = 6.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        IconButton(onClick = { showExitDialog = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "إغلاق الاختبار",
                                tint = PureWhite,
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = session.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "سؤال ${session.currentIndex + 1} من ${session.questions.size} • تمت الإجابة: $answeredCount",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldLight,
                            )
                        }
                        Surface(
                            color = timerBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (isUrgent) ErrorCrimson else GoldBorder.copy(alpha = 0.7f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Timer,
                                    contentDescription = null,
                                    tint = timerFg,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = formatDurationSeconds(session.remainingSeconds),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = timerFg,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    val progress = (session.currentIndex + 1).toFloat() / session.questions.size.coerceAtLeast(1)
                    LinearProgressIndicator(
                        progress = { progress },
                        color = GoldLight,
                        trackColor = RoyalNavyElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                color = RoyalNavyMidnight,
                shadowElevation = 10.dp,
                border = BorderStroke(0.5.dp, GoldBorder.copy(alpha = 0.35f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = { onGoToQuestion(session.currentIndex - 1) },
                        enabled = session.currentIndex > 0,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldHighlight),
                        modifier = Modifier.height(50.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "السابق",
                        )
                    }

                    if (session.currentIndex < session.questions.lastIndex) {
                        MetallicGoldButton(
                            text = "السؤال التالي",
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            onClick = { onGoToQuestion(session.currentIndex + 1) },
                            height = 50.dp,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1.3f),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .weight(1.3f)
                                .heightIn(min = 50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(GoldPillBrush)
                                .clickable(enabled = !session.isSubmitting) { showSubmitDialog = true }
                                .testTag("submit_exam_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (session.isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = OnGold,
                                    strokeWidth = 2.5.dp,
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DoneAll,
                                        contentDescription = null,
                                        tint = OnGold,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "تسليم الاختبار",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = OnGold,
                                    )
                                }
                            }
                        }
                    }

                    if (session.currentIndex < session.questions.lastIndex) {
                        OutlinedButton(
                            onClick = { showSubmitDialog = true },
                            enabled = !session.isSubmitting,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldHighlight),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("submit_exam_button"),
                        ) {
                            Text(
                                text = "إنهاء",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalBackgroundBrush)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Question palette strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                session.questions.forEachIndexed { idx, q ->
                    val isCurrent = idx == session.currentIndex
                    val isAnswered = session.selectedAnswers.containsKey(q.id)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isCurrent -> GoldPillBrush
                                    isAnswered -> Brush.verticalGradient(listOf(RoyalNavyElevated, RoyalNavyElevated))
                                    else -> Brush.verticalGradient(listOf(RoyalNavyCard, RoyalNavyCard))
                                }
                            )
                            .border(
                                width = if (isCurrent) 1.5.dp else 1.dp,
                                color = when {
                                    isCurrent -> GoldHighlight
                                    isAnswered -> GoldPrimary.copy(alpha = 0.8f)
                                    else -> GoldBorder.copy(alpha = 0.35f)
                                },
                                shape = CircleShape,
                            )
                            .clickable { onGoToQuestion(idx) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = when {
                                isCurrent -> OnGold
                                isAnswered -> GoldHighlight
                                else -> SoftTextOnNavy
                            },
                        )
                    }
                }
            }

            // Crisp White Question Card
            WhiteContentCard(
                shape = RoundedCornerShape(22.dp),
                contentPadding = PaddingValues(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (question.topicTag.isNotBlank()) {
                            Surface(
                                color = SoftAlabaster,
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Text(
                                    text = question.topicTag,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = NavyInk,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                        DifficultyBadge(question.difficulty, lightSurface = true)
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = question.text,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = NavyInk,
                    )
                }
            }

            // Option Cards
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                question.options.forEachIndexed { idx, optionText ->
                    val isSelected = selectedOption == idx
                    Surface(
                        color = if (isSelected) GoldOnLightContainer else PureWhite,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) GoldPrimary else SoftAlabaster,
                        ),
                        shadowElevation = if (isSelected) 6.dp else 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 58.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectAnswer(question.id, idx) }
                            .testTag("option_${idx}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) GoldPrimary else RoyalNavyDeep),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = arabicOptionLabels.getOrElse(idx) { "${idx + 1}" },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) OnGold else GoldHighlight,
                                )
                            }
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = NavyInk,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            containerColor = RoyalNavyCard,
            titleContentColor = PureWhite,
            textContentColor = SoftTextOnNavy,
            title = { Text("إنهاء الاختبار؟") },
            text = { Text("هل تريد الخروج من الاختبار الآن؟ لن يتم احتساب النتيجة.") },
            confirmButton = {
                Button(
                    onClick = {
                        showExitDialog = false
                        onExit()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorCrimson, contentColor = PureWhite),
                ) { Text("خروج") }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) { Text("متابعة الاختبار", color = GoldLight) }
            },
        )
    }

    if (showSubmitDialog) {
        val unanswered = session.questions.size - answeredCount
        AlertDialog(
            onDismissRequest = { showSubmitDialog = false },
            containerColor = RoyalNavyCard,
            titleContentColor = PureWhite,
            textContentColor = SoftTextOnNavy,
            title = { Text("تسليم الاختبار") },
            text = {
                Text(
                    if (unanswered > 0) {
                        "لديك $unanswered سؤال بدون إجابة. هل ترغب بتسليم الاختبار الآن؟"
                    } else {
                        "أجبت على جميع الأسئلة! هل تريد تسليم الاختبار وعرض النتيجة؟"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitDialog = false
                        onSubmit()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold),
                ) { Text("تسليم وعرض النتيجة", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitDialog = false }) { Text("مراجعة", color = GoldLight) }
            },
        )
    }
}

@Composable
fun ExamResultScreen(
    result: ExamResultSummary,
    onDone: () -> Unit,
) {
    BackHandler(onBack = onDone)
    val previewTrophy = if (LocalInspectionMode.current) painterResource(R.drawable.img_trophy_gold) else null

    val headlinePraise = when {
        result.scorePercent >= 85 -> "أداء متميز! استمر في التألق"
        result.scorePercent >= 65 -> "أحسنت! نتيجة جيدة جداً"
        result.scorePercent >= 50 -> "جيد، ومع المراجعة ستتحقق الأفضل"
        else -> "لا تستسلم، راجع الأخطاء وحاول مجدداً"
    }

    Scaffold(
        containerColor = RoyalNavyDeep,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalBackgroundBrush)
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Text(
                    text = "نتيجتي",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = GoldHighlight,
                )
            }

            // Celebratory Royal Navy Gold Trophy Card matching reference image
            item {
                RoyalGoldCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    borderWidth = 1.4.dp,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 26.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(156.dp)
                                .shadow(20.dp, CircleShape, spotColor = GoldPrimary.copy(alpha = 0.55f))
                                .clip(CircleShape)
                                .background(RoyalNavyDeep)
                                .border(1.5.dp, GoldBorder.copy(alpha = 0.7f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (LocalInspectionMode.current && previewTrophy != null) {
                                Image(
                                    painter = previewTrophy,
                                    contentDescription = stringResource(R.string.cd_trophy_gold),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                AsyncImage(
                                    model = R.drawable.img_trophy_gold,
                                    contentDescription = stringResource(R.string.cd_trophy_gold),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        Text(
                            text = "${result.scorePercent}%",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontWeight = FontWeight.Bold,
                                brush = Brush.horizontalGradient(listOf(GoldDeep, GoldHighlight, GoldPrimary)),
                            ),
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = "إجابات صحيحة: ${result.score} من ${result.totalQuestions}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite,
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = "${result.examTitle} • الزمن: ${formatDurationSeconds(result.durationSeconds)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedTextOnNavy,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = headlinePraise,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = GoldLight,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(Modifier.height(20.dp))

                        MetallicGoldButton(
                            text = "العودة إلى الرئيسية",
                            icon = Icons.Rounded.Home,
                            onClick = onDone,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "result_done_button",
                        )
                    }
                }
            }

            item {
                Text(
                    text = "مراجعة الإجابات التفصيلية",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = GoldHighlight,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            itemsIndexed(result.questions) { idx, q ->
                val selectedIdx = result.selectedAnswers[q.id]
                val isCorrect = selectedIdx == q.correctIndex.toInt()
                WhiteContentCard(
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = if (isCorrect) Icons.Outlined.CheckCircle else Icons.Outlined.Cancel,
                                contentDescription = null,
                                tint = if (isCorrect) SuccessGreen else ErrorCrimson,
                            )
                            Text(
                                text = "سؤال ${idx + 1}: ${q.text}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = NavyInk,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        val chosenText = selectedIdx?.let { q.options.getOrNull(it) } ?: "لم تتم الإجابة"
                        val correctText = q.options.getOrNull(q.correctIndex.toInt()).orEmpty()

                        Surface(
                            color = if (isCorrect) SuccessContainer else ErrorSoftContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "إجابتك: $chosenText",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isCorrect) OnSuccessContainer else OnErrorContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            )
                        }

                        if (!isCorrect) {
                            Surface(
                                color = SuccessContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "الإجابة الصحيحة: $correctText",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = OnSuccessContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                )
                            }
                        }

                        if (q.explanation.isNotBlank()) {
                            Surface(
                                color = GoldOnLightContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "الشرح: ${q.explanation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NavyInk,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
