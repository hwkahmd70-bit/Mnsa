package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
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
import com.example.ui.components.RoyalPageHeader
import com.example.ui.components.SubjectIconTile
import com.example.ui.components.TrackSelectorRow
import com.example.ui.components.WhiteContentCard
import com.example.ui.theme.DarkInputBg
import com.example.ui.theme.DarkPurpleBorder
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LightLavenderBackgroundBrush
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleInk
import com.example.ui.theme.RoyalHeaderBrush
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
    onOpenSubjectDetail: (Subject) -> Unit = { onOpenSubjectExams(it.id) },
    onSeedCurriculum: () -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }

    val allSubjects = (subjectsState as? UiState.Success)?.data.orEmpty()
    val allExams = (examsState as? UiState.Success)?.data.orEmpty()
    val allQuestions = (questionsState as? UiState.Success)?.data.orEmpty()

    val examCounts = allExams.filter { it.published }.groupingBy { it.subjectId }.eachCount()
    val questionCounts = allQuestions.filter { it.published }.groupingBy { it.subjectId }.eachCount()
    val unitCounts = allQuestions.filter { it.published && it.topicTag.isNotBlank() }
        .groupBy { it.subjectId }
        .mapValues { (_, list) -> list.map { it.topicTag }.distinct().size }

    val filteredSubjects = allSubjects.filter { s ->
        s.track == selectedTrack.code &&
            s.published &&
            (searchQuery.isBlank() || s.nameAr.contains(searchQuery.trim(), ignoreCase = true))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightLavenderBackgroundBrush),
    ) {
        RoyalPageHeader(
            title = stringResource(R.string.section_your_subjects),
            subtitle = selectedTrack.labelAr,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "ابحث عن مادة...",
                            color = SlateMuted,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = GoldHighlight,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DarkInputBg,
                        unfocusedContainerColor = DarkInputBg,
                        focusedBorderColor = GoldLight,
                        unfocusedBorderColor = DarkPurpleBorder,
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
                    val uCount = unitCounts[subject.id] ?: 0
                    WhiteContentCard(
                        onClick = { onOpenSubjectDetail(subject) },
                        shape = RoundedCornerShape(20.dp),
                        glowingPurpleBorder = true,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("subject_card_${subject.id}"),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            SubjectIconTile(iconKey = subject.iconKey, size = 50.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = subject.nameAr,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = PurpleInk,
                                )
                                Text(
                                    text = if (qCount == 0 && examsCount == 0) {
                                        "لم تتم إضافة الأسئلة بعد"
                                    } else {
                                        buildString {
                                            append("$qCount سؤال • $examsCount اختبارات")
                                            if (uCount > 0) append(" • $uCount وحدة")
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateMuted,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(RoyalHeaderBrush),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ChevronLeft,
                                    contentDescription = "فتح المادة",
                                    tint = GoldHighlight,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}
