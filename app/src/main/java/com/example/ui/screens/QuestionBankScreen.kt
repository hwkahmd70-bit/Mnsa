package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import com.example.data.Bookmark
import com.example.data.Question
import com.example.data.StudyTrack
import com.example.data.Subject
import com.example.data.UiState
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.EmptyStudyCard
import com.example.ui.components.ErrorBlock
import com.example.ui.components.LoadingBlock
import com.example.ui.components.TrackSelectorRow
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen

@Composable
fun QuestionBankScreen(
    subjectsState: UiState<List<Subject>>,
    questionsState: UiState<List<Question>>,
    bookmarksState: UiState<List<Bookmark>>,
    selectedTrack: StudyTrack,
    selectedSubjectId: String?,
    onSelectTrack: (StudyTrack) -> Unit,
    onSelectSubject: (String?) -> Unit,
    onToggleBookmark: (Question, Boolean) -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    var showBookmarksOnly by remember { mutableStateOf(false) }

    val subjects = (subjectsState as? UiState.Success)?.data
        .orEmpty()
        .filter { it.track == selectedTrack.code && it.published }
    val bookmarkedIds = (bookmarksState as? UiState.Success)?.data
        .orEmpty()
        .map { it.questionId }
        .toSet()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "بنك الأسئلة",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "تصفح الأسئلة الوزارية مع الحل والشرح واحفظ المهم منها للمراجعة",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = !showBookmarksOnly,
                    onClick = { showBookmarksOnly = false },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                ) {
                    Text("الكل")
                }
                SegmentedButton(
                    selected = showBookmarksOnly,
                    onClick = { showBookmarksOnly = true },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                ) {
                    Text("المحفوظة (${bookmarkedIds.size})")
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("ابحث في الأسئلة أو المواضيع...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("question_search_input"),
            )
        }

        if (!showBookmarksOnly) {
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
        }

        when (questionsState) {
            is UiState.Loading -> item { LoadingBlock() }
            is UiState.Error -> item { ErrorBlock(questionsState.message) }
            is UiState.Success -> {
                val query = searchQuery.trim().lowercase()
                val filtered = questionsState.data.filter { q ->
                    q.published &&
                        (if (showBookmarksOnly) q.id in bookmarkedIds else q.track == selectedTrack.code) &&
                        (showBookmarksOnly || selectedSubjectId == null || q.subjectId == selectedSubjectId) &&
                        (query.isEmpty() || q.text.lowercase().contains(query) ||
                            q.topicTag.lowercase().contains(query) ||
                            q.subjectName.lowercase().contains(query))
                }
                if (filtered.isEmpty()) {
                    item {
                        EmptyStudyCard(
                            title = if (showBookmarksOnly) "لا توجد أسئلة محفوظة" else "لا توجد أسئلة مطابقة",
                            message = if (showBookmarksOnly) "اضغط على أيقونة الحفظ بجانب أي سؤال لتجده هنا بسهولة وقت المراجعة."
                            else "جرب تغيير المادة أو عبارة البحث.",
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { q ->
                        QuestionBankCard(
                            question = q,
                            isBookmarked = q.id in bookmarkedIds,
                            onToggleBookmark = { onToggleBookmark(q, q.id in bookmarkedIds) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestionBankCard(
    question: Question,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = question.subjectName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    DifficultyBadge(question.difficulty)
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark),
                        tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = question.text,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (question.topicTag.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "الموضوع: ${question.topicTag}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Lightbulb,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (expanded) "إخفاء الإجابة والشرح" else "عرض الإجابة الصحيحة والشرح",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val correctOpt = question.options.getOrElse(question.correctIndex.toInt()) { "" }
                    Surface(
                        color = SuccessContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "الإجابة الصحيحة: $correctOpt",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SuccessGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                    if (question.explanation.isNotBlank()) {
                        Text(
                            text = question.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
