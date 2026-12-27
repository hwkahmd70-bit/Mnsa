package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.components.SubjectIconTile
import com.example.ui.components.TrackSelectorRow
import com.example.ui.components.WhiteContentCard
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MutedTextOnNavy
import com.example.ui.theme.NavyInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBackgroundBrush
import com.example.ui.theme.RoyalNavyCard
import com.example.ui.theme.RoyalNavyElevated
import com.example.ui.theme.SlateMuted

@Composable
fun SubjectsScreen(
    subjectsState: UiState<List<Subject>>,
    examsState: UiState<List<Exam>>,
    questionsState: UiState<List<Question>>,
    selectedTrack: StudyTrack,
    isAdmin: Boolean,
    isBusy: Boolean,
    onSelectTrack: (StudyTrack) -> Unit,
    onOpenSubjectExams: (String) -> Unit,
    onSeedCurriculum: () -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }

    val allSubjects = (subjectsState as? UiState.Success)?.data.orEmpty()
    val allExams = (examsState as? UiState.Success)?.data.orEmpty()
    val allQuestions = (questionsState as? UiState.Success)?.data.orEmpty()

    val examCounts = allExams.filter { it.published }.groupingBy { it.subjectId }.eachCount()
    val questionCounts = allQuestions.filter { it.published }.groupingBy { it.subjectId }.eachCount()

    val filteredSubjects = allSubjects.filter { s ->
        s.track == selectedTrack.code &&
            s.published &&
            (searchQuery.isBlank() || s.nameAr.contains(searchQuery.trim(), ignoreCase = true))
    }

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
                    text = stringResource(R.string.quick_subjects),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = GoldHighlight,
                )
                Text(
                    text = selectedTrack.labelAr,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedTextOnNavy,
                )
            }
        }

        // Dark Navy Search Field matching reference Subjects screen
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "ابحث عن مادة...",
                        color = MutedTextOnNavy,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = GoldPrimary,
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = RoyalNavyElevated,
                    unfocusedContainerColor = RoyalNavyCard,
                    focusedBorderColor = GoldHighlight,
                    unfocusedBorderColor = GoldBorder.copy(alpha = 0.45f),
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = PureWhite,
                    cursorColor = GoldHighlight,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("subjects_search_input"),
            )
        }

        item {
            TrackSelectorRow(
                selectedTrack = selectedTrack,
                onSelectTrack = onSelectTrack,
            )
        }

        when {
            subjectsState is UiState.Loading -> item { LoadingBlock() }
            subjectsState is UiState.Error -> item { ErrorBlock(subjectsState.message) }
            filteredSubjects.isEmpty() -> item {
                EmptyStudyCard(
                    title = if (searchQuery.isNotBlank()) "لا توجد مواد مطابقة" else stringResource(R.string.empty_catalog_title),
                    message = if (searchQuery.isNotBlank()) {
                        "جرّب البحث باسم مادة أخرى أو اختر صفاً دراسياً مختلفاً."
                    } else if (isAdmin) {
                        stringResource(R.string.empty_catalog_admin)
                    } else {
                        stringResource(R.string.empty_catalog_student)
                    },
                    actionLabel = if (isAdmin && allSubjects.isEmpty()) stringResource(R.string.seed_curriculum_btn) else null,
                    onAction = if (isAdmin && allSubjects.isEmpty() && !isBusy) onSeedCurriculum else null,
                )
            }
            else -> items(filteredSubjects, key = { it.id }) { subject ->
                val examsCount = examCounts[subject.id] ?: 0
                val qCount = questionCounts[subject.id] ?: 0
                WhiteContentCard(
                    onClick = { onOpenSubjectExams(subject.id) },
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("subject_card_${subject.id}"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        SubjectIconTile(iconKey = subject.iconKey, size = 48.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = subject.nameAr,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = NavyInk,
                            )
                            Text(
                                text = "$examsCount اختبارات • $qCount سؤال",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateMuted,
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "فتح المادة",
                            tint = NavyInk,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
