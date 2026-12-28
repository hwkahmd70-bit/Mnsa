package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DifficultyLevel
import com.example.data.Exam
import com.example.data.Question
import com.example.data.StudyTrack
import com.example.data.Subject
import com.example.data.UiState
import com.example.ui.OwnerAiViewModel
import com.example.ui.theme.CosmicBlack
import com.example.ui.theme.DarkGlassCard
import com.example.ui.theme.DarkGlassElevated
import com.example.ui.theme.DarkPurpleBorder
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorSoftContainer
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LightLavenderBackgroundBrush
import com.example.ui.theme.MutedTextOnNavy
import com.example.ui.theme.OnErrorContainer
import com.example.ui.theme.OnGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBackgroundBrush
import com.example.ui.theme.RoyalPurpleDark
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.RoyalPurplePrimary
import com.example.ui.theme.SoftTextOnNavy

/**
 * Full-screen dark verification card shown while checking `/admins/{uid}` on the server.
 */
@Composable
fun OwnerAccessCheckingScreen() {
    Scaffold(
        containerColor = CosmicBlack,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalBackgroundBrush)
                .padding(innerPadding)
                .padding(24.dp)
                .testTag("owner_verifying_screen"),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                color = DarkGlassCard,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.2.dp, GoldBorder.copy(alpha = 0.7f)),
                shadowElevation = 14.dp,
                modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    CircularProgressIndicator(color = GoldHighlight, strokeWidth = 3.dp)
                    Text(
                        text = "جارٍ التحقق من صلاحية المالك...",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = GoldHighlight,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "يتم التحقق من الحساب مباشرةً عبر سجل الصلاحيات المحمي في الخادم.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftTextOnNavy,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/**
 * Strict access-denied gate shown whenever a student or unverified account tries to open Owner Portal.
 * Zero admin UI, zero OwnerAiViewModel, zero privileged Firestore calls are mounted here.
 */
@Composable
fun OwnerAccessDeniedScreen(
    reasonAr: String,
    email: String?,
    onSwitchToStudentPortal: () -> Unit,
    onSignOut: () -> Unit,
) {
    BackHandler { onSwitchToStudentPortal() }

    Scaffold(
        containerColor = CosmicBlack,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalBackgroundBrush)
                .padding(innerPadding)
                .padding(24.dp)
                .testTag("owner_access_denied_screen"),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                color = DarkGlassCard,
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.4.dp, ErrorCrimson.copy(alpha = 0.7f)),
                shadowElevation = 16.dp,
                modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(ErrorSoftContainer)
                            .border(1.5.dp, ErrorCrimson, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Block,
                            contentDescription = "تم رفض الوصول",
                            tint = ErrorCrimson,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                    Text(
                        text = "تم رفض الوصول لغرفة الإدارة",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = reasonAr,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftTextOnNavy,
                        textAlign = TextAlign.Center,
                    )
                    if (!email.isNullOrBlank()) {
                        Surface(
                            color = DarkGlassElevated,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.8.dp, DarkPurpleBorder),
                        ) {
                            Text(
                                text = "الحساب الحالي: $email",
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldLight,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                    }
                    Surface(
                        color = ErrorSoftContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "لأسباب أمنية، لا يمكن ترقية أي حساب طالب إلى مالك من داخل التطبيق. تُمنح صلاحية المالك حصرياً من لوحة Firebase Console.",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnErrorContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = onSwitchToStudentPortal,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("denied_go_student_button"),
                    ) {
                        Icon(Icons.Rounded.School, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("العودة إلى بوابة الطلاب", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ErrorCrimson.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorCrimson),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("denied_sign_out_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("تسجيل الخروج واستخدام حساب آخر", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * Completely standalone Private Owner/Admin Portal — isolated from the Student Home & BottomBar.
 * Contains:
 * - Tab 0: Owner AI Room (Admin AI Assistant, PDF Extractor, App Dev Assistant, History, Stats & Settings)
 * - Tab 1: Content Management (Subjects, Exams, Question Bank CRUD & Publishing)
 */
@Composable
fun OwnerPortalScreen(
    ownerEmail: String?,
    accessSource: String,
    ownerAiViewModel: OwnerAiViewModel,
    subjectsState: UiState<List<Subject>>,
    examsState: UiState<List<Exam>>,
    questionsState: UiState<List<Question>>,
    isBusy: Boolean,
    snackbarHostState: SnackbarHostState,
    onSeedCurriculum: () -> Unit,
    onSyncFullCurriculum: () -> Unit,
    onCreateSubject: (String, StudyTrack, String, String) -> Unit,
    onToggleSubject: (Subject) -> Unit,
    onDeleteSubject: (String) -> Unit,
    onCreateExam: (String, String, Subject, Long, DifficultyLevel, String) -> Unit,
    onToggleExam: (Exam) -> Unit,
    onDeleteExam: (Exam) -> Unit,
    onCreateQuestion: (Subject, String, String, List<String>, Int, String, DifficultyLevel, String) -> Unit,
    onToggleQuestion: (Question) -> Unit,
    onDeleteQuestion: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onSwitchToStudentPortal: () -> Unit,
    onSignOut: () -> Unit,
) {
    var activeOwnerTab by rememberSaveable { mutableIntStateOf(0) } // 0 = AI Room, 1 = Content Admin
    val subjects = (subjectsState as? UiState.Success)?.data.orEmpty()
    val allQuestions = (questionsState as? UiState.Success)?.data.orEmpty()

    BoxWithConstraints(modifier = Modifier.fillMaxSize().testTag("owner_portal_screen")) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = CosmicBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                OwnerPortalTopHeader(
                    ownerEmail = ownerEmail,
                    accessSource = accessSource,
                    onSwitchToStudentPortal = onSwitchToStudentPortal,
                    onSignOut = onSignOut,
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = RoyalPurpleDeep,
                        contentColor = GoldHighlight,
                    ) {
                        NavigationBarItem(
                            selected = activeOwnerTab == 0,
                            onClick = { activeOwnerTab = 0 },
                            icon = {
                                Icon(
                                    imageVector = if (activeOwnerTab == 0) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome,
                                    contentDescription = "غرفة الذكاء الاصطناعي",
                                )
                            },
                            label = { Text("غرفة الإدارة AI", maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = GoldHighlight,
                                selectedTextColor = GoldHighlight,
                                indicatorColor = RoyalPurpleDark,
                                unselectedIconColor = PureWhite.copy(alpha = 0.72f),
                                unselectedTextColor = MutedTextOnNavy,
                            ),
                            modifier = Modifier.testTag("owner_nav_ai_room"),
                        )
                        NavigationBarItem(
                            selected = activeOwnerTab == 1,
                            onClick = { activeOwnerTab = 1 },
                            icon = {
                                Icon(
                                    imageVector = if (activeOwnerTab == 1) Icons.Rounded.AdminPanelSettings else Icons.Outlined.AdminPanelSettings,
                                    contentDescription = "إدارة المحتوى",
                                )
                            },
                            label = { Text("إدارة المحتوى", maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = GoldHighlight,
                                selectedTextColor = GoldHighlight,
                                indicatorColor = RoyalPurpleDark,
                                unselectedIconColor = PureWhite.copy(alpha = 0.72f),
                                unselectedTextColor = MutedTextOnNavy,
                            ),
                            modifier = Modifier.testTag("owner_nav_content_admin"),
                        )
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LightLavenderBackgroundBrush)
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = RoyalPurpleDeep,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        NavigationRailItem(
                            selected = activeOwnerTab == 0,
                            onClick = { activeOwnerTab = 0 },
                            icon = {
                                Icon(
                                    imageVector = if (activeOwnerTab == 0) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome,
                                    contentDescription = "غرفة الذكاء الاصطناعي",
                                )
                            },
                            label = { Text("AI") },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = GoldHighlight,
                                selectedTextColor = GoldHighlight,
                                indicatorColor = RoyalPurpleDark,
                                unselectedIconColor = PureWhite.copy(alpha = 0.75f),
                                unselectedTextColor = MutedTextOnNavy,
                            ),
                        )
                        NavigationRailItem(
                            selected = activeOwnerTab == 1,
                            onClick = { activeOwnerTab = 1 },
                            icon = {
                                Icon(
                                    imageVector = if (activeOwnerTab == 1) Icons.Rounded.AdminPanelSettings else Icons.Outlined.AdminPanelSettings,
                                    contentDescription = "إدارة المحتوى",
                                )
                            },
                            label = { Text("المحتوى") },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = GoldHighlight,
                                selectedTextColor = GoldHighlight,
                                indicatorColor = RoyalPurpleDark,
                                unselectedIconColor = PureWhite.copy(alpha = 0.75f),
                                unselectedTextColor = MutedTextOnNavy,
                            ),
                        )
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(modifier = Modifier.fillMaxSize().widthIn(max = 840.dp)) {
                        if (activeOwnerTab == 0) {
                            OwnerAiRoomScreen(
                                ownerAiViewModel = ownerAiViewModel,
                                subjects = subjects,
                                allQuestions = allQuestions,
                                onBack = { activeOwnerTab = 1 },
                                onShowMessage = onShowMessage,
                                showHeader = false,
                            )
                        } else {
                            AdminScreen(
                                subjectsState = subjectsState,
                                examsState = examsState,
                                questionsState = questionsState,
                                isBusy = isBusy,
                                onSeedCurriculum = onSeedCurriculum,
                                onSyncFullCurriculum = onSyncFullCurriculum,
                                onOpenOwnerAiRoom = { activeOwnerTab = 0 },
                                onCreateSubject = onCreateSubject,
                                onToggleSubject = onToggleSubject,
                                onDeleteSubject = onDeleteSubject,
                                onCreateExam = onCreateExam,
                                onToggleExam = onToggleExam,
                                onDeleteExam = onDeleteExam,
                                onCreateQuestion = onCreateQuestion,
                                onToggleQuestion = onToggleQuestion,
                                onDeleteQuestion = onDeleteQuestion,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnerPortalTopHeader(
    ownerEmail: String?,
    accessSource: String,
    onSwitchToStudentPortal: () -> Unit,
    onSignOut: () -> Unit,
) {
    val badgeText = when (accessSource) {
        "firestore_admin_registry" -> "صلاحية خادم (/admins)"
        else -> "مالك موثّق"
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(RoyalPurpleDeep, RoyalPurpleDark, RoyalPurplePrimary))
            )
            .border(width = 0.5.dp, color = GoldBorder.copy(alpha = 0.45f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = GoldPrimary.copy(alpha = 0.18f),
                shape = CircleShape,
                border = BorderStroke(1.2.dp, GoldBorder),
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = GoldHighlight,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "غرفة المالك والإدارة المستقلة",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = GoldHighlight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = listOfNotNull(badgeText, ownerEmail?.takeIf { it.isNotBlank() }).joinToString(" • "),
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftTextOnNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onSwitchToStudentPortal,
                modifier = Modifier.testTag("owner_switch_to_student_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.School,
                    contentDescription = "معاينة بوابة الطلاب",
                    tint = GoldHighlight,
                )
            }
            IconButton(
                onClick = onSignOut,
                modifier = Modifier.testTag("owner_sign_out_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = "تسجيل الخروج",
                    tint = ErrorCrimson,
                )
            }
        }
    }
}
