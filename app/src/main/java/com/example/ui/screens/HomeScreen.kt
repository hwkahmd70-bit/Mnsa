package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.ui.components.EmptyStudyCard
import com.example.ui.components.ErrorBlock
import com.example.ui.components.LavenderQuickPill
import com.example.ui.components.LoadingBlock
import com.example.ui.components.SubjectIconTile
import com.example.ui.components.TrackSelectorRow
import com.example.ui.theme.CosmicBackgroundBrush
import com.example.ui.theme.DarkGlassCard
import com.example.ui.theme.DarkGlassElevated
import com.example.ui.theme.DarkGlassSurface
import com.example.ui.theme.DarkPurpleBorder
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldMetallicBrush
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.OnGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleGlowBorderBrush
import com.example.ui.theme.RoyalPillHeaderBrush
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.RoyalPurpleGlow
import com.example.ui.theme.SlateMuted

/**
 * Unified Dark Mode reproduction of the attached Royal Purple & Gold Home reference:
 * - Curved cosmic purple hero header with bookshelf backdrop, gold swoosh ribbons, open-book+star emblem,
 *   metallic title, tagline, student greeting, and circular glass Settings + QR buttons
 * - 3 floating dark-glass cards overlapping the bottom curve:
 *   Right: مراجعة اليوم | Center: المساعد الذكي (AI chip) | Left: اللوحة الأولى (trophy with golden laurels)
 * - Overlapping purple "موادك الدراسية" pill above subject rows with real counts & circular ChevronLeft button
 * - 3 bottom quick-action pills: بنك الأسئلة / الإحصائيات / التحديات
 */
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
    onOpenBankTab: () -> Unit = {},
    onOpenStatsTab: () -> Unit,
    onOpenChallengesTab: () -> Unit = {},
    onOpenProfileTab: () -> Unit,
    onOpenAdminTab: () -> Unit,
    onOpenSubjectDetail: (Subject) -> Unit = { onOpenExamsTab(it.id) },
    onOpenStudentAiTutor: () -> Unit = {},
    onSeedCurriculum: () -> Unit,
    onSignOut: () -> Unit,
) {
    val allSubjects = (subjectsState as? UiState.Success)?.data.orEmpty()
    val allExams = (examsState as? UiState.Success)?.data.orEmpty()
    val allQuestions = (questionsState as? UiState.Success)?.data.orEmpty()
    val profile = (profileState as? UiState.Success)?.data

    val trackSubjects = allSubjects.filter { it.track == selectedTrack.code && it.published }
    val trackExams = allExams.filter { it.track == selectedTrack.code && it.published }
    val questionCountsBySubject = allQuestions.filter { it.published }.groupingBy { it.subjectId }.eachCount()

    var showQrDialog by remember { mutableStateOf(false) }

    val featuredExam = trackExams.firstOrNull()
    val studentName = profile?.displayName?.takeIf { it.isNotBlank() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicBackgroundBrush),
        contentPadding = PaddingValues(bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Curved Royal Purple Hero Banner with 3 floating dark-glass cards overlapping bottom edge
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                ReferencePurpleHeroHeader(
                    studentGreeting = studentName?.let { "أهلاً، $it • ${selectedTrack.shortLabelAr}" },
                    onOpenSettings = onOpenProfileTab,
                    onOpenQr = { showQrDialog = true },
                )

                // 3 Floating Cards matching the Home Reference (RTL order: Right -> Center -> Left)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(top = 158.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    // Right in RTL: مراجعة اليوم
                    FloatingHeroCard(
                        title = "مراجعة\nاليوم",
                        subtitle = null,
                        onClick = { if (!isBusy) onStartQuickPractice() },
                        testTag = "quick_practice_button",
                        modifier = Modifier.weight(1f),
                        iconContent = {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = GoldHighlight,
                                modifier = Modifier.size(30.dp),
                            )
                        },
                    )

                    // Center: المساعد الذكي (AI Chip)
                    FloatingHeroCard(
                        title = "المساعد الذكي",
                        subtitle = "اسأل وتعلم ...",
                        onClick = onOpenStudentAiTutor,
                        testTag = "home_student_ai_tutor_button",
                        modifier = Modifier.weight(1.08f),
                        iconContent = {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(RoyalPillHeaderBrush)
                                    .border(1.2.dp, GoldLight, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Memory,
                                    contentDescription = "المساعد الذكي",
                                    tint = GoldHighlight,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        },
                    )

                    // Left in RTL: اللوحة الأولى / Featured Exam with Trophy & Laurels
                    FloatingHeroCard(
                        title = "اللوحة الأولى",
                        subtitle = featuredExam?.subjectName ?: "التحديات والإنجاز",
                        onClick = {
                            if (featuredExam != null) onStartExam(featuredExam)
                            else onOpenChallengesTab()
                        },
                        testTag = "home_featured_trophy_card",
                        modifier = Modifier.weight(1.04f),
                        iconContent = {
                            TrophyWithLaurelsIcon()
                        },
                    )
                }
            }
        }

        // Track Selector pills (التاسع / العلمي / الأدبي)
        item {
            TrackSelectorRow(
                selectedTrack = selectedTrack,
                onSelectTrack = onSelectTrack,
                modifier = Modifier.padding(horizontal = 14.dp),
            )
        }

        // 2. Main "موادك الدراسية" Dark Glass Card with overlapping Royal Purple Pill Header
        item {
            when {
                subjectsState is UiState.Loading -> Box(Modifier.padding(horizontal = 14.dp)) { LoadingBlock() }
                subjectsState is UiState.Error -> Box(Modifier.padding(horizontal = 14.dp)) { ErrorBlock(subjectsState.message) }
                allSubjects.isEmpty() -> Box(Modifier.padding(horizontal = 14.dp)) {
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
                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                    ) {
                        Surface(
                            color = DarkGlassCard,
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.3.dp, PurpleGlowBorderBrush),
                            shadowElevation = 10.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 18.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 30.dp, bottom = 8.dp),
                            ) {
                                val displayedSubjects = trackSubjects.ifEmpty { allSubjects.take(6) }
                                displayedSubjects.forEachIndexed { idx, subject ->
                                    val qCount = questionCountsBySubject[subject.id] ?: subject.questionCount.toInt()
                                    ReferenceSubjectRow(
                                        subject = subject,
                                        questionCount = qCount,
                                        onClick = { onOpenSubjectDetail(subject) },
                                    )
                                    if (idx < displayedSubjects.lastIndex) {
                                        HorizontalDivider(
                                            color = DarkPurpleBorder.copy(alpha = 0.45f),
                                            thickness = 1.dp,
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // Overlapping Royal Purple Pill Header on start (right in RTL)
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .shadow(10.dp, RoundedCornerShape(50), spotColor = RoyalPurpleGlow.copy(alpha = 0.55f))
                                .clip(RoundedCornerShape(50))
                                .background(RoyalPillHeaderBrush)
                                .border(1.2.dp, GoldLight.copy(alpha = 0.78f), RoundedCornerShape(50))
                                .clickable(onClick = onOpenSubjectsTab)
                                .padding(horizontal = 18.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LibraryBooks,
                                contentDescription = null,
                                tint = GoldHighlight,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = stringResource(R.string.section_your_subjects),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite,
                            )
                        }
                    }
                }
            }
        }

        // 3. Bottom 3 Quick-Action Pills matching reference (بنك الأسئلة / الإحصائيات / التحديات)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LavenderQuickPill(
                    label = stringResource(R.string.nav_bank),
                    icon = Icons.Rounded.Star,
                    iconTint = GoldLight,
                    onClick = onOpenBankTab,
                    testTag = "home_bank_pill",
                    modifier = Modifier.weight(1f),
                )
                LavenderQuickPill(
                    label = stringResource(R.string.nav_stats),
                    icon = Icons.Rounded.BarChart,
                    iconTint = RoyalPurpleGlow,
                    onClick = onOpenStatsTab,
                    testTag = "home_stats_pill",
                    modifier = Modifier.weight(1f),
                )
                LavenderQuickPill(
                    label = stringResource(R.string.nav_challenges),
                    icon = Icons.Rounded.EmojiEvents,
                    iconTint = GoldPrimary,
                    onClick = onOpenChallengesTab,
                    testTag = "home_challenges_pill",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Admin quick entry banner ONLY for verified admin/owner
        if (isAdmin) {
            item {
                Surface(
                    color = DarkGlassElevated,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.8f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .clickable(onClick = onOpenAdminTab)
                        .testTag("home_admin_shortcut"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(GoldPrimary.copy(alpha = 0.18f))
                                    .border(1.dp, GoldHighlight.copy(alpha = 0.7f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.School,
                                    contentDescription = null,
                                    tint = GoldHighlight,
                                )
                            }
                            Column {
                                Text(
                                    text = "لوحة الإدارة وغرفة المالك",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = GoldHighlight,
                                )
                                Text(
                                    text = "${allSubjects.size} مادة • ${allExams.size} اختبار • ${allQuestions.size} سؤال",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateMuted,
                                )
                            }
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

    if (showQrDialog) {
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            containerColor = DarkGlassCard,
            titleContentColor = PureWhite,
            textContentColor = SlateMuted,
            shape = RoundedCornerShape(24.dp),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCode2,
                        contentDescription = null,
                        tint = GoldHighlight,
                    )
                    Text(
                        text = stringResource(R.string.app_name),
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                    )
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .size(144.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(DarkGlassSurface)
                            .border(1.8.dp, GoldPrimary, RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCode2,
                            contentDescription = stringResource(R.string.cd_qr_code),
                            tint = GoldHighlight,
                            modifier = Modifier.size(104.dp),
                        )
                    }
                    Text(
                        text = "معرّف الطالب: ${profile?.displayName?.ifBlank { "زائر" } ?: "زائر"}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite,
                    )
                    Text(
                        text = "الصف الحالي: ${selectedTrack.labelAr}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "الدقة الإجمالية: ${profile?.accuracyPercent ?: 0}%  •  الاختبارات: ${profile?.totalExamsTaken ?: 0}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldHighlight,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showQrDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("إغلاق", fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}

@Composable
private fun ReferencePurpleHeroHeader(
    studentGreeting: String?,
    onOpenSettings: () -> Unit,
    onOpenQr: () -> Unit,
) {
    val previewBanner = if (LocalInspectionMode.current) painterResource(R.drawable.img_purple_books_banner) else null
    val previewEmblem = if (LocalInspectionMode.current) painterResource(R.drawable.ic_emblem_book_star) else null

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(222.dp)
            .clip(RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A003D), Color(0xFF3A0278), Color(0xFF56089E))
                )
            ),
    ) {
        if (LocalInspectionMode.current && previewBanner != null) {
            Image(
                painter = previewBanner,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.24f,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            AsyncImage(
                model = R.drawable.img_purple_books_banner,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.24f,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Golden swoosh ribbons & soft radial glow matching reference header
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val goldTopPath = Path().apply {
                moveTo(w * 0.62f, 0f)
                quadraticTo(w * 0.84f, h * 0.16f, w, h * 0.24f)
            }
            drawPath(
                path = goldTopPath,
                brush = Brush.horizontalGradient(listOf(GoldDeep, GoldHighlight, GoldPrimary)),
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
            )
            val bottomGlow = Path().apply {
                moveTo(0f, h * 0.78f)
                quadraticTo(w * 0.48f, h * 0.96f, w, h * 0.85f)
            }
            drawPath(
                path = bottomGlow,
                brush = Brush.horizontalGradient(listOf(GoldHighlight.copy(alpha = 0.75f), GoldPrimary, Color.Transparent)),
                style = Stroke(width = 2.8.dp.toPx()),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GoldLight.copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(w * 0.18f, h * 0.38f),
                    radius = 180f,
                ),
                center = Offset(w * 0.18f, h * 0.38f),
                radius = 180f,
            )
        }

        // Top Content Row (RTL: Right=Emblem, Center=Title+Tagline+Greeting, Left=QR+Settings)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .shadow(12.dp, CircleShape, spotColor = GoldPrimary.copy(alpha = 0.6f))
                    .clip(CircleShape)
                    .border(1.4.dp, GoldLight.copy(alpha = 0.8f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (LocalInspectionMode.current && previewEmblem != null) {
                    Image(
                        painter = previewEmblem,
                        contentDescription = stringResource(R.string.cd_app_illustration),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    AsyncImage(
                        model = R.drawable.ic_emblem_book_star,
                        contentDescription = stringResource(R.string.cd_app_illustration),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "منصة",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "الاختبارات",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite,
                    )
                    Text(
                        text = "السورية",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            brush = GoldMetallicBrush,
                        ),
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = PureWhite.copy(alpha = 0.92f),
                    maxLines = 1,
                )
                if (!studentGreeting.isNullOrBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = studentGreeting,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = GoldHighlight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(74.dp)
                        .height(2.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(listOf(Color.Transparent, GoldHighlight, Color.Transparent))
                        ),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HeaderGlassCircleButton(
                    icon = Icons.Outlined.QrCode2,
                    contentDescription = stringResource(R.string.cd_qr_code),
                    onClick = onOpenQr,
                    testTag = "home_qr_button",
                )
                HeaderGlassCircleButton(
                    icon = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    onClick = onOpenSettings,
                    testTag = "home_settings_button",
                )
            }
        }
    }
}

@Composable
private fun HeaderGlassCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(RoyalPurpleDeep.copy(alpha = 0.72f))
            .border(1.2.dp, GoldLight.copy(alpha = 0.55f), CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = PureWhite,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun FloatingHeroCard(
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    iconContent: @Composable () -> Unit,
) {
    Surface(
        color = DarkGlassElevated,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.6.dp, PurpleGlowBorderBrush),
        shadowElevation = 12.dp,
        modifier = modifier
            .heightIn(min = 104.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 11.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            iconContent()
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = null,
                    tint = GoldHighlight,
                    modifier = Modifier.size(15.dp),
                )
            }
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun TrophyWithLaurelsIcon() {
    Box(
        modifier = Modifier.size(width = 58.dp, height = 34.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cy = size.height * 0.56f
            val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            // Left golden laurel arc
            val leftPath = Path().apply {
                moveTo(size.width * 0.24f, size.height * 0.88f)
                quadraticTo(size.width * 0.08f, cy, size.width * 0.20f, size.height * 0.14f)
            }
            drawPath(leftPath, color = GoldPrimary, style = stroke)
            // Right golden laurel arc
            val rightPath = Path().apply {
                moveTo(size.width * 0.76f, size.height * 0.88f)
                quadraticTo(size.width * 0.92f, cy, size.width * 0.80f, size.height * 0.14f)
            }
            drawPath(rightPath, color = GoldPrimary, style = stroke)
        }
        Icon(
            imageVector = Icons.Rounded.EmojiEvents,
            contentDescription = stringResource(R.string.cd_trophy_gold),
            tint = GoldHighlight,
            modifier = Modifier.size(28.dp),
        )
    }
}

@Composable
private fun ReferenceSubjectRow(
    subject: Subject,
    questionCount: Int,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SubjectIconTile(iconKey = subject.iconKey, size = 48.dp)

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = subject.nameAr,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Description,
                    contentDescription = null,
                    tint = SlateMuted,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = if (questionCount == 0) "لم تتم إضافة الأسئلة بعد" else "$questionCount سؤال",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted,
                )
            }
        }

        // Left in RTL: Signature deep royal purple circle button with ChevronLeft
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF6B14BD), Color(0xFF36026F)))
                )
                .border(1.2.dp, GoldLight.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.ChevronLeft,
                contentDescription = "فتح ${subject.nameAr}",
                tint = GoldHighlight,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}
