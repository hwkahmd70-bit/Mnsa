package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Exam
import com.example.data.Question
import com.example.data.StudyTrack
import com.example.data.Subject
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.EmptyStudyCard
import com.example.ui.components.ErrorBlock
import com.example.ui.components.LoadingBlock
import com.example.ui.components.TrackSelectorRow
import com.example.ui.components.parseHexColor
import com.example.ui.components.subjectIconForKey

@Composable
fun HomeScreen(
    profileState: UiState<UserProfile?>,
    subjectsState: UiState<List<Subject>>,
    examsState: UiState<List<Exam>>,
    questionsState: UiState<List<Question>>,
    selectedTrack: StudyTrack,
    isAdmin: Boolean,
    isBusy: Boolean,
    onSelectTrack: (StudyTrack) -> Unit,
    onStartQuickPractice: (StudyTrack, Subject?, List<Question>) -> Unit,
    onStartExam: (Exam, List<Question>) -> Unit,
    onOpenExamsTab: (String?) -> Unit,
    onSeedCurriculum: () -> Unit,
    onSignOut: () -> Unit,
) {
    val profile = (profileState as? UiState.Success)?.data
    val allSubjects = (subjectsState as? UiState.Success)?.data.orEmpty()
    val allExams = (examsState as? UiState.Success)?.data.orEmpty()
    val allQuestions = (questionsState as? UiState.Success)?.data.orEmpty()

    val trackSubjects = allSubjects.filter { it.track == selectedTrack.code && it.published }
    val trackExams = allExams.filter { it.track == selectedTrack.code && it.published }

    val previewBanner = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_banner)
    } else {
        null
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (profile?.displayName.isNullOrBlank()) "أهلاً بك يا بطل"
                        else "مرحباً، ${profile?.displayName}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = selectedTrack.labelAr,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("sign_out_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = stringResource(R.string.cd_sign_out),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Hero Banner with Damascene art
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(188.dp)
                    .clip(RoundedCornerShape(26.dp)),
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_banner,
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    placeholder = previewBanner,
                    error = previewBanner,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xD90A3F34),
                                    Color(0x880F5C4D),
                                    Color(0x220F5C4D),
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        color = Color(0x38E6B866),
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = if (isAdmin) "وضع المشرف • ${selectedTrack.shortLabelAr}" else selectedTrack.labelAr,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFFFE6B0),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "استعد للامتحان الوزاري بثقة",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "اختبارات مؤقتة تحاكي الدورات الرسمية مع تصحيح فوري وشرح مفصل",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xE8F3FAF7),
                            maxLines = 2,
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onStartQuickPractice(selectedTrack, null, allQuestions) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFE6B866),
                                contentColor = Color(0xFF2B1C00),
                            ),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("quick_practice_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "تدريب سريع الآن",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        // Track Selector
        item {
            TrackSelectorRow(
                selectedTrack = selectedTrack,
                onSelectTrack = onSelectTrack,
            )
        }

        // Student Quick KPI Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MiniStatCard(
                    icon = Icons.Outlined.CheckCircle,
                    value = "${profile?.totalExamsTaken ?: 0}",
                    label = stringResource(R.string.stat_exams),
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                MiniStatCard(
                    icon = Icons.Outlined.Bolt,
                    value = "${profile?.accuracyPercent ?: 0}%",
                    label = stringResource(R.string.stat_accuracy),
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                )
                MiniStatCard(
                    icon = Icons.Outlined.EmojiEvents,
                    value = "${profile?.bestScorePercent ?: 0}%",
                    label = stringResource(R.string.stat_best),
                    accent = Color(0xFF1E7E53),
                    modifier = Modifier.weight(1f),
                )
                MiniStatCard(
                    icon = Icons.Outlined.LocalFireDepartment,
                    value = "${profile?.streakDays ?: 0}",
                    label = "النشاط",
                    accent = Color(0xFFC25B1D),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Error or Loading handling
        when (subjectsState) {
            is UiState.Loading -> item { LoadingBlock() }
            is UiState.Error -> item { ErrorBlock(subjectsState.message) }
            is UiState.Success -> {
                if (allSubjects.isEmpty()) {
                    item {
                        EmptyStudyCard(
                            title = stringResource(R.string.empty_catalog_title),
                            message = stringResource(
                                if (isAdmin) R.string.empty_catalog_admin else R.string.empty_catalog_student
                            ),
                            actionLabel = if (isAdmin) stringResource(R.string.seed_curriculum_btn) else null,
                            onAction = if (isAdmin) onSeedCurriculum else null,
                            actionBusy = isBusy,
                        )
                    }
                } else {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "مواد ${selectedTrack.shortLabelAr}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            TextButton(onClick = { onOpenExamsTab(null) }) {
                                Text("عرض الكل")
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }

                    // 2-column subject cards
                    val rows = trackSubjects.chunked(2)
                    items(rows) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            pair.forEach { subject ->
                                val qCount = allQuestions.count { it.subjectId == subject.id && it.published }
                                val eCount = allExams.count { it.subjectId == subject.id && it.published }
                                SubjectGridCard(
                                    subject = subject,
                                    questionCount = qCount.coerceAtLeast(subject.questionCount.toInt()),
                                    examCount = eCount.coerceAtLeast(subject.examCount.toInt()),
                                    onClick = { onOpenExamsTab(subject.id) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Featured Timed Exams
        if (trackExams.isNotEmpty()) {
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "اختبارات مقترحة",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            items(trackExams.take(4), key = { it.id }) { exam ->
                val liveQuestionCount = allQuestions.count { it.examId == exam.id && it.published }
                    .let { if (it > 0) it else exam.questionCount.toInt() }
                ExamSummaryCard(
                    exam = exam,
                    questionCount = liveQuestionCount,
                    onStartClick = { onStartExam(exam, allQuestions) },
                )
            }
        }
    }
}

@Composable
private fun MiniStatCard(
    icon: ImageVector,
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SubjectGridCard(
    subject: Subject,
    questionCount: Int,
    examCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = parseHexColor(subject.colorHex, MaterialTheme.colorScheme.primary)
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 1.dp,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("subject_card_${subject.id}"),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = subjectIconForKey(subject.iconKey),
                    contentDescription = subject.nameAr,
                    tint = accent,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = subject.nameAr,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "$examCount اختبار • $questionCount سؤال",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun ExamSummaryCard(
    exam: Exam,
    questionCount: Int,
    onStartClick: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exam_card_${exam.id}"),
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
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = exam.subjectName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    DifficultyBadge(exam.difficulty)
                }
                if (exam.yearLabel.isNotBlank()) {
                    Text(
                        text = exam.yearLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = exam.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (exam.description.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = exam.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${exam.durationMinutes} د",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Quiz,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "$questionCount سؤال",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Button(
                    onClick = onStartClick,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.height(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("ابدأ", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
