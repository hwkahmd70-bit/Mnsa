package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Bookmark
import com.example.data.Question
import com.example.data.StudyTrack
import com.example.data.Subject
import com.example.data.UiState
import com.example.ui.components.EmptyStudyCard
import com.example.ui.components.RoyalPageHeader
import com.example.ui.components.SubjectIconTile
import com.example.ui.components.TrackBadge
import com.example.ui.components.WhiteContentCard
import androidx.compose.foundation.border
import com.example.ui.theme.DarkGlassElevated
import com.example.ui.theme.DarkInputBg
import com.example.ui.theme.DarkPurpleBorder
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.LightLavenderBackgroundBrush
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleInk
import com.example.ui.theme.RoyalHeaderBrush
import com.example.ui.theme.SlateMuted

/**
 * «مكتبتي» (My Library) screen matching the reference bottom bar:
 * Houses the student's real saved questions/bookmarks and quick access to subjects & units.
 */
@Composable
fun LibraryScreen(
    subjectsState: UiState<List<Subject>>,
    questionsState: UiState<List<Question>>,
    bookmarksState: UiState<List<Bookmark>>,
    selectedTrack: StudyTrack,
    onOpenSubjectExams: (String) -> Unit,
    onOpenQuestionBank: () -> Unit,
    onToggleBookmark: (Question) -> Unit,
) {
    var segment by remember { mutableIntStateOf(0) } // 0 = Saved questions, 1 = Units & Subjects
    val allSubjects = (subjectsState as? UiState.Success)?.data.orEmpty()
        .filter { it.track == selectedTrack.code && it.published }
    val allQuestions = (questionsState as? UiState.Success)?.data.orEmpty()
    val bookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()
    val bookmarkedQuestions = remember(bookmarks, allQuestions) {
        val ids = bookmarks.map { it.questionId }.toSet()
        allQuestions.filter { it.id in ids }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightLavenderBackgroundBrush),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            RoyalPageHeader(
                title = "مكتبتي",
                subtitle = "الأسئلة المحفوظة والوحدات الدراسية لصف ${selectedTrack.shortLabelAr}",
                trailing = {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(ColorWhiteOverlay),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = null,
                            tint = GoldHighlight,
                        )
                    }
                },
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(DarkInputBg)
                    .border(1.dp, DarkPurpleBorder, RoundedCornerShape(16.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LibrarySegmentTab(
                    label = "المحفوظات (${bookmarks.size})",
                    selected = segment == 0,
                    onClick = { segment = 0 },
                    modifier = Modifier.weight(1f),
                )
                LibrarySegmentTab(
                    label = "المواد والوحدات (${allSubjects.size})",
                    selected = segment == 1,
                    onClick = { segment = 1 },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (segment == 0) {
            if (bookmarks.isEmpty()) {
                item {
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        EmptyStudyCard(
                            title = "مكتبتك فارغة حالياً",
                            message = "احفظ الأسئلة المهمة من بنك الأسئلة لتعود إليها وتراجعها بسرعة قبل الامتحان.",
                            actionLabel = "تصفح بنك الأسئلة",
                            onAction = onOpenQuestionBank,
                        )
                    }
                }
            } else {
                items(bookmarks, key = { it.questionId }) { bookmark ->
                    val qMatch = bookmarkedQuestions.firstOrNull { it.id == bookmark.questionId }
                    WhiteContentCard(
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(DarkGlassElevated),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bookmark,
                                    contentDescription = null,
                                    tint = GoldHighlight,
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = bookmark.questionText.ifBlank { qMatch?.text.orEmpty() },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PurpleInk,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TrackBadge(bookmark.track, onLightSurface = true)
                                    Text(
                                        text = bookmark.subjectName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SlateMuted,
                                    )
                                }
                            }
                            if (qMatch != null) {
                                IconButton(
                                    onClick = { onToggleBookmark(qMatch) },
                                    modifier = Modifier.testTag("library_remove_${qMatch.id}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "إزالة من مكتبتي",
                                        tint = ErrorCrimson,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (allSubjects.isEmpty()) {
                item {
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        EmptyStudyCard(
                            title = "لا توجد مواد متاحة",
                            message = "لم يتم نشر مواد لهذا الصف الدراسي بعد.",
                        )
                    }
                }
            } else {
                items(allSubjects, key = { it.id }) { subject ->
                    val unitsCount = allQuestions.filter { it.subjectId == subject.id && it.topicTag.isNotBlank() }
                        .map { it.topicTag }
                        .distinct()
                        .size
                    WhiteContentCard(
                        onClick = { onOpenSubjectExams(subject.id) },
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            SubjectIconTile(iconKey = subject.iconKey, size = 48.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = subject.nameAr,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = PurpleInk,
                                )
                                Text(
                                    text = if (unitsCount > 0) "$unitsCount وحدات/دروس متاحة" else "افتح الاختبارات والمراجعات",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateMuted,
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = null,
                                tint = GoldHighlight,
                            )
                        }
                    }
                }
            }
        }
    }
}

private val ColorWhiteOverlay = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.16f)

@Composable
private fun LibrarySegmentTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) RoyalHeaderBrush else Brush.horizontalGradient(listOf(PureWhite.copy(alpha = 0f), PureWhite.copy(alpha = 0f))))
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
