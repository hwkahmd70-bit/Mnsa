package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.ui.components.RoyalPageHeader
import com.example.ui.components.TrackBadge
import com.example.ui.components.TrackSelectorRow
import com.example.ui.components.WhiteContentCard
import com.example.ui.theme.DarkGlassCard
import com.example.ui.theme.DarkGlassElevated
import com.example.ui.theme.DarkInputBg
import com.example.ui.theme.DarkPurpleBorder
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldOnLightContainer
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LightLavenderBackgroundBrush
import com.example.ui.theme.OnSuccessContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalHeaderBrush
import com.example.ui.theme.RoyalPurpleSoft
import com.example.ui.theme.SlateMuted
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
    onToggleBookmark: (Question) -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    var showSavedOnly by remember { mutableStateOf(false) }

    val allSubjects = (subjectsState as? UiState.Success)?.data.orEmpty()
    val allQuestions = (questionsState as? UiState.Success)?.data.orEmpty()
    val bookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()
    val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.questionId }.toSet() }

    val trackSubjects = allSubjects.filter { it.track == selectedTrack.code && it.published }
    val filteredQuestions = remember(allQuestions, selectedTrack, selectedSubjectId, searchQuery, showSavedOnly, bookmarkedIds) {
        allQuestions.filter { q ->
            val matchesTrack = q.track == selectedTrack.code && q.published
            val matchesSubject = selectedSubjectId == null || q.subjectId == selectedSubjectId
            val matchesSaved = !showSavedOnly || q.id in bookmarkedIds
            val matchesSearch = searchQuery.isBlank() ||
                q.text.contains(searchQuery.trim(), ignoreCase = true) ||
                q.subjectName.contains(searchQuery.trim(), ignoreCase = true) ||
                q.topicTag.contains(searchQuery.trim(), ignoreCase = true)
            matchesTrack && matchesSubject && matchesSaved && matchesSearch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightLavenderBackgroundBrush),
    ) {
        RoyalPageHeader(
            title = "بنك الأسئلة",
            subtitle = "تصفح الأسئلة الوزارية مع الحل والشرح واحفظ المهم للمراجعة",
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // All vs Saved Segmented Toggle
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkInputBg)
                        .border(1.2.dp, DarkPurpleBorder, RoundedCornerShape(16.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    BankSegmentButton(
                        label = "كل الأسئلة",
                        selected = !showSavedOnly,
                        onClick = { showSavedOnly = false },
                        modifier = Modifier.weight(1f),
                    )
                    BankSegmentButton(
                        label = "المحفوظة (${bookmarkedIds.size})",
                        selected = showSavedOnly,
                        onClick = { showSavedOnly = true },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("ابحث في الأسئلة أو المواضيع...", color = SlateMuted) },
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
                        .testTag("question_search_input"),
                )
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
                        BankSubjectChip("الكل", selectedSubjectId == null) { onSelectSubject(null) }
                        trackSubjects.forEach { subj ->
                            BankSubjectChip(subj.nameAr, selectedSubjectId == subj.id) {
                                onSelectSubject(subj.id)
                            }
                        }
                    }
                }
            }

            when {
                questionsState is UiState.Loading -> item { LoadingBlock() }
                questionsState is UiState.Error -> item { ErrorBlock(questionsState.message) }
                filteredQuestions.isEmpty() -> item {
                    EmptyStudyCard(
                        title = if (showSavedOnly) "لا توجد أسئلة محفوظة" else "لا توجد أسئلة مطابقة",
                        message = if (showSavedOnly) {
                            "اضغط على أيقونة الحفظ بجانب أي سؤال للعودة إليه لاحقاً."
                        } else {
                            "جرّب تغيير البحث أو اختيار صف دراسي آخر."
                        },
                    )
                }
                else -> items(filteredQuestions, key = { it.id }) { q ->
                    BankQuestionCard(
                        question = q,
                        isBookmarked = q.id in bookmarkedIds,
                        onToggleBookmark = { onToggleBookmark(q) },
                    )
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun BankSegmentButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) RoyalHeaderBrush else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent)))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = if (selected) GoldHighlight else PureWhite,
        )
    }
}

@Composable
private fun BankSubjectChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) RoyalHeaderBrush else Brush.horizontalGradient(listOf(DarkGlassCard, DarkGlassElevated)))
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
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (selected) GoldHighlight else PureWhite,
        )
    }
}

@Composable
private fun BankQuestionCard(
    question: Question,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    WhiteContentCard(
        shape = RoundedCornerShape(20.dp),
        glowingPurpleBorder = true,
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TrackBadge(question.track, onLightSurface = true)
                    DifficultyBadge(question.difficulty, lightSurface = true)
                    if (question.topicTag.isNotBlank()) {
                        Surface(
                            color = RoyalPurpleSoft,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = question.topicTag,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = GoldHighlight,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("bookmark_${question.id}"),
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark),
                        tint = if (isBookmarked) GoldHighlight else SlateMuted,
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = question.text,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = PureWhite,
            )

            Spacer(Modifier.height(6.dp))

            TextButton(
                onClick = { expanded = !expanded },
                colors = ButtonDefaults.textButtonColors(contentColor = GoldHighlight),
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lightbulb,
                    contentDescription = null,
                    tint = GoldHighlight,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (expanded) "إخفاء الإجابة والشرح" else "إظهار الإجابة والشرح",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val correctText = question.modelAnswer.ifBlank {
                        question.options.getOrNull(question.correctIndex.toInt()).orEmpty()
                    }
                    Surface(
                        color = SuccessContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = SuccessGreen,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "الإجابة الصحيحة: $correctText",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = OnSuccessContainer,
                            )
                        }
                    }
                    if (question.explanation.isNotBlank()) {
                        Surface(
                            color = GoldOnLightContainer,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = PureWhite,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
