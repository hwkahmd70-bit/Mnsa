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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.ui.components.TrackBadge
import com.example.ui.components.TrackSelectorRow
import com.example.ui.components.WhiteContentCard
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldPillBrush
import com.example.ui.theme.MutedTextOnNavy
import com.example.ui.theme.NavyInk
import com.example.ui.theme.OnGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBackgroundBrush
import com.example.ui.theme.RoyalNavyCard
import com.example.ui.theme.RoyalNavyDeep
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftAlabaster
import com.example.ui.theme.SubjectBlue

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
    onSeedCurriculum: () -> Unit,
) {
    val allSubjects = (subjectsState as? UiState.Success)?.data.orEmpty()
    val allExams = (examsState as? UiState.Success)?.data.orEmpty()
    val allQuestions = (questionsState as? UiState.Success)?.data.orEmpty()

    val trackSubjects = allSubjects.filter { it.track == selectedTrack.code && it.published }
    val filteredExams = allExams.filter { exam ->
        exam.track == selectedTrack.code &&
            exam.published &&
            (selectedSubjectId == null || exam.subjectId == selectedSubjectId)
    }
    val questionCounts = allQuestions.filter { it.published }.groupingBy { it.examId }.eachCount()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalBackgroundBrush),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "الاختبارات الإلكترونية",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = GoldHighlight,
                )
                Text(
                    text = "اختر الصف والمادة وابدأ اختباراً مؤقتاً بنمط الامتحان الرسمي",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedTextOnNavy,
                )
            }
        }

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
                    DarkFilterChip(
                        label = "جميع المواد",
                        selected = selectedSubjectId == null,
                        onClick = { onSelectSubject(null) },
                    )
                    trackSubjects.forEach { subj ->
                        DarkFilterChip(
                            label = subj.nameAr,
                            selected = selectedSubjectId == subj.id,
                            onClick = { onSelectSubject(subj.id) },
                        )
                    }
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
                        "لا توجد اختبارات منشورة لهذا الصف أو المادة حالياً."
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

@Composable
private fun DarkFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) GoldPillBrush else androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(RoyalNavyCard, RoyalNavyCard)))
            .border(
                width = 1.dp,
                color = if (selected) GoldHighlight else GoldBorder.copy(alpha = 0.4f),
                shape = RoundedCornerShape(12.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (selected) OnGold else PureWhite,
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
                    .clip(RoundedCornerShape(16.dp))
                    .background(SubjectBlue.copy(alpha = 0.12f))
                    .border(1.dp, SubjectBlue.copy(alpha = 0.25f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Assignment,
                    contentDescription = null,
                    tint = RoyalNavyDeep,
                    modifier = Modifier.size(30.dp),
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = exam.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = NavyInk,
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
                TrackBadge(exam.track, onLightSurface = true)
                DifficultyBadge(exam.difficulty, lightSurface = true)
                if (exam.yearLabel.isNotBlank()) {
                    Surface(
                        color = SoftAlabaster,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = exam.yearLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = NavyInk,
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
                        tint = SlateMuted,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "$questionCount سؤال",
                        style = MaterialTheme.typography.labelMedium,
                        color = NavyInk,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = SlateMuted,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "المدة: ${exam.durationMinutes} دقيقة",
                        style = MaterialTheme.typography.labelMedium,
                        color = NavyInk,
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
