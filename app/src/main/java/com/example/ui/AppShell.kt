package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.util.Log
import android.widget.Toast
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.ExamsRepository
import com.example.data.FirebaseBootstrap
import com.example.data.FirebaseInitResult
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.safeCreateCredentialManager
import com.example.ui.auth.signOutUser
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.ExamResultScreen
import com.example.ui.screens.ExamRunnerScreen
import com.example.ui.screens.ExamsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuestionBankScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.SubjectsScreen
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorSoftContainer
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MutedTextOnNavy
import com.example.ui.theme.OnErrorContainer
import com.example.ui.theme.OnGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBackgroundBrush
import com.example.ui.theme.RoyalNavyCard
import com.example.ui.theme.RoyalNavyDeep
import com.example.ui.theme.RoyalNavyElevated
import com.example.ui.theme.RoyalNavyMidnight
import com.example.ui.theme.SoftTextOnNavy
import com.google.firebase.auth.FirebaseAuth

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

@Composable
fun AppShell(
    providedAuth: FirebaseAuth? = null,
    showSplashInitially: Boolean = true,
) {
    var showSplash by rememberSaveable { mutableStateOf(showSplashInitially) }

    AnimatedContent(
        targetState = showSplash,
        transitionSpec = {
            fadeIn(animationSpec = tween(420)) togetherWith fadeOut(animationSpec = tween(420))
        },
        label = "splash_transition",
    ) { isSplash ->
        if (isSplash) {
            SplashScreen(onFinished = { showSplash = false })
        } else {
            AppMainEntry(providedAuth = providedAuth)
        }
    }
}

@Composable
private fun AppMainEntry(providedAuth: FirebaseAuth?) {
    val context = LocalContext.current
    var initAttempt by remember { mutableIntStateOf(0) }
    val authResult = remember(providedAuth, context, initAttempt) {
        if (providedAuth != null) {
            FirebaseInitResult.Success(providedAuth)
        } else {
            FirebaseBootstrap.initAuth(context)
        }
    }

    if (authResult is FirebaseInitResult.Failure) {
        val details = authResult.formattedDetails()
        LaunchedEffect(initAttempt, details) {
            Log.e("AppShell", "Firebase Auth startup failed:\n$details")
        }
        StartupRecoveryScreen(
            title = "تعذر الاتصال بخدمة المنصة",
            message = authResult.userHint,
            technicalDetails = details,
            onRetry = { initAttempt++ },
        )
        return
    }
    val auth = (authResult as FirebaseInitResult.Success).value

    val currentUser by auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    var isGuestMode by rememberSaveable { mutableStateOf(false) }

    if (user != null) {
        LaunchedEffect(user.uid) {
            isGuestMode = false
        }
        key(user.uid) {
            AuthenticatedAppContent(
                userId = user.uid,
                displayName = user.displayName.orEmpty(),
                email = user.email,
            )
        }
    } else if (isGuestMode) {
        GuestAppContent(
            onExitGuestMode = { isGuestMode = false },
        )
    } else {
        AuthScreen(
            onAuthSuccess = {
                isGuestMode = false
            },
            onContinueAsGuest = {
                isGuestMode = true
            },
        )
    }
}

@Composable
private fun StartupRecoveryScreen(
    title: String,
    message: String,
    technicalDetails: String? = null,
    onRetry: () -> Unit,
) {
    val context = LocalContext.current
    val copiedLabel = stringResource(R.string.details_copied)
    Scaffold(
        containerColor = RoyalNavyDeep,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalBackgroundBrush)
                .padding(innerPadding)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                color = RoyalNavyCard,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.6f)),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CloudOff,
                        contentDescription = null,
                        tint = ErrorCrimson,
                        modifier = Modifier.size(48.dp),
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = GoldHighlight,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftTextOnNavy,
                        textAlign = TextAlign.Center,
                    )
                    if (!technicalDetails.isNullOrBlank()) {
                        Surface(
                            color = ErrorSoftContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("startup_error_details"),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.startup_technical_details),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = OnErrorContainer,
                                )
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    SelectionContainer {
                                        Text(
                                            text = technicalDetails,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = FontFamily.Monospace,
                                            ),
                                            color = OnErrorContainer,
                                            textAlign = TextAlign.Start,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = onRetry,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("startup_retry_button"),
                        ) {
                            Text(stringResource(R.string.retry), fontWeight = FontWeight.Bold)
                        }
                        if (!technicalDetails.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    clipboard?.setPrimaryClip(
                                        ClipData.newPlainText("firebase_diagnostics", technicalDetails)
                                    )
                                    Toast.makeText(context, copiedLabel, Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, GoldBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldHighlight),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("startup_copy_details_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.size(6.dp))
                                Text(stringResource(R.string.copy_details))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedAppContent(
    userId: String,
    displayName: String,
    email: String?,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { safeCreateCredentialManager(context) }
    var dbInitAttempt by remember { mutableIntStateOf(0) }
    val dbResult = remember(context, dbInitAttempt) { FirebaseBootstrap.initFirestore(context) }

    if (dbResult is FirebaseInitResult.Failure) {
        val details = dbResult.formattedDetails()
        LaunchedEffect(dbInitAttempt, details) {
            Log.e("AppShell", "Firestore startup failed:\n$details")
        }
        StartupRecoveryScreen(
            title = "تعذر الاتصال بقاعدة البيانات",
            message = dbResult.userHint,
            technicalDetails = details,
            onRetry = { dbInitAttempt++ },
        )
        return
    }
    val firestore = (dbResult as FirebaseInitResult.Success).value

    val viewModel: ExamsViewModel = viewModel(
        key = userId,
        factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY]
                val db = app?.let { FirebaseBootstrap.safeGetFirestore(it) } ?: firestore
                ExamsViewModel(
                    repository = ExamsRepository(db),
                    currentUserId = userId,
                    displayName = displayName,
                    email = email,
                )
            }
        }
    )

    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val selectedTrack by viewModel.selectedTrack.collectAsStateWithLifecycle()
    val selectedExamSubjectId by viewModel.selectedExamSubjectId.collectAsStateWithLifecycle()
    val selectedBankSubjectId by viewModel.selectedBankSubjectId.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val subjectsState by viewModel.subjectsState.collectAsStateWithLifecycle()
    val examsState by viewModel.examsState.collectAsStateWithLifecycle()
    val questionsState by viewModel.questionsState.collectAsStateWithLifecycle()
    val attemptsState by viewModel.attemptsState.collectAsStateWithLifecycle()
    val bookmarksState by viewModel.bookmarksState.collectAsStateWithLifecycle()
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()
    val examResult by viewModel.examResult.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedback) {
        val msg = feedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeFeedback()
        }
    }

    if (activeSession == null && examResult == null && activeTab != AppTab.HOME) {
        BackHandler { viewModel.selectTab(AppTab.HOME) }
    }

    val session = activeSession
    if (session != null) {
        ExamRunnerScreen(
            session = session,
            onSelectAnswer = viewModel::selectAnswer,
            onGoToQuestion = viewModel::goToQuestion,
            onSubmit = viewModel::submitActiveExam,
            onExit = viewModel::exitExam,
        )
        return
    }

    val result = examResult
    if (result != null) {
        ExamResultScreen(
            result = result,
            onDone = {
                viewModel.dismissExamResult()
                viewModel.selectTab(AppTab.HOME)
            },
        )
        return
    }

    // Compact bottom bar matches reference (5 clean destinations); wide Rail also includes Bank & Admin directly
    val bottomDestinations = remember {
        listOf(
            NavDestination(AppTab.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
            NavDestination(AppTab.SUBJECTS, R.string.nav_subjects, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
            NavDestination(AppTab.EXAMS, R.string.nav_exams, Icons.Rounded.Quiz, Icons.Outlined.Quiz),
            NavDestination(AppTab.STATS, R.string.nav_stats, Icons.Rounded.Analytics, Icons.Outlined.Analytics),
            NavDestination(AppTab.PROFILE, R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.Person),
        )
    }

    val railDestinations = remember(viewModel.isAdmin) {
        buildList {
            addAll(bottomDestinations)
            add(NavDestination(AppTab.BANK, R.string.nav_bank, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook))
            if (viewModel.isAdmin) {
                add(NavDestination(AppTab.ADMIN, R.string.nav_admin, Icons.Rounded.AdminPanelSettings, Icons.Outlined.AdminPanelSettings))
            }
        }
    }

    val onSignOutAction = {
        signOutUser(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
        )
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
                                onClick = { viewModel.selectTab(dest.tab) },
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
                                onClick = { viewModel.selectTab(dest.tab) },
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

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 780.dp),
                    ) {
                        val allQuestions = (questionsState as? com.example.data.UiState.Success)?.data.orEmpty()
                        val bookmarkedIds = (bookmarksState as? com.example.data.UiState.Success)?.data
                            .orEmpty()
                            .map { it.questionId }
                            .toSet()

                        AnimatedContent(
                            targetState = activeTab,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                            },
                            label = "tab_content",
                        ) { currentTab ->
                            when (currentTab) {
                                AppTab.HOME -> HomeScreen(
                                    profileState = profileState,
                                    subjectsState = subjectsState,
                                    examsState = examsState,
                                    questionsState = questionsState,
                                    selectedTrack = selectedTrack,
                                    isAdmin = viewModel.isAdmin,
                                    isBusy = isBusy,
                                    onSelectTrack = viewModel::selectTrack,
                                    onStartQuickPractice = {
                                        viewModel.startQuickPractice(selectedTrack, null, allQuestions)
                                    },
                                    onStartExam = { exam ->
                                        viewModel.startExam(exam, allQuestions)
                                    },
                                    onOpenSubjectsTab = { viewModel.selectTab(AppTab.SUBJECTS) },
                                    onOpenExamsTab = viewModel::openExamsForSubject,
                                    onOpenStatsTab = { viewModel.selectTab(AppTab.STATS) },
                                    onOpenProfileTab = { viewModel.selectTab(AppTab.PROFILE) },
                                    onOpenAdminTab = { viewModel.selectTab(AppTab.ADMIN) },
                                    onSeedCurriculum = viewModel::seedCurriculum,
                                    onSignOut = onSignOutAction,
                                )
                                AppTab.SUBJECTS -> SubjectsScreen(
                                    subjectsState = subjectsState,
                                    examsState = examsState,
                                    questionsState = questionsState,
                                    selectedTrack = selectedTrack,
                                    isAdmin = viewModel.isAdmin,
                                    isBusy = isBusy,
                                    onSelectTrack = viewModel::selectTrack,
                                    onOpenSubjectExams = { subjectId ->
                                        viewModel.openExamsForSubject(subjectId)
                                    },
                                    onSeedCurriculum = viewModel::seedCurriculum,
                                )
                                AppTab.EXAMS -> ExamsScreen(
                                    subjectsState = subjectsState,
                                    examsState = examsState,
                                    questionsState = questionsState,
                                    selectedTrack = selectedTrack,
                                    selectedSubjectId = selectedExamSubjectId,
                                    isAdmin = viewModel.isAdmin,
                                    isBusy = isBusy,
                                    onSelectTrack = viewModel::selectTrack,
                                    onSelectSubject = viewModel::filterExamsBySubject,
                                    onStartExam = { exam ->
                                        viewModel.startExam(exam, allQuestions)
                                    },
                                    onSeedCurriculum = viewModel::seedCurriculum,
                                )
                                AppTab.BANK -> QuestionBankScreen(
                                    subjectsState = subjectsState,
                                    questionsState = questionsState,
                                    bookmarksState = bookmarksState,
                                    selectedTrack = selectedTrack,
                                    selectedSubjectId = selectedBankSubjectId,
                                    onSelectTrack = viewModel::selectTrack,
                                    onSelectSubject = viewModel::filterBankBySubject,
                                    onToggleBookmark = { question ->
                                        viewModel.toggleBookmark(question, question.id in bookmarkedIds)
                                    },
                                )
                                AppTab.STATS -> StatsScreen(
                                    profileState = profileState,
                                    attemptsState = attemptsState,
                                    onDeleteAttempt = viewModel::deleteAttempt,
                                )
                                AppTab.PROFILE -> ProfileScreen(
                                    displayName = displayName,
                                    email = email,
                                    profileState = profileState,
                                    selectedTrack = selectedTrack,
                                    isAdmin = viewModel.isAdmin,
                                    onSelectTrack = viewModel::selectTrack,
                                    onOpenStats = { viewModel.selectTab(AppTab.STATS) },
                                    onOpenBank = { viewModel.selectTab(AppTab.BANK) },
                                    onOpenAdmin = { viewModel.selectTab(AppTab.ADMIN) },
                                    onSignOut = onSignOutAction,
                                )
                                AppTab.ADMIN -> if (viewModel.isAdmin) {
                                    AdminScreen(
                                        subjectsState = subjectsState,
                                        examsState = examsState,
                                        questionsState = questionsState,
                                        isBusy = isBusy,
                                        onSeedCurriculum = viewModel::seedCurriculum,
                                        onCreateSubject = viewModel::createSubject,
                                        onToggleSubject = viewModel::toggleSubjectPublished,
                                        onDeleteSubject = viewModel::deleteSubject,
                                        onCreateExam = viewModel::createExam,
                                        onToggleExam = viewModel::toggleExamPublished,
                                        onDeleteExam = viewModel::deleteExam,
                                        onCreateQuestion = viewModel::createQuestion,
                                        onToggleQuestion = viewModel::toggleQuestionPublished,
                                        onDeleteQuestion = viewModel::deleteQuestion,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
