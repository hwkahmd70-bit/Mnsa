package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.data.Exam
import com.example.data.Question
import com.example.data.StudyTrack
import com.example.data.Subject
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.EmptyStudyCard
import com.example.ui.components.ErrorBlock
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.LoadingBlock
import com.example.ui.components.MetallicGoldButton
import com.example.ui.components.RoyalGoldCard
import com.example.ui.components.RoyalSectionHeader
import com.example.ui.components.SubjectIconTile
import com.example.ui.components.TrackBadge
import com.example.ui.components.WhiteContentCard
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MutedTextOnNavy
import com.example.ui.theme.NavyInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBackgroundBrush
import com.example.ui.theme.RoyalNavyCard
import com.example.ui.theme.RoyalNavyDeep
import com.example.ui.theme.RoyalNavyElevated
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftTextOnNavy
import com.example.ui.theme.SubjectBlue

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
    onStartQuickPractice: () -> Unit,
    onStartExam: (Exam) -> Unit,
    onOpenSubjectsTab: () -> Unit,
    onOpenExamsTab: (String?) -> Unit,
    onOpenStatsTab: () -> Unit,
    onOpenProfileTab: () -> Unit,
    onOpenAdminTab: () -> Unit,
    onSeedCurriculum: () -> Unit,
    onSignOut: () -> Unit,
) {
    val profile = (profileState as? UiState.Success)?.data
    val allSubjects = (subjectsState as? UiState.Success)?.data.orEmpty()
    val allExams = (examsState as? UiState.Success)?.data.orEmpty()
    val allQuestions = (questionsState as? UiState.Success)?.data.orEmpty()

    val trackSubjects = allSubjects.filter { it.track == selectedTrack.code && it.published }
    val trackExams = allExams.filter { it.track == selectedTrack.code && it.published }
    val examQuestionCounts = allQuestions.filter { it.published }.groupingBy { it.examId }.eachCount()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalBackgroundBrush),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Royal Navy Header Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(RoyalNavyCard)
                            .border(1.2.dp, GoldBorder.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        val preview = if (LocalInspectionMode.current) painterResource(R.drawable.ic_syrian_exams_fg) else null
                        if (LocalInspectionMode.current && preview != null) {
                            Image(
                                painter = preview,
                                contentDescription = stringResource(R.string.cd_app_illustration),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            AsyncImage(
                                model = R.drawable.ic_syrian_exams_fg,
                                contentDescription = stringResource(R.string.cd_app_illustration),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val greetingName = profile?.displayName?.takeIf { it.isNotBlank() }?.substringBefore(" ")
                        Text(
                            text = if (greetingName != null) "أهلاً بك يا $greetingName" else selectedTrack.labelAr,
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldLight,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isAdmin) {
                        IconButton(
                            onClick = onOpenAdminTab,
                            modifier = Modifier.testTag("home_admin_shortcut"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AdminPanelSettings,
                                contentDescription = stringResource(R.string.nav_admin),
                                tint = GoldHighlight,
                            )
                        }
                    }
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("sign_out_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = stringResource(R.string.cd_sign_out),
                            tint = SoftTextOnNavy,
                        )
                    }
                }
            }
        }

        // Luxury Hero Banner ("مستقبلك يبدأ من هنا")
        item {
            HeroBannerCard(
                trackLabel = selectedTrack.labelAr,
                isBusy = isBusy,
                onStartQuickPractice = onStartQuickPractice,
            )
        }

        // 2×2 Dark Navy Gold-Bordered Quick Action Grid (matching reference image)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    QuickActionTile(
                        icon = Icons.Rounded.MenuBook,
                        title = stringResource(R.string.quick_subjects),
                        subtitle = "${trackSubjects.size} مواد",
                        onClick = onOpenSubjectsTab,
                        testTag = "quick_subjects_tile",
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.Assignment,
                        title = stringResource(R.string.quick_exams),
                        subtitle = "${trackExams.size} اختبارات",
                        onClick = { onOpenExamsTab(null) },
                        testTag = "quick_exams_tile",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    QuickActionTile(
                        icon = Icons.Rounded.BarChart,
                        title = stringResource(R.string.quick_results),
                        subtitle = "${profile?.totalExamsTaken ?: 0} محاولة",
                        onClick = onOpenStatsTab,
                        testTag = "quick_results_tile",
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.Person,
                        title = stringResource(R.string.quick_profile),
                        subtitle = selectedTrack.shortLabelAr,
                        onClick = onOpenProfileTab,
                        testTag = "quick_profile_tile",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Grade Sections ("أقسام الصفوف") matching reference cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                RoyalSectionHeader(
                    title = stringResource(R.string.section_grades),
                    actionLabel = "المواد",
                    onAction = onOpenSubjectsTab,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GradeSectionCard(
                        track = StudyTrack.BAC_SCI,
                        icon = Icons.Rounded.Biotech,
                        selected = selectedTrack == StudyTrack.BAC_SCI,
                        accent = SubjectBlue,
                        onClick = { onSelectTrack(StudyTrack.BAC_SCI) },
                        modifier = Modifier.weight(1f),
                    )
                    GradeSectionCard(
                        track = StudyTrack.BAC_LIT,
                        icon = Icons.Rounded.HistoryEdu,
                        selected = selectedTrack == StudyTrack.BAC_LIT,
                        accent = GoldPrimary,
                        onClick = { onSelectTrack(StudyTrack.BAC_LIT) },
                        modifier = Modifier.weight(1f),
                    )
                    GradeSectionCard(
                        track = StudyTrack.GRADE_9,
                        icon = Icons.Rounded.School,
                        selected = selectedTrack == StudyTrack.GRADE_9,
                        accent = GoldLight,
                        onClick = { onSelectTrack(StudyTrack.GRADE_9) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Real Student KPI Strip
        item {
            RoyalGoldCard(contentPadding = PaddingValues(vertical = 14.dp, horizontal = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    KpiStatItem(
                        icon = Icons.Outlined.Quiz,
                        value = "${profile?.totalExamsTaken ?: 0}",
                        label = stringResource(R.string.stat_exams),
                    )
                    KpiStatItem(
                        icon = Icons.Outlined.Verified,
                        value = "${profile?.accuracyPercent ?: 0}%",
                        label = stringResource(R.string.stat_accuracy),
                    )
                    KpiStatItem(
                        icon = Icons.Outlined.LocalFireDepartment,
                        value = "${profile?.bestScorePercent ?: 0}%",
                        label = stringResource(R.string.stat_best),
                    )
                }
            }
        }

        when {
            subjectsState is UiState.Loading || examsState is UiState.Loading -> {
                item { LoadingBlock() }
            }
            subjectsState is UiState.Error -> {
                item { ErrorBlock(subjectsState.message) }
            }
            examsState is UiState.Error -> {
                item { ErrorBlock(examsState.message) }
            }
            allSubjects.isEmpty() -> {
                item {
                    EmptyStudyCard(
                        title = stringResource(R.string.empty_catalog_title),
                        message = if (isAdmin) {
                            stringResource(R.string.empty_catalog_admin)
                        } else {
                            stringResource(R.string.empty_catalog_student)
                        },
                        actionLabel = if (isAdmin) stringResource(R.string.seed_curriculum_btn) else null,
                        onAction = if (isAdmin && !isBusy) onSeedCurriculum else null,
                    )
                }
            }
            else -> {
                // Featured subjects horizontal strip
                if (trackSubjects.isNotEmpty()) {
                    item {
                        RoyalSectionHeader(
                            title = "مواد ${selectedTrack.labelAr}",
                            actionLabel = "عرض الكل",
                            onAction = onOpenSubjectsTab,
                        )
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(trackSubjects, key = { it.id }) { subject ->
                                WhiteContentCard(
                                    onClick = { onOpenExamsTab(subject.id) },
                                    contentPadding = PaddingValues(14.dp),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.width(136.dp),
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        SubjectIconTile(iconKey = subject.iconKey, size = 48.dp)
                                        Spacer(Modifier.height(10.dp))
                                        Text(
                                            text = subject.nameAr,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = NavyInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Featured real exams
                if (trackExams.isNotEmpty()) {
                    item {
                        RoyalSectionHeader(
                            title = "أبرز الاختبارات المتاحة",
                            actionLabel = "الاختبارات",
                            onAction = { onOpenExamsTab(null) },
                        )
                    }
                    items(trackExams.take(4), key = { it.id }) { exam ->
                        FeaturedExamRow(
                            exam = exam,
                            questionCount = examQuestionCounts[exam.id] ?: 0,
                            onStart = { onStartExam(exam) },
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun HeroBannerCard(
    trackLabel: String,
    isBusy: Boolean,
    onStartQuickPractice: () -> Unit,
) {
    val previewBanner = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_banner)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(198.dp)
            .shadow(12.dp, RoundedCornerShape(24.dp), spotColor = GoldPrimary.copy(alpha = 0.28f))
            .clip(RoundedCornerShape(24.dp))
            .border(1.2.dp, GoldBorder.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
            .background(RoyalNavyDeep),
    ) {
        if (LocalInspectionMode.current && previewBanner != null) {
            Image(
                painter = previewBanner,
                contentDescription = stringResource(R.string.cd_hero_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            AsyncImage(
                model = R.drawable.img_hero_banner,
                contentDescription = stringResource(R.string.cd_hero_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Gradient scrim for crisp Arabic headline contrast on the right (start in RTL)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.42f to RoyalNavyDeep.copy(alpha = 0.55f),
                            1.0f to RoyalNavyDeep.copy(alpha = 0.90f),
                        )
                    )
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start,
        ) {
            GoldPillBadge(text = trackLabel)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.hero_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = PureWhite,
                )
                MetallicGoldButton(
                    text = stringResource(R.string.hero_cta),
                    icon = Icons.Rounded.PlayArrow,
                    enabled = !isBusy,
                    height = 48.dp,
                    onClick = onStartQuickPractice,
                    testTag = "quick_practice_button",
                )
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    RoyalGoldCard(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        borderWidth = 1.dp,
        contentPadding = PaddingValues(vertical = 18.dp, horizontal = 12.dp),
        modifier = modifier.testTag(testTag),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(RoyalNavyDeep.copy(alpha = 0.65f))
                    .border(1.dp, GoldPrimary.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = GoldHighlight,
                    modifier = Modifier.size(26.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = PureWhite,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = GoldLight.copy(alpha = 0.9f),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun GradeSectionCard(
    track: StudyTrack,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = if (selected) RoyalNavyElevated else RoyalNavyCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) GoldHighlight else GoldBorder.copy(alpha = 0.4f),
        ),
        shadowElevation = if (selected) 8.dp else 2.dp,
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("home_track_${track.code}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.18f))
                    .border(1.dp, accent.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) GoldHighlight else PureWhite,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = track.shortLabelAr,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) GoldHighlight else PureWhite,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun KpiStatItem(
    icon: ImageVector,
    value: String,
    label: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = GoldHighlight,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = PureWhite,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedTextOnNavy,
        )
    }
}

@Composable
private fun FeaturedExamRow(
    exam: Exam,
    questionCount: Int,
    onStart: () -> Unit,
) {
    WhiteContentCard(
        onClick = onStart,
        contentPadding = PaddingValues(16.dp),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(RoyalNavyDeep),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Assignment,
                    contentDescription = null,
                    tint = GoldHighlight,
                    modifier = Modifier.size(24.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exam.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = NavyInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = exam.subjectName,
                        style = MaterialTheme.typography.labelMedium,
                        color = SlateMuted,
                    )
                    DifficultyBadge(exam.difficulty, lightSurface = true)
                    TrackBadge(exam.track, onLightSurface = true)
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = SlateMuted,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "${exam.durationMinutes} د",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateMuted,
                        )
                    }
                    Text(
                        text = "$questionCount سؤال",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateMuted,
                    )
                }
            }
            MetallicGoldButton(
                text = "ابدأ",
                onClick = onStart,
                height = 48.dp,
                shape = RoundedCornerShape(14.dp),
            )
        }
    }
}
