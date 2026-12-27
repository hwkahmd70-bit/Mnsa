package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Bookmark
import com.example.data.Exam
import com.example.data.ExamAttempt
import com.example.data.ExamResultSummary
import com.example.data.Question
import com.example.data.StudyTrack
import com.example.data.Subject
import com.example.data.SyrianSeedData
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.screens.ExamResultScreen
import com.example.ui.screens.ExamRunnerScreen
import com.example.ui.screens.ExamsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuestionBankScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.SubjectsScreen
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MutedTextOnNavy
import com.example.ui.theme.OnGold
import com.example.ui.theme.RoyalBackgroundBrush
import com.example.ui.theme.RoyalNavyCard
import com.example.ui.theme.RoyalNavyDeep
import com.example.ui.theme.RoyalNavyMidnight
import com.example.ui.theme.SoftTextOnNavy
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class GuestNavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

/**
 * Purely in-memory Guest experience powered by the bundled Syrian curriculum (SyrianSeedData).
 * Keeps Firestore security rules strictly locked behind Google Sign-In with zero anonymous auth.
 */
@Composable
fun GuestAppContent(
    onExitGuestMode: () -> Unit,
) {
    val guestLabel = stringResource(R.string.guest_display_name)
    val subjects = remember {
        SyrianSeedData.subjects.map { s ->
            Subject(
                id = s.id,
                nameAr = s.nameAr,
                track = s.track,
                iconKey = s.iconKey,
                colorHex = s.colorHex,
                orderIndex = s.orderIndex,
                published = true,
            )
        }
    }
    val exams = remember {
        SyrianSeedData.exams.map { e ->
            Exam(
                id = e.id,
                title = e.title,
                description = e.description,
                track = e.track,
                subjectId = e.subjectId,
                subjectName = e.subjectName,
                durationMinutes = e.durationMinutes,
                difficulty = e.difficulty,
                yearLabel = e.yearLabel,
                published = true,
            )
        }
    }
    val questions = remember {
        SyrianSeedData.questions.map { q ->
            Question(
                id = q.id,
                track = q.track,
                subjectId = q.subjectId,
                subjectName = q.subjectName,
                examId = q.examId,
                text = q.text,
                options = q.options,
                correctIndex = q.correctIndex,
                explanation = q.explanation,
                difficulty = q.difficulty,
                topicTag = q.topicTag,
                published = true,
            )
        }
    }

    var activeTab by rememberSaveable { mutableStateOf(AppTab.HOME) }
    var selectedTrackCode by rememberSaveable { mutableStateOf(StudyTrack.BAC_SCI.code) }
    val selectedTrack = StudyTrack.fromCode(selectedTrackCode)

    var selectedExamSubjectId by remember { mutableStateOf<String?>(null) }
    var selectedBankSubjectId by remember { mutableStateOf<String?>(null) }
    var attempts by remember { mutableStateOf<List<ExamAttempt>>(emptyList()) }
    var bookmarks by remember { mutableStateOf<List<Bookmark>>(emptyList()) }
    var activeSession by remember { mutableStateOf<ActiveExamSession?>(null) }
    var examResult by remember { mutableStateOf<ExamResultSummary?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val showMessage: (String) -> Unit = { msg ->
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    // Countdown timer while a guest exam session is active
    LaunchedEffect(activeSession?.examId, activeSession?.isSubmitting) {
        while (activeSession != null && activeSession?.isSubmitting == false) {
            delay(1000L)
            val current = activeSession ?: break
            if (current.isSubmitting) break
            if (current.remainingSeconds <= 1) {
                activeSession = current.copy(remainingSeconds = 0, isSubmitting = true)
                val correctCount = current.questions.count { q ->
                    current.selectedAnswers[q.id] == q.correctIndex.toInt()
                }
                val total = current.questions.size
                val percent = if (total > 0) ((correctCount * 100) / total).coerceIn(0, 100) else 0
                val elapsed = current.totalSeconds.coerceAtLeast(1)
                attempts = listOf(
                    ExamAttempt(
                        id = "guest_${System.currentTimeMillis()}",
                        examId = current.examId,
                        examTitle = current.title,
                        subjectId = current.subjectId,
                        subjectName = current.subjectName,
                        track = current.track.code,
                        score = correctCount.toLong(),
                        totalQuestions = total.toLong(),
                        scorePercent = percent.toLong(),
                        durationSeconds = elapsed.toLong(),
                        mode = current.mode,
                    )
                ) + attempts
                examResult = ExamResultSummary(
                    examTitle = current.title,
                    subjectName = current.subjectName,
                    track = current.track,
                    score = correctCount,
                    totalQuestions = total,
                    scorePercent = percent,
                    durationSeconds = elapsed,
                    questions = current.questions,
                    selectedAnswers = current.selectedAnswers,
                )
                activeSession = null
                break
            } else {
                activeSession = current.copy(remainingSeconds = current.remainingSeconds - 1)
            }
        }
    }

    val startExam: (Exam) -> Unit = { exam ->
        val pool = questions.filter { it.examId == exam.id && it.published }
            .ifEmpty { questions.filter { it.subjectId == exam.subjectId && it.published } }
        if (pool.isEmpty()) {
            showMessage("لا توجد أسئلة متوفرة لهذا الاختبار حالياً.")
        } else {
            val seconds = (exam.durationMinutes.coerceIn(1L, 240L) * 60L).toInt()
            examResult = null
            activeSession = ActiveExamSession(
                examId = exam.id,
                title = exam.title,
                subjectId = exam.subjectId,
                subjectName = exam.subjectName,
                track = StudyTrack.fromCode(exam.track),
                mode = "timed",
                questions = pool,
                totalSeconds = seconds,
                remainingSeconds = seconds,
            )
        }
    }

    val startQuickPractice: () -> Unit = {
        val pool = questions.filter { it.published && it.track == selectedTrack.code }.shuffled().take(10)
        if (pool.isEmpty()) {
            showMessage("لا توجد أسئلة متوفرة للتدريب في هذا الفرع حالياً.")
        } else {
            val seconds = (pool.size * 90).coerceAtLeast(180)
            examResult = null
            activeSession = ActiveExamSession(
                examId = "practice_${selectedTrack.code}",
                title = "تدريب سريع: ${selectedTrack.shortLabelAr}",
                subjectId = "general",
                subjectName = "شامل",
                track = selectedTrack,
                mode = "practice",
                questions = pool,
                totalSeconds = seconds,
                remainingSeconds = seconds,
            )
        }
    }

    val submitActiveExam: () -> Unit = {
        val current = activeSession
        if (current != null && !current.isSubmitting) {
            val correctCount = current.questions.count { q ->
                current.selectedAnswers[q.id] == q.correctIndex.toInt()
            }
            val total = current.questions.size
            val percent = if (total > 0) ((correctCount * 100) / total).coerceIn(0, 100) else 0
            val elapsed = (current.totalSeconds - current.remainingSeconds).coerceAtLeast(1)
            attempts = listOf(
                ExamAttempt(
                    id = "guest_${System.currentTimeMillis()}",
                    examId = current.examId,
                    examTitle = current.title,
                    subjectId = current.subjectId,
                    subjectName = current.subjectName,
                    track = current.track.code,
                    score = correctCount.toLong(),
                    totalQuestions = total.toLong(),
                    scorePercent = percent.toLong(),
                    durationSeconds = elapsed.toLong(),
                    mode = current.mode,
                )
            ) + attempts
            examResult = ExamResultSummary(
                examTitle = current.title,
                subjectName = current.subjectName,
                track = current.track,
                score = correctCount,
                totalQuestions = total,
                scorePercent = percent,
                durationSeconds = elapsed,
                questions = current.questions,
                selectedAnswers = current.selectedAnswers,
            )
            activeSession = null
        }
    }

    val guestProfile = remember(guestLabel, selectedTrackCode, attempts) {
        val totalCorrect = attempts.sumOf { it.score }
        val totalAnswered = attempts.sumOf { it.totalQuestions }
        val best = attempts.maxOfOrNull { it.scorePercent } ?: 0L
        UserProfile(
            id = "guest",
            userId = "guest",
            displayName = guestLabel,
            email = "",
            selectedTrack = selectedTrackCode,
            totalExamsTaken = attempts.size.toLong(),
            totalCorrect = totalCorrect,
            totalAnswered = totalAnswered,
            bestScorePercent = best,
            streakDays = 0L,
        )
    }

    val profileState = UiState.Success<UserProfile?>(guestProfile)
    val subjectsState = UiState.Success(subjects)
    val examsState = UiState.Success(exams)
    val questionsState = UiState.Success(questions)
    val attemptsState = UiState.Success(attempts)
    val bookmarksState = UiState.Success(bookmarks)

    if (activeSession == null && examResult == null && activeTab != AppTab.HOME) {
        BackHandler { activeTab = AppTab.HOME }
    }

    val session = activeSession
    if (session != null) {
        ExamRunnerScreen(
            session = session,
            onSelectAnswer = { qId, optionIdx ->
                activeSession = session.copy(selectedAnswers = session.selectedAnswers + (qId to optionIdx))
            },
            onGoToQuestion = { idx ->
                if (session.questions.isNotEmpty()) {
                    activeSession = session.copy(currentIndex = idx.coerceIn(0, session.questions.lastIndex))
                }
            },
            onSubmit = submitActiveExam,
            onExit = { activeSession = null },
        )
        return
    }

    val result = examResult
    if (result != null) {
        ExamResultScreen(
            result = result,
            onDone = {
                examResult = null
                activeTab = AppTab.HOME
            },
        )
        return
    }

    val bottomDestinations = remember {
        listOf(
            GuestNavDestination(AppTab.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
            GuestNavDestination(AppTab.SUBJECTS, R.string.nav_subjects, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
            GuestNavDestination(AppTab.EXAMS, R.string.nav_exams, Icons.Rounded.Quiz, Icons.Outlined.Quiz),
            GuestNavDestination(AppTab.STATS, R.string.nav_stats, Icons.Rounded.Analytics, Icons.Outlined.Analytics),
            GuestNavDestination(AppTab.PROFILE, R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.Person),
        )
    }

    val railDestinations = remember(bottomDestinations) {
        bottomDestinations + GuestNavDestination(AppTab.BANK, R.string.nav_bank, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = RoyalNavyDeep,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = RoyalNavyMidnight,
                        tonalElevation = 8.dp,
                    ) {
                        bottomDestinations.forEach { dest ->
                            val selected = activeTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = dest.tab },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = OnGold,
                                    selectedTextColor = GoldHighlight,
                                    indicatorColor = GoldPrimary,
                                    unselectedIconColor = MutedTextOnNavy,
                                    unselectedTextColor = MutedTextOnNavy,
                                ),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        ),
                                        maxLines = 1,
                                    )
                                },
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(RoyalBackgroundBrush)
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = RoyalNavyMidnight,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        railDestinations.forEach { dest ->
                            val selected = activeTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = dest.tab },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = OnGold,
                                    selectedTextColor = GoldHighlight,
                                    indicatorColor = GoldPrimary,
                                    unselectedIconColor = MutedTextOnNavy,
                                    unselectedTextColor = MutedTextOnNavy,
                                ),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Subtle, honest Guest mode banner with direct Google Sign-In upgrade action
                    Surface(
                        color = RoyalNavyCard,
                        border = BorderStroke(0.5.dp, GoldBorder.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 780.dp)
                            .testTag("guest_mode_banner"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = GoldHighlight,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "وضع الزائر: النتائج مؤقتة لهذه الجلسة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftTextOnNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            TextButton(
                                onClick = onExitGuestMode,
                                modifier = Modifier.testTag("guest_upgrade_signin_button"),
                            ) {
                                Text(
                                    text = "تسجيل الدخول",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = GoldHighlight,
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 780.dp),
                    ) {
                        AnimatedContent(
                            targetState = activeTab,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                            },
                            label = "guest_tab_content",
                        ) { currentTab ->
                            when (currentTab) {
                                AppTab.HOME -> HomeScreen(
                                    profileState = profileState,
                                    subjectsState = subjectsState,
                                    examsState = examsState,
                                    questionsState = questionsState,
                                    selectedTrack = selectedTrack,
                                    isAdmin = false,
                                    isBusy = false,
                                    onSelectTrack = { track ->
                                        selectedTrackCode = track.code
                                        selectedExamSubjectId = null
                                        selectedBankSubjectId = null
                                    },
                                    onStartQuickPractice = startQuickPractice,
                                    onStartExam = startExam,
                                    onOpenSubjectsTab = { activeTab = AppTab.SUBJECTS },
                                    onOpenExamsTab = { subjectId ->
                                        selectedExamSubjectId = subjectId
                                        activeTab = AppTab.EXAMS
                                    },
                                    onOpenStatsTab = { activeTab = AppTab.STATS },
                                    onOpenProfileTab = { activeTab = AppTab.PROFILE },
                                    onOpenAdminTab = {},
                                    onSeedCurriculum = {},
                                    onSignOut = onExitGuestMode,
                                )
                                AppTab.SUBJECTS -> SubjectsScreen(
                                    subjectsState = subjectsState,
                                    examsState = examsState,
                                    questionsState = questionsState,
                                    selectedTrack = selectedTrack,
                                    isAdmin = false,
                                    isBusy = false,
                                    onSelectTrack = { track ->
                                        selectedTrackCode = track.code
                                        selectedExamSubjectId = null
                                    },
                                    onOpenSubjectExams = { subjectId ->
                                        selectedExamSubjectId = subjectId
                                        activeTab = AppTab.EXAMS
                                    },
                                    onSeedCurriculum = {},
                                )
                                AppTab.EXAMS -> ExamsScreen(
                                    subjectsState = subjectsState,
                                    examsState = examsState,
                                    questionsState = questionsState,
                                    selectedTrack = selectedTrack,
                                    selectedSubjectId = selectedExamSubjectId,
                                    isAdmin = false,
                                    isBusy = false,
                                    onSelectTrack = { track ->
                                        selectedTrackCode = track.code
                                        selectedExamSubjectId = null
                                    },
                                    onSelectSubject = { selectedExamSubjectId = it },
                                    onStartExam = startExam,
                                    onSeedCurriculum = {},
                                )
                                AppTab.BANK -> QuestionBankScreen(
                                    subjectsState = subjectsState,
                                    questionsState = questionsState,
                                    bookmarksState = bookmarksState,
                                    selectedTrack = selectedTrack,
                                    selectedSubjectId = selectedBankSubjectId,
                                    onSelectTrack = { track ->
                                        selectedTrackCode = track.code
                                        selectedBankSubjectId = null
                                    },
                                    onSelectSubject = { selectedBankSubjectId = it },
                                    onToggleBookmark = { q ->
                                        bookmarks = if (bookmarks.any { it.questionId == q.id }) {
                                            bookmarks.filterNot { it.questionId == q.id }
                                        } else {
                                            bookmarks + Bookmark(
                                                id = q.id,
                                                questionId = q.id,
                                                subjectId = q.subjectId,
                                                subjectName = q.subjectName,
                                                track = q.track,
                                                questionText = q.text,
                                            )
                                        }
                                    },
                                )
                                AppTab.STATS -> StatsScreen(
                                    profileState = profileState,
                                    attemptsState = attemptsState,
                                    onDeleteAttempt = { id ->
                                        attempts = attempts.filterNot { it.id == id }
                                    },
                                )
                                AppTab.PROFILE, AppTab.ADMIN -> ProfileScreen(
                                    displayName = guestLabel,
                                    email = "وضع الزائر — بدون حفظ سحابي",
                                    profileState = profileState,
                                    selectedTrack = selectedTrack,
                                    isAdmin = false,
                                    onSelectTrack = { selectedTrackCode = it.code },
                                    onOpenStats = { activeTab = AppTab.STATS },
                                    onOpenBank = { activeTab = AppTab.BANK },
                                    onOpenAdmin = {},
                                    onSignOut = onExitGuestMode,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
