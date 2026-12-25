package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Exam
import com.example.data.Question
import com.example.data.StudyTrack
import com.example.data.Subject
import com.example.data.UiState
import com.example.ui.components.EmptyStudyCard
import com.example.ui.components.ErrorBlock
import com.example.ui.components.LoadingBlock
import com.example.ui.components.TrackSelectorRow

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
    onStartExam: (Exam, List<Question>) -> Unit,
    onSeedCurriculum: () -> Unit,
) {
    val subjects = (subjectsState as? UiState.Success)?.data
        .orEmpty()
        .filter { it.track == selectedTrack.code && it.published }
    val allQuestions = (questionsState as? UiState.Success)?.data.orEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                text = "الاختبارات المؤقتة",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "اختر نموذجاً وزارياً أو تدريبياً وابدأ الحل ضمن الوقت المحدد",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            TrackSelectorRow(
                selectedTrack = selectedTrack,
                onSelectTrack = onSelectTrack,
            )
        }

        if (subjects.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = selectedSubjectId == null,
                        onClick = { onSelectSubject(null) },
                        label = { Text("كل المواد") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp),
                    )
                    subjects.forEach { subj ->
                        FilterChip(
                            selected = selectedSubjectId == subj.id,
                            onClick = { onSelectSubject(subj.id) },
                            label = { Text(subj.nameAr) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp),
                        )
                    }
                }
            }
        }

        when (examsState) {
            is UiState.Loading -> item { LoadingBlock() }
            is UiState.Error -> item { ErrorBlock(examsState.message) }
            is UiState.Success -> {
                val filtered = examsState.data.filter { exam ->
                    exam.published &&
                        exam.track == selectedTrack.code &&
                        (selectedSubjectId == null || exam.subjectId == selectedSubjectId)
                }
                if (filtered.isEmpty()) {
                    item {
                        EmptyStudyCard(
                            title = "لا توجد اختبارات في هذا القسم",
                            message = stringResource(
                                if (isAdmin) R.string.empty_catalog_admin else R.string.empty_catalog_student
                            ),
                            actionLabel = if (isAdmin && examsState.data.isEmpty()) stringResource(R.string.seed_curriculum_btn) else null,
                            onAction = if (isAdmin && examsState.data.isEmpty()) onSeedCurriculum else null,
                            actionBusy = isBusy,
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { exam ->
                        val count = allQuestions.count { it.examId == exam.id && it.published }
                            .let { if (it > 0) it else exam.questionCount.toInt() }
                        ExamSummaryCard(
                            exam = exam,
                            questionCount = count,
                            onStartClick = { onStartExam(exam, allQuestions) },
                        )
                    }
                }
            }
        }
    }
}
