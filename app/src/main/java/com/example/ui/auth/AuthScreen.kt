package com.example.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ADMIN_EMAIL
import com.example.data.EntryPortal
import com.example.data.StudyTrack
import com.example.ui.theme.CosmicBlack
import com.example.ui.theme.DarkGlassCard
import com.example.ui.theme.DarkGlassElevated
import com.example.ui.theme.DarkInputBg
import com.example.ui.theme.DarkPurpleBorder
import com.example.ui.theme.DarkPurpleBorderBright
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorSoftContainer
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldMetallicBrush
import com.example.ui.theme.GoldPillBrush
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GooglePillBrush
import com.example.ui.theme.MutedTextOnNavy
import com.example.ui.theme.ObsidianPurple
import com.example.ui.theme.OnErrorContainer
import com.example.ui.theme.OnGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.RoyalPurpleGlow
import com.example.ui.theme.RoyalPurplePrimary
import com.example.ui.theme.SoftTextOnNavy
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainer

private enum class AuthCardMode {
    LOGIN,
    SIGNUP,
}

/**
 * High-fidelity interactive reproduction of the attached Cosmic Royal Purple & Gold Login Screen:
 * - Cosmic dark purple background with gold swoosh ribbons, bookshelf backdrop, graduation cap silhouette,
 *   and glowing citadel footer above a purple-gold wave.
 * - Glowing open book + gold star emblem, metallic gold «السورية» title flanked by tapering gold lines.
 * - Floating dark glass login/signup card with overlapping «تسجيل الدخول» pill header.
 * - Username pill input, password pill input with eye toggle, metallic gold «دخول إلى المنصة» CTA,
 *   authentic multicolor Google Sign-In pill, Create Account & Recovery flows, and Guest access.
 *
 * Security integrity:
 * - Google Sign-In performs real Firebase Auth via Credential Manager.
 * - Username/password flows NEVER store plaintext passwords in Firestore and NEVER fake authentication;
 *   they validate inputs cleanly and transparently disclose that custom username/password auth requires
 *   a dedicated secure backend (Cloud Functions / Custom Token server) not provisioned here.
 */
@Composable
fun AuthScreen(
    selectedPortal: EntryPortal = EntryPortal.STUDENT,
    onSelectPortal: (EntryPortal) -> Unit = {},
    onAuthSuccess: () -> Unit,
    onContinueAsGuest: () -> Unit = {},
    onOpenStudentAi: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { safeCreateCredentialManager(context) }

    var mode by rememberSaveable { mutableStateOf(AuthCardMode.LOGIN) }
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var selectedTrackCode by rememberSaveable { mutableStateOf(StudyTrack.BAC_SCI.code) }
    var passwordVisible by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var isCheckingSession by remember { mutableStateOf(credentialManager != null && selectedPortal == EntryPortal.STUDENT) }
    var manualClickStarted by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var backendNoticeMessage by remember { mutableStateOf<String?>(null) }
    var showRecoveryDialog by remember { mutableStateOf(false) }
    var showOwnerGuideDialog by remember { mutableStateOf(false) }

    LaunchedEffect(credentialManager, selectedPortal) {
        if (credentialManager == null || selectedPortal != EntryPortal.STUDENT) {
            isCheckingSession = false
            return@LaunchedEffect
        }
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isCheckingSession = false
                if (!manualClickStarted) {
                    onAuthSuccess()
                }
            },
            onUnauthenticated = {
                isCheckingSession = false
            },
            scope = scope,
        )
    }

    val isPreview = LocalInspectionMode.current

    Scaffold(
        containerColor = CosmicBlack,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(CosmicBlack, Color(0xFF1D0042), Color(0xFF12002B), CosmicBlack)
                    )
                )
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            // Subtle bookshelf backdrop on top-right fading into cosmic purple
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .align(Alignment.TopCenter),
            ) {
                if (isPreview) {
                    Image(
                        painter = painterResource(R.drawable.img_purple_books_banner),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().alpha(0.28f),
                    )
                } else {
                    AsyncImage(
                        model = R.drawable.img_purple_books_banner,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().alpha(0.28f),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xAA0A0016),
                                    Color(0x881A003D),
                                    ObsidianPurple.copy(alpha = 0.96f),
                                )
                            )
                        ),
                )
            }

            // Bottom Aleppo/Damascus citadel silhouette behind purple & gold wave
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
                    .align(Alignment.BottomCenter),
            ) {
                if (isPreview) {
                    Image(
                        painter = painterResource(R.drawable.img_citadel_footer),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().alpha(0.55f),
                    )
                } else {
                    AsyncImage(
                        model = R.drawable.img_citadel_footer,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().alpha(0.55f),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(ObsidianPurple, Color(0x5522004E), Color(0xCC0A0016))
                            )
                        ),
                )
            }

            // Diagonal metallic gold ribbons & glowing bottom wave matching reference image
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val topRibbon = Path().apply {
                    moveTo(0f, h * 0.08f)
                    quadraticTo(w * 0.14f, h * 0.04f, w * 0.30f, 0f)
                }
                drawPath(
                    path = topRibbon,
                    brush = Brush.horizontalGradient(listOf(GoldPrimary, GoldHighlight, GoldDeep)),
                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
                )
                val midRightRibbon = Path().apply {
                    moveTo(w * 0.72f, h * 0.34f)
                    quadraticTo(w * 0.88f, h * 0.30f, w, h * 0.25f)
                }
                drawPath(
                    path = midRightRibbon,
                    brush = Brush.horizontalGradient(listOf(Color.Transparent, GoldPrimary, GoldHighlight)),
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
                )
                val bottomWave = Path().apply {
                    moveTo(0f, h * 0.94f)
                    quadraticTo(w * 0.35f, h * 0.99f, w * 0.72f, h * 0.93f)
                    quadraticTo(w * 0.88f, h * 0.90f, w, h * 0.92f)
                }
                drawPath(
                    path = bottomWave,
                    brush = Brush.horizontalGradient(listOf(RoyalPurpleGlow, GoldHighlight, GoldPrimary)),
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
                )
                // Soft golden halo behind emblem
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GoldHighlight.copy(alpha = 0.28f), RoyalPurpleGlow.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.13f),
                        radius = w * 0.44f,
                    ),
                    center = Offset(w * 0.5f, h * 0.13f),
                    radius = w * 0.44f,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 500.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Top emblem row with subtle graduation cap silhouette on left side
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        tint = RoyalPurpleGlow.copy(alpha = 0.24f),
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .offset(x = (-10).dp, y = (-8).dp)
                            .size(66.dp),
                    )
                    Box(
                        modifier = Modifier
                            .size(126.dp)
                            .shadow(24.dp, CircleShape, spotColor = GoldPrimary.copy(alpha = 0.65f))
                            .clip(CircleShape)
                            .background(RoyalPurpleDeep)
                            .border(
                                2.dp,
                                Brush.sweepGradient(listOf(GoldHighlight, GoldPrimary, RoyalPurpleGlow, GoldHighlight)),
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isPreview) {
                            Image(
                                painter = painterResource(R.drawable.ic_emblem_book_star),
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
                }

                Spacer(Modifier.height(10.dp))

                // Title: منصة الاختبارات (white) + السورية (metallic gold flanked by lines)
                Text(
                    text = "منصة الاختبارات",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                    ),
                    color = PureWhite,
                    textAlign = TextAlign.Center,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                            .height(2.dp)
                            .background(Brush.horizontalGradient(listOf(Color.Transparent, GoldHighlight))),
                    )
                    Text(
                        text = "السورية",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.Bold,
                            brush = Brush.verticalGradient(listOf(GoldHighlight, GoldPrimary, GoldDeep)),
                        ),
                        textAlign = TextAlign.Center,
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                            .height(2.dp)
                            .background(Brush.horizontalGradient(listOf(GoldHighlight, Color.Transparent))),
                    )
                }

                Spacer(Modifier.height(6.dp))

                // Tagline flanked by glowing purple hairlines
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(1.5.dp)
                            .background(Brush.horizontalGradient(listOf(Color.Transparent, RoyalPurpleGlow))),
                    )
                    Text(
                        text = stringResource(R.string.app_tagline),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = SoftTextOnNavy,
                        modifier = Modifier.padding(horizontal = 10.dp),
                    )
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(1.5.dp)
                            .background(Brush.horizontalGradient(listOf(RoyalPurpleGlow, Color.Transparent))),
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Independent Portal Switcher: Student Portal vs. Owner/Admin Portal
                Surface(
                    color = DarkGlassCard.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.2.dp, GoldBorder.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        val studentSelected = selectedPortal == EntryPortal.STUDENT
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (studentSelected) GoldPillBrush
                                    else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                )
                                .clickable {
                                    errorMessage = null
                                    backendNoticeMessage = null
                                    onSelectPortal(EntryPortal.STUDENT)
                                }
                                .testTag("portal_student_tab"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.School,
                                    contentDescription = null,
                                    tint = if (studentSelected) OnGold else PureWhite,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "بوابة الطلاب",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (studentSelected) OnGold else PureWhite,
                                    maxLines = 1,
                                )
                            }
                        }

                        val ownerSelected = selectedPortal == EntryPortal.OWNER
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (ownerSelected) GoldPillBrush
                                    else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                )
                                .clickable {
                                    errorMessage = null
                                    backendNoticeMessage = null
                                    onSelectPortal(EntryPortal.OWNER)
                                }
                                .testTag("portal_owner_tab"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Shield,
                                    contentDescription = null,
                                    tint = if (ownerSelected) OnGold else GoldHighlight,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "بوابة المالك",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (ownerSelected) OnGold else GoldHighlight,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Floating dark glass card with overlapping gold-bordered header pill
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Surface(
                        color = DarkGlassCard.copy(alpha = 0.90f),
                        shape = RoundedCornerShape(28.dp),
                        shadowElevation = 20.dp,
                        border = BorderStroke(
                            1.8.dp,
                            Brush.linearGradient(
                                listOf(GoldHighlight, RoyalPurpleGlow, GoldPrimary, RoyalPurpleGlow, GoldHighlight)
                            ),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 24.dp)
                                .padding(top = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            // Error banner (Google auth / validation errors)
                            AnimatedVisibility(
                                visible = errorMessage != null,
                                enter = fadeIn() + slideInVertically(),
                            ) {
                                Surface(
                                    color = ErrorSoftContainer,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, ErrorCrimson.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = errorMessage.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnErrorContainer,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(12.dp),
                                    )
                                }
                            }

                            // Honest backend disclosure notice for username/password auth
                            AnimatedVisibility(
                                visible = backendNoticeMessage != null,
                                enter = fadeIn() + slideInVertically(),
                            ) {
                                Surface(
                                    color = WarningContainer,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_backend_notice"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Info,
                                            contentDescription = null,
                                            tint = WarningAmber,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = backendNoticeMessage.orEmpty(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = PureWhite,
                                        )
                                    }
                                }
                            }

                            if (selectedPortal == EntryPortal.OWNER) {
                                // Independent Owner/Admin Google-only Login Panel (NO student fields, NO hardcoded passwords)
                                Text(
                                    text = "دخول مخصّص حصرياً للمالك والمشرفين المعتمدين في الخادم.",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = PureWhite,
                                    textAlign = TextAlign.Center,
                                )
                                Surface(
                                    color = DarkGlassElevated,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, GoldHighlight.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = "حماية صلاحيات الإدارة:",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = GoldHighlight,
                                        )
                                        Text(
                                            text = "• لا توجد كلمات مرور أو أكواد سرية مخزّنة داخل التطبيق.\n" +
                                                "• تُمنح صلاحية المالك من الخادم فقط عبر سجل /admins/{UID} أو بريد المالك الموثّق.\n" +
                                                "• أي حساب طالب يحاول الدخول من هنا سيُرفض تلقائياً.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SoftTextOnNavy,
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .shadow(10.dp, RoundedCornerShape(50), spotColor = GoldPrimary.copy(alpha = 0.5f))
                                        .clip(RoundedCornerShape(50))
                                        .background(GooglePillBrush)
                                        .border(1.4.dp, GoldHighlight, RoundedCornerShape(50))
                                        .clickable(enabled = !isLoading) {
                                            manualClickStarted = true
                                            isCheckingSession = false
                                            errorMessage = null
                                            backendNoticeMessage = null
                                            isLoading = true
                                            onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
                                                onAuthSuccess = {
                                                    isLoading = false
                                                    onAuthSuccess()
                                                },
                                                onAuthError = { msg ->
                                                    isLoading = false
                                                    errorMessage = msg
                                                },
                                                scope = scope,
                                                onAuthCancelled = {
                                                    isLoading = false
                                                },
                                            )
                                        }
                                        .testTag("owner_google_sign_in_button"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (isLoading) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                color = RoyalPurplePrimary,
                                                strokeWidth = 2.5.dp,
                                            )
                                            Text(
                                                text = "جارٍ التحقق من حساب المالك...",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = RoyalPurpleDeep,
                                            )
                                        }
                                    } else {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                        ) {
                                            MulticolorGoogleG(modifier = Modifier.size(24.dp))
                                            Spacer(Modifier.width(12.dp))
                                            Text(
                                                text = "دخول المالك باستخدام Google",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = RoyalPurpleDeep,
                                            )
                                        }
                                    }
                                }

                                TextButton(
                                    onClick = { showOwnerGuideDialog = true },
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("owner_recovery_guide_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Info,
                                        contentDescription = null,
                                        tint = GoldHighlight,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "تهيئة واستعادة حساب المالك",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = GoldHighlight,
                                    )
                                }
                            } else {
                                // Username pill input
                                OutlinedTextField(
                                    value = username,
                                    onValueChange = {
                                        username = it
                                        errorMessage = null
                                    },
                                    placeholder = {
                                        Text(
                                            text = if (mode == AuthCardMode.LOGIN) "اسم الطالب" else "اختر اسم مستخدم فريد",
                                            color = MutedTextOnNavy,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Person,
                                            contentDescription = null,
                                            tint = PureWhite,
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(50),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = DarkInputBg,
                                        unfocusedContainerColor = DarkInputBg,
                                        focusedBorderColor = GoldLight,
                                        unfocusedBorderColor = DarkPurpleBorderBright.copy(alpha = 0.7f),
                                        focusedTextColor = PureWhite,
                                        unfocusedTextColor = PureWhite,
                                        cursorColor = GoldHighlight,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_username_input"),
                                )

                                // Password pill input with eye toggle
                                OutlinedTextField(
                                    value = password,
                                    onValueChange = {
                                        password = it
                                        errorMessage = null
                                    },
                                    placeholder = {
                                        Text("كلمة المرور", color = MutedTextOnNavy)
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Lock,
                                            contentDescription = null,
                                            tint = PureWhite,
                                        )
                                    },
                                    trailingIcon = {
                                        IconButton(
                                            onClick = { passwordVisible = !passwordVisible },
                                            modifier = Modifier.testTag("auth_password_toggle"),
                                        ) {
                                            Icon(
                                                imageVector = if (passwordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                                contentDescription = if (passwordVisible) "إخفاء كلمة المرور" else "إظهار كلمة المرور",
                                                tint = SoftTextOnNavy,
                                            )
                                        }
                                    },
                                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    singleLine = true,
                                    shape = RoundedCornerShape(50),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = DarkInputBg,
                                        unfocusedContainerColor = DarkInputBg,
                                        focusedBorderColor = GoldLight,
                                        unfocusedBorderColor = DarkPurpleBorderBright.copy(alpha = 0.7f),
                                        focusedTextColor = PureWhite,
                                        unfocusedTextColor = PureWhite,
                                        cursorColor = GoldHighlight,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_password_input"),
                                )

                                // Extra signup fields: confirm password + track/branch selector
                                if (mode == AuthCardMode.SIGNUP) {
                                    OutlinedTextField(
                                        value = confirmPassword,
                                        onValueChange = {
                                            confirmPassword = it
                                            errorMessage = null
                                        },
                                        placeholder = { Text("تأكيد كلمة المرور", color = MutedTextOnNavy) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Outlined.Lock,
                                                contentDescription = null,
                                                tint = GoldHighlight,
                                            )
                                        },
                                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                        singleLine = true,
                                        shape = RoundedCornerShape(50),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = DarkInputBg,
                                            unfocusedContainerColor = DarkInputBg,
                                            focusedBorderColor = GoldLight,
                                            unfocusedBorderColor = DarkPurpleBorderBright.copy(alpha = 0.7f),
                                            focusedTextColor = PureWhite,
                                            unfocusedTextColor = PureWhite,
                                            cursorColor = GoldHighlight,
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("auth_confirm_password_input"),
                                    )

                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = "اختر الصف / الفرع الدراسي:",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = GoldHighlight,
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            StudyTrack.entries.forEach { track ->
                                                val selected = selectedTrackCode == track.code
                                                Box(
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .clip(RoundedCornerShape(50))
                                                        .background(if (selected) GoldPillBrush else Brush.horizontalGradient(listOf(DarkInputBg, DarkGlassElevated)))
                                                        .border(
                                                            1.dp,
                                                            if (selected) GoldHighlight else DarkPurpleBorder,
                                                            RoundedCornerShape(50),
                                                        )
                                                        .clickable { selectedTrackCode = track.code }
                                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Text(
                                                        text = track.shortLabelAr,
                                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                        color = if (selected) OnGold else PureWhite,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.height(2.dp))

                                // Large Metallic Gold Pill CTA matching reference
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .shadow(14.dp, RoundedCornerShape(50), spotColor = GoldPrimary.copy(alpha = 0.65f))
                                        .clip(RoundedCornerShape(50))
                                        .background(GoldMetallicBrush)
                                        .border(1.4.dp, GoldHighlight, RoundedCornerShape(50))
                                        .clickable(enabled = !isLoading) {
                                            errorMessage = null
                                            val cleanUser = username.trim()
                                            if (cleanUser.length < 3) {
                                                errorMessage = "أدخل اسم مستخدم لا يقل عن 3 أحرف."
                                                return@clickable
                                            }
                                            if (password.length < 6) {
                                                errorMessage = "يجب أن تتكون كلمة المرور من 6 أحرف على الأقل."
                                                return@clickable
                                            }
                                            if (mode == AuthCardMode.SIGNUP && password != confirmPassword) {
                                                errorMessage = "كلمتا المرور غير متطابقتين."
                                                return@clickable
                                            }
                                            // Honest security disclosure — never fake login or store plaintext passwords in Firestore
                                            backendNoticeMessage = "حماية لبياناتك، لا يتم تخزين كلمات المرور كنص عادي داخل Firestore ولا يتم تنفيذ دخول وهمي. " +
                                                "يتطلب تسجيل الدخول باسم المستخدم وكلمة المرور فقط (دون بريد إلكتروني) ربط خادم مصادقة آمن (Cloud Functions + Custom Tokens). " +
                                                "يمكنك الآن الدخول الفوري الآمن باستخدام Google أدناه أو تصفح التطبيق كزائر."
                                        }
                                        .testTag("auth_primary_submit_button"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                    ) {
                                        Icon(
                                            imageVector = if (mode == AuthCardMode.LOGIN) Icons.AutoMirrored.Rounded.Login else Icons.Outlined.PersonAdd,
                                            contentDescription = null,
                                            tint = OnGold,
                                            modifier = Modifier.size(22.dp),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (mode == AuthCardMode.LOGIN) "دخول إلى المنصة" else "إنشاء حساب طالب",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = OnGold,
                                        )
                                    }
                                }

                                // Divider «أو»
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(1.dp)
                                            .background(Brush.horizontalGradient(listOf(Color.Transparent, RoyalPurpleGlow.copy(alpha = 0.7f)))),
                                    )
                                    Text(
                                        text = "أو",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = PureWhite,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(1.dp)
                                            .background(Brush.horizontalGradient(listOf(RoyalPurpleGlow.copy(alpha = 0.7f), Color.Transparent))),
                                    )
                                }

                                // Glossy White-Lavender Google Sign-In Pill (REAL Firebase Credential Manager auth)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 54.dp)
                                        .shadow(10.dp, RoundedCornerShape(50), spotColor = RoyalPurpleGlow.copy(alpha = 0.4f))
                                        .clip(RoundedCornerShape(50))
                                        .background(GooglePillBrush)
                                        .border(1.2.dp, PureWhite, RoundedCornerShape(50))
                                        .clickable(enabled = !isLoading) {
                                            manualClickStarted = true
                                            isCheckingSession = false
                                            errorMessage = null
                                            backendNoticeMessage = null
                                            isLoading = true
                                            onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
                                                onAuthSuccess = {
                                                    isLoading = false
                                                    onAuthSuccess()
                                                },
                                                onAuthError = { msg ->
                                                    isLoading = false
                                                    errorMessage = msg
                                                },
                                                scope = scope,
                                                onAuthCancelled = {
                                                    isLoading = false
                                                },
                                            )
                                        }
                                        .testTag("google_sign_in_button"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (isLoading || isCheckingSession) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                color = RoyalPurplePrimary,
                                                strokeWidth = 2.5.dp,
                                            )
                                            Text(
                                                text = if (isLoading) "جارٍ تسجيل الدخول..." else stringResource(R.string.sign_in_google),
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = RoyalPurpleDeep,
                                            )
                                        }
                                    } else {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                        ) {
                                            MulticolorGoogleG(modifier = Modifier.size(24.dp))
                                            Spacer(Modifier.width(12.dp))
                                            Text(
                                                text = stringResource(R.string.sign_in_google),
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = RoyalPurpleDeep,
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(2.dp))

                                // Card footer: مستخدم جديد؟ إنشاء حساب | بياناتك آمنة معنا
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                mode = if (mode == AuthCardMode.LOGIN) AuthCardMode.SIGNUP else AuthCardMode.LOGIN
                                                errorMessage = null
                                                backendNoticeMessage = null
                                            }
                                            .padding(horizontal = 6.dp, vertical = 10.dp)
                                            .testTag("auth_toggle_mode_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.PersonAdd,
                                            contentDescription = null,
                                            tint = GoldHighlight,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = if (mode == AuthCardMode.LOGIN) "مستخدم جديد؟ إنشاء حساب" else "لديك حساب؟ تسجيل الدخول",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = PureWhite,
                                            maxLines = 1,
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(20.dp)
                                            .background(PureWhite.copy(alpha = 0.3f)),
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Shield,
                                            contentDescription = null,
                                            tint = GoldHighlight,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "بياناتك آمنة معنا",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SoftTextOnNavy,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Overlapping top pill header
                    Row(
                        modifier = Modifier
                            .shadow(12.dp, RoundedCornerShape(50), spotColor = GoldPrimary.copy(alpha = 0.55f))
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFF280554), Color(0xFF42097E), Color(0xFF280554)))
                            )
                            .border(
                                1.6.dp,
                                Brush.horizontalGradient(listOf(GoldPrimary, GoldHighlight, GoldPrimary)),
                                RoundedCornerShape(50),
                            )
                            .padding(horizontal = 26.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = if (selectedPortal == EntryPortal.OWNER) Icons.Outlined.Shield else Icons.Rounded.Groups,
                            contentDescription = null,
                            tint = if (selectedPortal == EntryPortal.OWNER) GoldHighlight else PureWhite,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = when {
                                selectedPortal == EntryPortal.OWNER -> "غرفة المالك والإدارة"
                                mode == AuthCardMode.LOGIN -> stringResource(R.string.auth_card_title)
                                else -> "إنشاء حساب طالب"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite,
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                if (selectedPortal == EntryPortal.STUDENT) {
                    // Subtle recovery & guest actions below student card only
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = { showRecoveryDialog = true },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("auth_forgot_password_button"),
                        ) {
                            Text(
                                text = "نسيت كلمة المرور؟",
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldHighlight,
                            )
                        }

                        TextButton(
                            onClick = onContinueAsGuest,
                            modifier = Modifier.heightIn(min = 48.dp).testTag("guest_sign_in_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PersonOutline,
                                contentDescription = null,
                                tint = SoftTextOnNavy,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.continue_as_guest),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite,
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // Direct standalone Student AI Tutor access — technically independent from Firebase Auth
                    Surface(
                        color = DarkGlassElevated.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.2.dp, GoldBorder.copy(alpha = 0.8f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenStudentAi)
                            .testTag("auth_open_student_ai_button"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = GoldHighlight,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "المساعد الذكي للطلاب (بدون تسجيل دخول)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = GoldHighlight,
                                maxLines = 1,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(48.dp))
            }
        }
    }

    if (showRecoveryDialog) {
        AlertDialog(
            onDismissRequest = { showRecoveryDialog = false },
            containerColor = DarkGlassCard,
            titleContentColor = GoldHighlight,
            textContentColor = SoftTextOnNavy,
            title = { Text("استعادة الحساب وكلمة المرور", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "إذا كنت مسجلاً عبر حساب Google، يمكنك استعادة كلمة المرور مباشرة عبر إعدادات أمان Google.\n\n" +
                        "أما استعادة حسابات اسم المستخدم/كلمة المرور وتغييرها فتتطلب ربط خادم المصادقة الآمن (Cloud Functions / Auth Backend) غير المفعّل حالياً في المشروع."
                )
            },
            confirmButton = {
                Button(
                    onClick = { showRecoveryDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold),
                ) {
                    Text("حسناً", fontWeight = FontWeight.Bold)
                }
            },
        )
    }

    if (showOwnerGuideDialog) {
        AlertDialog(
            onDismissRequest = { showOwnerGuideDialog = false },
            containerColor = DarkGlassCard,
            titleContentColor = GoldHighlight,
            textContentColor = SoftTextOnNavy,
            title = { Text("تهيئة واستعادة حساب المالك", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        "1. افتح Firebase Console وفعّل موفّر Google في Authentication → Sign-in method."
                    )
                    Text(
                        "2. أضف اسم الحزمة وبصمتي SHA-1 وSHA-256 إلى تطبيق Android، ثم نزّل ملف google-services.json الأصلي واستبدله في المسارين (app/ و root)."
                    )
                    Text(
                        "3. لمنح أو استعادة صلاحية المالك من الخادم فقط:\n" +
                            "• انسخ UID لحسابك من Firebase Authentication.\n" +
                            "• أنشئ مستنداً داخل Firestore في المجموعة admins بالمعرّف نفسه (admins/{OWNER_UID}) أو استخدم البريد الموثّق:\n$ADMIN_EMAIL"
                    )
                    Text(
                        "4. اسم الحزمة: com.aistudio.syrianexams.qmktxr",
                        color = GoldLight,
                        style = MaterialTheme.typography.labelSmall,
                    )
                    Text(
                        "لا يمكن لأي طالب كتابة مستند داخل admins لأن قواعد الأمان تمنع الكتابة من التطبيق كلياً.",
                        color = WarningAmber,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showOwnerGuideDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold),
                ) {
                    Text("فهمت", fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}

/** Crisp authentic 4-color Google 'G' emblem drawn via Compose Canvas */
@Composable
private fun MulticolorGoogleG(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.20f
        val inset = strokeWidth / 2f
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val topLeft = Offset(inset, inset)

        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
        )
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 45f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
        )
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 140f,
            sweepAngle = 75f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
        )
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 215f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.50f, size.height * 0.50f),
            end = Offset(size.width - inset * 0.6f, size.height * 0.50f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Butt,
        )
    }
}
