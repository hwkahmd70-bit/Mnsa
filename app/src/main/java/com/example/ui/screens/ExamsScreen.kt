package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Exam
import com.example.data.Question
import com.example.data.StudyTrack
import com.example.data.Subject
import com.example.data.UiState
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.EmptyStudyCard
import com.example.ui.components.ErrorBlock
import com.example.ui.components.LoadingBlock
import com.example.ui.components.MetallicGoldButton
import com.example.ui.components.RoyalGoldCard
import com.example.ui.components.RoyalPageHeader
import com.example.ui.components.TrackBadge
import com.example.ui.components.TrackSelectorRow
import com.example.ui.components.WhiteContentCard
import com.example.ui.theme.CosmicBackgroundBrush
import com.example.ui.theme.DarkGlassCard
import com.example.ui.theme.DarkGlassElevated
import com.example.ui.theme.DarkPurpleBorder
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalHeaderBrush
import com.example.ui.theme.RoyalPurpleSoft
import com.example.ui.theme.SlateMuted

@Composable
fun ExamsScreen(
    subjectsState: UiState<List<Subject>>,
    examsState: UiState<List<Exam>>,
    questionsState: UiState<List<Question>>,
    selectedTrack: StudyTrack,
    selectedSubjectId: String?,
    isAdmin: Boolean,
    isBusy: Boolean,
    onSelectTrack: (StudyTrack) -> Unit,
    onSelectSubject: (String?) -> Unit,
    onStartExam: (Exam) -> Unit,
    onStartCustomExam: (subject: Subject?, unitTitle: String?, lessonTitle: String?, durationMinutes: Int, questionCount: Int, randomize: Boolean) -> Unit = { _, _, _, _, _, _ -> },
    onSeedCurriculum: () -> Unit,
) {
    val allSubjects = (subjectsState as? UiState.Success)?.data.orEmpty()
    val allExams = (examsState as? UiState.Success)?.data.orEmpty()
    val allQuestions = (questionsState as? UiState.Success)?.data.orEmpty()

    val trackSubjects = allSubjects.filter { it.track == selectedTrack.code && it.published }
    val selectedSubject = trackSubjects.firstOrNull { it.id == selectedSubjectId }
    val trackQuestions = allQuestions.filter {
        it.published && it.track == selectedTrack.code && (selectedSubjectId == null || it.subjectId == selectedSubjectId)
    }
    val filteredExams = allExams.filter { exam ->
        exam.track == selectedTrack.code &&
            exam.published &&
            (selectedSubjectId == null || exam.subjectId == selectedSubjectId)
    }
    val questionCounts = allQuestions.filter { it.published }.groupingBy { it.examId }.eachCount()

    // Custom Exam Builder state
    var selectedDuration by remember { mutableIntStateOf(20) }
    var selectedCount by remember { mutableIntStateOf(10) }
    var randomize by remember { mutableStateOf(true) }
    var selectedUnit by remember(selectedSubjectId, selectedTrack) { mutableStateOf<String?>(null) }

    val availableUnits = remember(trackQuestions) {
        trackQuestions.map { it.unitTitle.ifBlank { it.topicTag } }.filter { it.isNotBlank() }.distinct().sorted()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicBackgroundBrush),
    ) {
        RoyalPageHeader(
            title = "الاختبارات الإلكترونية",
            subtitle = "اختبار حسب المادة أو الوحدة أو شامل أو عشوائي مع ضبط الوقت",
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                TrackSelectorRow(
                    selectedTrack = selectedTrack,
                    onSelectTrack = onSelectTrack,
                )
            }

            if (trackSubjects.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PurpleFilterChip(
                            label = "جميع المواد",
                            selected = selectedSubjectId == null,
                            onClick = { onSelectSubject(null) },
                        )
                        trackSubjects.forEach { subj ->
                            PurpleFilterChip(
                                label = subj.nameAr,
                                selected = selectedSubjectId == subj.id,
                                onClick = { onSelectSubject(subj.id) },
                            )
                        }
                    }
                }
            }

            // Custom Exam Launcher (Comprehensive / Random / Unit / Configurable Timer)
            item {
                RoyalGoldCard(
                    shape = RoundedCornerShape(22.dp),
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, tint = GoldHighlight)
                            Text(
                                text = "إنشاء اختبار مخصص من بنك الأسئلة",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = GoldHighlight,
                            )
                        }
                        Text(
                            text = "الأسئلة المتاحة حالياً: ${trackQuestions.size} سؤال" +
                                (selectedSubject?.let { " في ${it.nameAr}" } ?: " في ${selectedTrack.shortLabelAr}"),
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted,
                        )

                        if (availableUnits.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                PurpleFilterChip(
                                    label = "كل الوحدات",
                                    selected = selectedUnit == null,
                                    onClick = { selectedUnit = null },
                                )
                                availableUnits.forEach { u ->
                                    PurpleFilterChip(
                                        label = u,
                                        selected = selectedUnit == u,
                                        onClick = { selectedUnit = u },
                                    )
                                }
                            }
                        }

                        // Duration chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("المدة:", style = MaterialTheme.typography.labelMedium, color = PureWhite)
                            listOf(5, 10, 20, 30, 45).forEach { mins ->
                                PurpleFilterChip(
                                    label = "$mins د",
                                    selected = selectedDuration == mins,
                                    onClick = { selectedDuration = mins },
                                )
                            }
                        }

                        // Question count + Random toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("الأسئلة:", style = MaterialTheme.typography.labelMedium, color = PureWhite)
                            listOf(5, 10, 20, 30).forEach { cnt ->
                                PurpleFilterChip(
                                    label = "$cnt",
                                    selected = selectedCount == cnt,
                                    onClick = { selectedCount = cnt },
                                )
                            }
                            PurpleFilterChip(
                                label = if (randomize) "عشوائي ✓" else "مرتّب",
                                selected = randomize,
                                onClick = { randomize = !randomize },
                            )
                        }

                        MetallicGoldButton(
                            text = if (randomize) "بدء اختبار عشوائي مؤقت" else "بدء الاختبار المخصص",
                            icon = if (randomize) Icons.Rounded.Shuffle else Icons.Rounded.PlayArrow,
                            enabled = trackQuestions.isNotEmpty(),
                            onClick = {
                                onStartCustomExam(
                                    selectedSubject,
                                    selectedUnit,
                                    null,
                                    selectedDuration,
                                    selectedCount,
                                    randomize,
                                )
                            },
                            testTag = "start_custom_exam_button",
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            when {
                examsState is UiState.Loading -> item { LoadingBlock() }
                examsState is UiState.Error -> item { ErrorBlock(examsState.message) }
                filteredExams.isEmpty() -> item {
                    EmptyStudyCard(
                        title = stringResource(R.string.empty_catalog_title),
                        message = if (isAdmin) {
                            stringResource(R.string.empty_catalog_admin)
                        } else {
                            "لا توجد اختبارات رسمية منشورة لهذا الصف أو المادة حالياً."
                        },
                        actionLabel = if (isAdmin && allExams.isEmpty()) stringResource(R.string.seed_curriculum_btn) else null,
                        onAction = if (isAdmin && allExams.isEmpty() && !isBusy) onSeedCurriculum else null,
                    )
                }
                else -> items(filteredExams, key = { it.id }) { exam ->
                    val count = questionCounts[exam.id] ?: 0
                    ExamShowcaseCard(
                        exam = exam,
                        questionCount = count,
                        onStart = { onStartExam(exam) },
                    )
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun PurpleFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) RoyalHeaderBrush else Brush.horizontalGradient(listOf(DarkGlassCard, DarkGlassElevated))
            )
            .border(
                width = if (selected) 1.4.dp else 1.dp,
                color = if (selected) GoldLight else DarkPurpleBorder,
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            ),
            color = if (selected) GoldHighlight else PureWhite,
        )
    }
}

@Composable
private fun ExamShowcaseCard(
    exam: Exam,
    questionCount: Int,
    onStart: () -> Unit,
) {
    WhiteContentCard(
        shape = RoundedCornerShape(22.dp),
        glowingPurpleBorder = true,
        contentPadding = PaddingValues(20.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(RoyalHeaderBrush)
                    .border(1.2.dp, GoldLight.copy(alpha = 0.8f), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Assignment,
                    contentDescription = null,
                    tint = GoldHighlight,
                    modifier = Modifier.size(30.dp),
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = exam.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = PureWhite,
                textAlign = TextAlign.Center,
            )

            if (exam.description.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = exam.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TrackBadge(exam.track)
                DifficultyBadge(exam.difficulty)
                if (exam.yearLabel.isNotBlank()) {
                    Surface(
                        color = RoyalPurpleSoft,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = exam.yearLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = GoldHighlight,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.HelpOutline,
                        contentDescription = null,
                        tint = GoldHighlight,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "$questionCount سؤال",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = PureWhite,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = GoldHighlight,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "المدة: ${exam.durationMinutes} دقيقة",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = PureWhite,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            MetallicGoldButton(
                text = "بدء الاختبار",
                icon = Icons.Rounded.PlayArrow,
                onClick = onStart,
                modifier = Modifier.fillMaxWidth(),
                testTag = "start_exam_${exam.id}",
            )
        }
    }
}
