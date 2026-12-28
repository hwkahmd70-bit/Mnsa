package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AiQuestionDraft
import com.example.data.AiStreamState
import com.example.data.PdfImportJob
import com.example.data.Question
import com.example.data.QuestionType
import com.example.data.StudyTrack
import com.example.data.Subject
import com.example.data.UiState
import com.example.ui.OwnerAiViewModel
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import com.example.data.AdminLog
import com.example.data.OwnerStatsSummary
import com.example.ui.PdfPublishMode
import com.example.ui.theme.DarkGlassCard
import com.example.ui.theme.DarkGlassElevated
import com.example.ui.theme.DarkGlassSurface
import com.example.ui.theme.DarkInputBg
import com.example.ui.theme.DarkPurpleBorder
import com.example.ui.theme.DarkPurpleBorderBright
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
import com.example.ui.theme.PurpleInk
import com.example.ui.theme.RoyalPurpleDark
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.RoyalPurplePrimary
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftTextOnNavy
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun OwnerAiRoomScreen(
    ownerAiViewModel: OwnerAiViewModel,
    subjects: List<Subject>,
    allQuestions: List<Question>,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
    showHeader: Boolean = true,
) {
    if (showHeader) {
        BackHandler { onBack() }
    }

    val feedback by ownerAiViewModel.feedback.collectAsStateWithLifecycle()
    LaunchedEffect(feedback) {
        val msg = feedback
        if (!msg.isNullOrBlank()) {
            onShowMessage(msg)
            ownerAiViewModel.consumeFeedback()
        }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("مساعد الإدارة", "مولّد PDF", "مساعد التطوير", "السجل", "الإحصائيات")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightLavenderBackgroundBrush),
    ) {
        if (showHeader) {
            // Luxury Royal Purple & Gold Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(RoyalPurpleDeep, RoyalPurpleDark, RoyalPurplePrimary))
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("owner_ai_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "رجوع",
                            tint = GoldHighlight,
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        color = GoldPrimary.copy(alpha = 0.2f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, GoldBorder),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = GoldHighlight,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "غرفة المالك الذكية AI",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = GoldHighlight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "مخصصة حصرياً لحساب المالك • محمية بقواعد Firebase",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftTextOnNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 12.dp,
            containerColor = RoyalPurpleDark,
            contentColor = GoldHighlight,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = GoldHighlight,
                    height = 3.dp,
                )
            },
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                            ),
                            maxLines = 1,
                        )
                    },
                    selectedContentColor = GoldHighlight,
                    unselectedContentColor = MutedTextOnNavy,
                    modifier = Modifier.testTag("owner_ai_tab_$idx"),
                )
            }
        }

        when (selectedTab) {
            0 -> OwnerAdminAssistantTab(vm = ownerAiViewModel)
            1 -> OwnerPdfGeneratorTab(
                vm = ownerAiViewModel,
                subjects = subjects,
                allQuestions = allQuestions,
            )
            2 -> OwnerDevAssistantTab(vm = ownerAiViewModel)
            3 -> OwnerImportHistoryTab(vm = ownerAiViewModel)
            else -> OwnerStatsAndSettingsTab(vm = ownerAiViewModel)
        }
    }
}

@Composable
private fun OwnerAdminAssistantTab(vm: OwnerAiViewModel) {
    val messages by vm.adminChatMessages.collectAsStateWithLifecycle()
    val streamState by vm.adminStreamState.collectAsStateWithLifecycle()
    var input by rememberSaveable { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = DarkGlassElevated,
            border = BorderStroke(0.8.dp, GoldBorder.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Security, contentDescription = null, tint = GoldHighlight, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "مساعد الإدارة المستقل (خاص بالمالك فقط ومفصول تماماً عن مساعد الطلاب). يفيدك في تخطيط المنهاج، تدقيق الأسئلة، واستراتيجية الاختبارات.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite,
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (messages.isEmpty()) {
                item {
                    Surface(
                        color = DarkGlassCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(0.8.dp, DarkPurpleBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldHighlight)
                                Spacer(Modifier.width(8.dp))
                                Text("أمثلة مهام لمساعد الإدارة:", fontWeight = FontWeight.Bold, color = GoldHighlight)
                            }
                            listOf(
                                "اقترح توزيعاً متوازناً لصعوبة الأسئلة في امتحان فيزياء البكالوريا العلمي",
                                "كيف أراجع جودة الأسئلة المستخرجة من ملف PDF قبل نشرها للطلاب؟",
                                "أعدّ لي خطة نشر أسبوعية لتغطية وحدات الصف التاسع بالكامل",
                            ).forEach { sample ->
                                TextButton(onClick = { input = sample }) {
                                    Text("• $sample", color = PureWhite)
                                }
                            }
                        }
                    }
                }
            }
            items(messages, key = { it.id }) { msg ->
                val isUser = msg.role == "user"
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isUser) Alignment.CenterStart else Alignment.CenterEnd,
                ) {
                    Surface(
                        color = if (isUser) RoyalPurplePrimary else DarkGlassCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            0.8.dp,
                            if (isUser) DarkPurpleBorderBright else GoldBorder.copy(alpha = 0.6f),
                        ),
                        modifier = Modifier.fillMaxWidth(0.9f),
                    ) {
                        Text(
                            text = msg.content,
                            color = PureWhite,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }
            }
            when (val st = streamState) {
                is AiStreamState.Streaming -> item {
                    Surface(
                        color = DarkGlassCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(0.8.dp, GoldBorder),
                        modifier = Modifier.fillMaxWidth(0.9f),
                    ) {
                        Text(st.text, color = PureWhite, modifier = Modifier.padding(14.dp))
                    }
                }
                is AiStreamState.Loading -> item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = GoldHighlight)
                        Spacer(Modifier.width(8.dp))
                        Text("جاري إعداد توصية الإدارة...", style = MaterialTheme.typography.bodySmall, color = GoldHighlight)
                    }
                }
                is AiStreamState.Error -> item {
                    Surface(color = ErrorSoftContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(st.message, color = OnErrorContainer, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                    }
                }
                else -> Unit
            }
        }

        Surface(
            color = DarkGlassSurface,
            border = BorderStroke(1.dp, DarkPurpleBorder),
            shadowElevation = 6.dp,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("اسأل مساعد الإدارة عن التنظيم أو المحتوى...", color = SlateMuted) },
                    colors = ownerDarkTextFieldColors(),
                    modifier = Modifier.weight(1f).testTag("owner_admin_ai_input"),
                    maxLines = 3,
                )
                val sendEnabled = input.isNotBlank() && streamState !is AiStreamState.Streaming
                IconButton(
                    onClick = {
                        vm.sendAdminAssistantPrompt(input)
                        input = ""
                    },
                    enabled = sendEnabled,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (sendEnabled) GoldPrimary else DarkGlassElevated)
                        .testTag("owner_admin_ai_send_button"),
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "إرسال",
                        tint = if (sendEnabled) OnGold else SlateMuted,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OwnerPdfGeneratorTab(
    vm: OwnerAiViewModel,
    subjects: List<Subject>,
    allQuestions: List<Question>,
) {
    val context = LocalContext.current
    val selectedPdf by vm.selectedPdf.collectAsStateWithLifecycle()
    val extractionState by vm.extractionState.collectAsStateWithLifecycle()
    val detectionNote by vm.lastDetectionNote.collectAsStateWithLifecycle()
    val sessionDrafts by vm.sessionDrafts.collectAsStateWithLifecycle()
    val remoteDraftsState by vm.draftsState.collectAsStateWithLifecycle()
    val isPublishing by vm.isPublishing.collectAsStateWithLifecycle()
    val publishMode by vm.publishMode.collectAsStateWithLifecycle()

    val remoteDrafts = (remoteDraftsState as? UiState.Success)?.data.orEmpty()
    val displayedDrafts = remember(sessionDrafts, remoteDrafts) {
        (sessionDrafts + remoteDrafts).distinctBy { it.id }
    }

    var selectedTrackCode by rememberSaveable { mutableStateOf(StudyTrack.BAC_SCI.code) }
    val selectedTrack = StudyTrack.fromCode(selectedTrackCode)
    val trackSubjects = remember(subjects, selectedTrackCode) {
        subjects.filter { it.track == selectedTrackCode }.sortedBy { it.orderIndex }
    }
    var selectedSubjectId by rememberSaveable(selectedTrackCode) {
        mutableStateOf(trackSubjects.firstOrNull()?.id.orEmpty())
    }
    val selectedSubject = trackSubjects.firstOrNull { it.id == selectedSubjectId }
        ?: trackSubjects.firstOrNull()

    var unitInput by rememberSaveable { mutableStateOf("") }
    var lessonInput by rememberSaveable { mutableStateOf("") }
    var chosenTypes by remember {
        mutableStateOf(setOf(QuestionType.MCQ, QuestionType.TRUE_FALSE, QuestionType.EXPLAIN, QuestionType.DEFINE))
    }
    var editingDraft by remember { mutableStateOf<AiQuestionDraft?>(null) }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            vm.inspectSelectedPdf(context, uri, selectedTrack, selectedSubject)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Honest storage notice
        item {
            Surface(
                color = DarkGlassElevated,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.8.dp, DarkPurpleBorder),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = GoldHighlight, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "تُعالج ملفات PDF على دفعات صغيرة آمنة مباشرة دون أذونات تخزين شاملة. يدعم جميع أنماط الأسئلة الـ 12 مع تصحيح صح/خطأ ضمن الإجابة النموذجية.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite,
                    )
                }
            }
        }

        // Step 1: Track & Subject selection
        item {
            Surface(
                color = DarkGlassCard,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.65f)),
                shadowElevation = 4.dp,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "1. حدّد الصف والمادة (لمنع تداخل الأسئلة)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = GoldHighlight,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        StudyTrack.entries.forEach { track ->
                            FilterChip(
                                selected = track == selectedTrack,
                                onClick = {
                                    selectedTrackCode = track.code
                                    selectedSubjectId = ""
                                },
                                label = { Text(track.shortLabelAr) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = DarkGlassElevated,
                                    labelColor = PureWhite,
                                    selectedContainerColor = GoldPrimary,
                                    selectedLabelColor = OnGold,
                                ),
                            )
                        }
                    }

                    if (trackSubjects.isEmpty()) {
                        Text(
                            text = "لا توجد مواد مسجلة لهذا الصف بعد. يمكنك إضافتها من زر «مزامنة كامل المنهاج السوري» في لوحة الإدارة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarningAmber,
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            trackSubjects.forEach { subj ->
                                FilterChip(
                                    selected = subj.id == selectedSubject?.id,
                                    onClick = { selectedSubjectId = subj.id },
                                    label = { Text(subj.nameAr) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = DarkGlassElevated,
                                        labelColor = PureWhite,
                                        selectedContainerColor = GoldPrimary,
                                        selectedLabelColor = OnGold,
                                    ),
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = unitInput,
                            onValueChange = { unitInput = it },
                            label = { Text("الوحدة (اختياري)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = ownerDarkTextFieldColors(),
                        )
                        OutlinedTextField(
                            value = lessonInput,
                            onValueChange = { lessonInput = it },
                            label = { Text("الدرس (اختياري)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = ownerDarkTextFieldColors(),
                        )
                    }
                }
            }
        }

        // Step 2: PDF Picker & Batch Range
        item {
            Surface(
                color = DarkGlassCard,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.65f)),
                shadowElevation = 4.dp,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "2. ارفع ملف PDF وحدّد الدفعة",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = GoldHighlight,
                    )

                    Button(
                        onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalPurplePrimary,
                            contentColor = PureWhite,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("owner_pick_pdf_button"),
                    ) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (selectedPdf.uri == null) "اختيار ملف PDF من الجهاز" else "تغيير ملف PDF",
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    if (selectedPdf.uri != null) {
                        Surface(
                            color = DarkGlassElevated,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.8.dp, DarkPurpleBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = GoldHighlight)
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = selectedPdf.fileName,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = PureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "عدد الصفحات: ${selectedPdf.totalPages} • الدفعة الحالية: ص ${selectedPdf.startPage} إلى ص ${selectedPdf.endPage}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SlateMuted,
                                    )
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = {
                                    vm.updatePageRange(
                                        (selectedPdf.startPage - 2).coerceAtLeast(1),
                                        (selectedPdf.startPage - 1).coerceAtLeast(1),
                                    )
                                },
                                enabled = selectedPdf.startPage > 1,
                                border = BorderStroke(1.dp, DarkPurpleBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldHighlight),
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) {
                                Text("الدفعة السابقة")
                            }
                            OutlinedButton(
                                onClick = { vm.advanceToNextBatch() },
                                enabled = selectedPdf.endPage < selectedPdf.totalPages,
                                border = BorderStroke(1.dp, DarkPurpleBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldHighlight),
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) {
                                Text("الدفعة التالية")
                            }
                        }
                    }

                    Text(
                        text = "آلية النشر بعد الاستخراج:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = GoldHighlight,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PdfPublishMode.entries.forEach { mode ->
                            FilterChip(
                                selected = publishMode == mode,
                                onClick = { vm.setPublishMode(mode) },
                                label = { Text(mode.labelAr, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = DarkGlassElevated,
                                    labelColor = PureWhite,
                                    selectedContainerColor = GoldPrimary,
                                    selectedLabelColor = OnGold,
                                ),
                                modifier = Modifier.testTag("owner_publish_mode_${mode.name.lowercase()}"),
                            )
                        }
                    }
                    Text(
                        text = if (publishMode == PdfPublishMode.AUTO_ADD_AFTER_QUALITY_CHECK) {
                            "يُفحص كل سؤال تلقائياً (طول النص، عدم التكرار، تطابق المادة والصف، وصحة الخيارات/الإجابة النموذجية) ويُنشر فوراً ما يجتاز الفحص."
                        } else {
                            "تُحفظ الأسئلة كمسودات للمراجعة والتعديل قبل الضغط على «اعتماد ونشر»."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateMuted,
                    )

                    Text(
                        text = "أنماط الأسئلة المطلوبة (${QuestionType.entries.size} نوعاً):",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = GoldHighlight,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        QuestionType.entries.forEach { qType ->
                            val isSelected = qType in chosenTypes
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    chosenTypes = if (isSelected && chosenTypes.size > 1) {
                                        chosenTypes - qType
                                    } else {
                                        chosenTypes + qType
                                    }
                                },
                                label = { Text(qType.labelAr, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = DarkGlassElevated,
                                    labelColor = SlateMuted,
                                    selectedContainerColor = RoyalPurplePrimary,
                                    selectedLabelColor = GoldHighlight,
                                ),
                            )
                        }
                    }

                    Button(
                        onClick = {
                            vm.extractBatch(
                                context = context,
                                track = selectedTrack,
                                subject = selectedSubject,
                                preferredUnit = unitInput.trim(),
                                preferredLesson = lessonInput.trim(),
                                requestedTypes = chosenTypes,
                                existingQuestions = allQuestions,
                            )
                        },
                        enabled = selectedPdf.uri != null &&
                            selectedSubject != null &&
                            extractionState !is AiStreamState.Streaming &&
                            extractionState !is AiStreamState.Loading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = OnGold,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("owner_generate_questions_button"),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("تحليل الدفعة واستخراج الأسئلة", fontWeight = FontWeight.Bold)
                    }

                    when (val st = extractionState) {
                        is AiStreamState.Loading, is AiStreamState.Streaming -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(top = 4.dp),
                            ) {
                                CircularProgressIndicator(
                                    color = GoldHighlight,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = if (st is AiStreamState.Streaming) st.text else "جاري الاتصال بالذكاء الاصطناعي...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GoldHighlight,
                                )
                            }
                        }
                        is AiStreamState.Success -> {
                            Surface(
                                color = SuccessContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(st.text, style = MaterialTheme.typography.bodySmall, color = PureWhite)
                                }
                            }
                        }
                        is AiStreamState.Error -> {
                            Surface(
                                color = ErrorSoftContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().testTag("owner_ai_error_banner"),
                            ) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = ErrorCrimson, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(st.message, style = MaterialTheme.typography.bodySmall, color = OnErrorContainer)
                                }
                            }
                        }
                        AiStreamState.Idle -> Unit
                    }

                    detectionNote?.let { note ->
                        Text(
                            text = note,
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldHighlight,
                        )
                    }
                }
            }
        }

        // Step 3: Draft Review & Owner Approval
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "3. مسودات المراجعة (${displayedDrafts.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = GoldHighlight,
                )
                if (displayedDrafts.isNotEmpty() && selectedSubject != null) {
                    val approvedCount = displayedDrafts.count { it.approved }
                    Button(
                        onClick = { vm.publishApprovedDrafts(selectedSubject, remoteDrafts) },
                        enabled = approvedCount > 0 && !isPublishing,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SuccessGreen,
                            contentColor = PureWhite,
                        ),
                        modifier = Modifier.testTag("owner_publish_drafts_button"),
                    ) {
                        if (isPublishing) {
                            CircularProgressIndicator(color = PureWhite, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        } else {
                            Icon(Icons.Rounded.Publish, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text("اعتماد ونشر ($approvedCount)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (displayedDrafts.isEmpty()) {
            item {
                Surface(
                    color = DarkGlassCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(0.8.dp, DarkPurpleBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(Icons.Rounded.Description, contentDescription = null, tint = SlateMuted, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "لا توجد مسودات قيد المراجعة حالياً",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = PurpleInk,
                        )
                        Text(
                            text = "اختر ملف PDF واضغط «تحليل الدفعة» لتوليد أسئلة ومراجعتها قبل النشر.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted,
                        )
                    }
                }
            }
        } else {
            items(displayedDrafts, key = { it.id }) { draft ->
                DraftReviewCard(
                    draft = draft,
                    onToggleApproved = { vm.toggleDraftApproved(draft.id) },
                    onEdit = { editingDraft = draft },
                    onDelete = { vm.removeDraft(draft.id) },
                )
            }
        }
    }

    editingDraft?.let { draft ->
        EditDraftDialog(
            draft = draft,
            onDismiss = { editingDraft = null },
            onSave = { updated ->
                vm.updateDraft(updated)
                editingDraft = null
            },
        )
    }
}

@Composable
private fun DraftReviewCard(
    draft: AiQuestionDraft,
    onToggleApproved: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        color = DarkGlassCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (draft.isDuplicate) 1.5.dp else 1.dp,
            color = if (draft.isDuplicate) WarningAmber else GoldBorder.copy(alpha = 0.6f),
        ),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Checkbox(
                    checked = draft.approved,
                    onCheckedChange = { onToggleApproved() },
                    colors = CheckboxDefaults.colors(checkedColor = SuccessGreen, uncheckedColor = SlateMuted),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${draft.typeEnum.labelAr} • ص ${draft.pageNumber}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = GoldHighlight,
                    )
                    if (draft.unitTitle.isNotBlank() || draft.lessonTitle.isNotBlank()) {
                        Text(
                            text = listOf(draft.unitTitle, draft.lessonTitle).filter { it.isNotBlank() }.joinToString(" › "),
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "تعديل السؤال", tint = GoldHighlight)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف المسودة", tint = ErrorCrimson)
                }
            }

            if (draft.isDuplicate) {
                Surface(color = WarningAmber.copy(alpha = 0.16f), shape = RoundedCornerShape(8.dp)) {
                    Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = draft.duplicateReason.ifBlank { "تم اكتشاف تشابه مع سؤال موجود." },
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                        )
                    }
                }
            }

            Text(
                text = draft.text,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = PureWhite,
            )

            if (draft.options.isNotEmpty()) {
                draft.options.forEachIndexed { idx, opt ->
                    val isCorrect = idx == draft.correctIndex.toInt()
                    Text(
                        text = "${if (isCorrect) "✓" else "•"} $opt",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Normal,
                        ),
                        color = if (isCorrect) SuccessGreen else SlateMuted,
                    )
                }
            }

            if (draft.modelAnswer.isNotBlank()) {
                Text(
                    text = "الإجابة النموذجية: ${draft.modelAnswer}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = GoldLight,
                )
            }
            if (draft.explanation.isNotBlank()) {
                Text(
                    text = "الشرح: ${draft.explanation}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted,
                )
            }
        }
    }
}

@Composable
private fun EditDraftDialog(
    draft: AiQuestionDraft,
    onDismiss: () -> Unit,
    onSave: (AiQuestionDraft) -> Unit,
) {
    var text by remember { mutableStateOf(draft.text) }
    var modelAnswer by remember { mutableStateOf(draft.modelAnswer) }
    var explanation by remember { mutableStateOf(draft.explanation) }
    var unitTitle by remember { mutableStateOf(draft.unitTitle) }
    var lessonTitle by remember { mutableStateOf(draft.lessonTitle) }
    var pageText by remember { mutableStateOf(draft.pageNumber.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkGlassCard,
        titleContentColor = PureWhite,
        textContentColor = SlateMuted,
        title = { Text("تعديل مسودة السؤال", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("نص السؤال") }, maxLines = 4, colors = ownerDarkTextFieldColors())
                OutlinedTextField(value = modelAnswer, onValueChange = { modelAnswer = it }, label = { Text("الإجابة النموذجية") }, maxLines = 3, colors = ownerDarkTextFieldColors())
                OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("الشرح") }, maxLines = 3, colors = ownerDarkTextFieldColors())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = unitTitle, onValueChange = { unitTitle = it }, label = { Text("الوحدة") }, colors = ownerDarkTextFieldColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = lessonTitle, onValueChange = { lessonTitle = it }, label = { Text("الدرس") }, colors = ownerDarkTextFieldColors(), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = pageText, onValueChange = { pageText = it.filter(Char::isDigit) }, label = { Text("رقم الصفحة") }, singleLine = true, colors = ownerDarkTextFieldColors())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        draft.copy(
                            text = text.trim(),
                            modelAnswer = modelAnswer.trim(),
                            explanation = explanation.trim(),
                            unitTitle = unitTitle.trim(),
                            lessonTitle = lessonTitle.trim(),
                            pageNumber = pageText.toLongOrNull()?.coerceAtLeast(1L) ?: draft.pageNumber,
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold),
            ) {
                Text("حفظ التعديل", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء", color = GoldHighlight) }
        },
    )
}

@Composable
private fun OwnerDevAssistantTab(vm: OwnerAiViewModel) {
    val messages by vm.devChatMessages.collectAsStateWithLifecycle()
    val streamState by vm.devStreamState.collectAsStateWithLifecycle()
    var input by rememberSaveable { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        // Honest technical boundary banner
        Surface(
            color = DarkGlassElevated,
            border = BorderStroke(0.8.dp, GoldBorder.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = GoldHighlight, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "تنويه صريح: لا يمكن للتطبيق المثبّت تعديل شيفرة Kotlin أو إعادة بناء APK ذاتياً. هذا المساعد يحلل أوامرك ويحدد الملفات الدقيقة ويصيغ خطة ومواصفات تنفيذ جاهزة للمطور أو بيئة التطوير/CI.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite,
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (messages.isEmpty()) {
                item {
                    Surface(
                        color = DarkGlassCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(0.8.dp, DarkPurpleBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.SmartToy, contentDescription = null, tint = GoldHighlight)
                                Spacer(Modifier.width(8.dp))
                                Text("أمثلة أوامر لمساعد التطوير:", fontWeight = FontWeight.Bold, color = GoldHighlight)
                            }
                            listOf(
                                "اقترح تحسينات لتخطيط الصفحة الرئيسية دون تغيير البيانات",
                                "كيف أضيف ميزة تصفية الأسئلة حسب رقم الصفحة داخل SubjectDetailScreen؟",
                                "راجع قواعد الأمان المطلوبة قبل إضافة ميزة الإشعارات",
                            ).forEach { sample ->
                                TextButton(onClick = { input = sample }) {
                                    Text("• $sample", color = PureWhite)
                                }
                            }
                        }
                    }
                }
            }
            items(messages, key = { it.id }) { msg ->
                val isUser = msg.role == "user"
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isUser) Alignment.CenterStart else Alignment.CenterEnd,
                ) {
                    Surface(
                        color = if (isUser) RoyalPurplePrimary else DarkGlassCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            0.8.dp,
                            if (isUser) DarkPurpleBorderBright else GoldBorder.copy(alpha = 0.6f),
                        ),
                        modifier = Modifier.fillMaxWidth(0.9f),
                    ) {
                        Text(
                            text = msg.content,
                            color = PureWhite,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }
            }
            when (val st = streamState) {
                is AiStreamState.Streaming -> item {
                    Surface(
                        color = DarkGlassCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(0.8.dp, GoldBorder),
                        modifier = Modifier.fillMaxWidth(0.9f),
                    ) {
                        Text(st.text, color = PureWhite, modifier = Modifier.padding(14.dp))
                    }
                }
                is AiStreamState.Loading -> item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = GoldHighlight)
                        Spacer(Modifier.width(8.dp))
                        Text("جاري إعداد التحليل الهندسي...", style = MaterialTheme.typography.bodySmall, color = GoldHighlight)
                    }
                }
                is AiStreamState.Error -> item {
                    Surface(color = ErrorSoftContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(st.message, color = OnErrorContainer, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                    }
                }
                else -> Unit
            }
        }

        Surface(
            color = DarkGlassSurface,
            border = BorderStroke(1.dp, DarkPurpleBorder),
            shadowElevation = 6.dp,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("اكتب أمر تطوير أو تحليل هندسي...", color = SlateMuted) },
                    colors = ownerDarkTextFieldColors(),
                    modifier = Modifier.weight(1f).testTag("owner_dev_input"),
                    maxLines = 3,
                )
                val sendEnabled = input.isNotBlank() && streamState !is AiStreamState.Streaming
                IconButton(
                    onClick = {
                        vm.sendDevAssistantPrompt(input)
                        input = ""
                    },
                    enabled = sendEnabled,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (sendEnabled) GoldPrimary else DarkGlassElevated)
                        .testTag("owner_dev_send_button"),
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "إرسال",
                        tint = if (sendEnabled) OnGold else SlateMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun OwnerImportHistoryTab(vm: OwnerAiViewModel) {
    val jobsState by vm.pdfJobsState.collectAsStateWithLifecycle()

    when (val state = jobsState) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = GoldHighlight)
        }
        is UiState.Error -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(state.message, color = ErrorCrimson)
        }
        is UiState.Success -> {
            if (state.data.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.History, contentDescription = null, tint = SlateMuted, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("لا توجد عمليات استيراد PDF مسجلة بعد.", color = PurpleInk, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.data, key = { it.id }) { job: PdfImportJob ->
                        Surface(
                            color = DarkGlassCard,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(0.8.dp, GoldBorder.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(job.fileName, fontWeight = FontWeight.Bold, color = PureWhite)
                                Text(
                                    text = "${StudyTrack.fromCode(job.track).shortLabelAr} • ${job.subjectName.ifBlank { "غير محددة" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GoldHighlight,
                                )
                                Text(
                                    text = "آخر صفحة معالجة: ${job.lastProcessedPage} من ${job.totalPages} • الحالة: ${job.status}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateMuted,
                                )
                                if (job.lastError.isNotBlank()) {
                                    Text(job.lastError, style = MaterialTheme.typography.labelSmall, color = ErrorCrimson)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ownerDarkTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = DarkInputBg,
    unfocusedContainerColor = DarkInputBg,
    focusedBorderColor = GoldLight,
    unfocusedBorderColor = DarkPurpleBorder,
    focusedLabelColor = GoldHighlight,
    unfocusedLabelColor = SlateMuted,
    focusedTextColor = PureWhite,
    unfocusedTextColor = PureWhite,
    cursorColor = GoldHighlight,
)

@Composable
private fun OwnerStatsAndSettingsTab(vm: OwnerAiViewModel) {
    val statsState by vm.ownerStatsState.collectAsStateWithLifecycle()
    val appSettings by vm.appSettingsState.collectAsStateWithLifecycle()
    val logsState by vm.adminLogsState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Settings card
        item {
            Surface(
                color = DarkGlassCard,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, tint = GoldHighlight)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "إعدادات الاختبارات العامة",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = GoldHighlight,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = "إظهار الإجابات الصحيحة والشرح بعد الاختبار",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = PureWhite,
                            )
                            Text(
                                text = if (appSettings.showCorrectAnswersAfterExam) {
                                    "مفعّل: يرى الطالب التصحيح التفصيلي والشرح بعد تسليم الاختبار."
                                } else {
                                    "مخفي: يرى الطالب نتيجته النهائية فقط دون الإجابات الصحيحة."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateMuted,
                            )
                        }
                        Switch(
                            checked = appSettings.showCorrectAnswersAfterExam,
                            onCheckedChange = { vm.setShowCorrectAnswers(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = OnGold,
                                checkedTrackColor = GoldPrimary,
                                uncheckedThumbColor = SlateMuted,
                                uncheckedTrackColor = DarkInputBg,
                            ),
                            modifier = Modifier.testTag("owner_show_answers_switch"),
                        )
                    }
                }
            }
        }

        // Stats header + refresh
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.BarChart, contentDescription = null, tint = GoldHighlight)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "إحصائيات المنصة الحقيقية",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = GoldHighlight,
                    )
                }
                IconButton(
                    onClick = { vm.refreshOwnerStats() },
                    modifier = Modifier.testTag("owner_refresh_stats_button"),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "تحديث الإحصائيات", tint = GoldHighlight)
                }
            }
        }

        when (val st = statsState) {
            is UiState.Loading -> item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = GoldHighlight)
                }
            }
            is UiState.Error -> item {
                Surface(color = ErrorSoftContainer, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(st.message, color = OnErrorContainer, modifier = Modifier.padding(14.dp))
                }
            }
            is UiState.Success -> {
                val stats: OwnerStatsSummary = st.data
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OwnerKpiTile("إجمالي الحسابات", "${stats.totalUsers}", Modifier.weight(1f))
                            OwnerKpiTile("الطلاب النشطون", "${stats.activeStudents}", Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OwnerKpiTile("الاختبارات المحلولة", "${stats.totalExamsTaken}", Modifier.weight(1f))
                            OwnerKpiTile("إجمالي الأسئلة", "${stats.totalQuestions}", Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OwnerKpiTile("عدد المواد", "${stats.totalSubjects}", Modifier.weight(1f))
                            OwnerKpiTile("نماذج الاختبارات", "${stats.totalExams}", Modifier.weight(1f))
                        }
                    }
                }

                // Honest APK download notice
                item {
                    Surface(
                        color = DarkGlassElevated,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.8.dp, DarkPurpleBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = GoldLight, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "ملاحظة: عدد تنزيلات APK الخارجي لا يمكن قياسه بدقة من داخل التطبيق ويتطلب تقارير Google Play Console أو خادم التوزيع.",
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateMuted,
                            )
                        }
                    }
                }

                // Users by track
                if (stats.usersByTrack.isNotEmpty()) {
                    item {
                        Surface(
                            color = DarkGlassCard,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(0.8.dp, DarkPurpleBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("توزيع الطلاب حسب الصف:", fontWeight = FontWeight.Bold, color = GoldHighlight)
                                StudyTrack.entries.forEach { track ->
                                    val count = stats.usersByTrack[track.code] ?: 0
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(track.labelAr, style = MaterialTheme.typography.bodySmall, color = PureWhite)
                                        Text("$count", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = GoldLight)
                                    }
                                }
                            }
                        }
                    }
                }

                // Questions by subject
                if (stats.questionsBySubject.isNotEmpty()) {
                    item {
                        Surface(
                            color = DarkGlassCard,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(0.8.dp, DarkPurpleBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("عدد الأسئلة لكل مادة:", fontWeight = FontWeight.Bold, color = GoldHighlight)
                                stats.questionsBySubject.forEach { (subjName, count) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(subjName, style = MaterialTheme.typography.bodySmall, color = PureWhite)
                                        Text("$count سؤال", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = GoldLight)
                                    }
                                }
                            }
                        }
                    }
                }

                // Students list
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Group, contentDescription = null, tint = GoldHighlight)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "حسابات الطلاب (${stats.students.size})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = GoldHighlight,
                        )
                    }
                }

                if (stats.students.isEmpty()) {
                    item {
                        Text("لا توجد حسابات طلاب مسجلة حالياً.", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    }
                } else {
                    items(stats.students, key = { it.id.ifBlank { it.userId } }) { student ->
                        Surface(
                            color = DarkGlassCard,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.8.dp, DarkPurpleBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = student.displayName.ifBlank { "طالب" },
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = PureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (student.email.isNotBlank()) {
                                        Text(
                                            text = student.email,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SlateMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Text(
                                        text = student.trackEnum.labelAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldLight,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${student.totalExamsTaken} اختبار",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = PureWhite,
                                    )
                                    Text(
                                        text = "دقة ${student.accuracyPercent}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SuccessGreen,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Admin Logs
        item {
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Security, contentDescription = null, tint = GoldHighlight)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "سجل العمليات الإدارية",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = GoldHighlight,
                )
            }
        }

        when (val ls = logsState) {
            is UiState.Loading -> item {
                Text("جاري تحميل السجل...", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
            }
            is UiState.Error -> item {
                Text(ls.message, style = MaterialTheme.typography.bodySmall, color = ErrorCrimson)
            }
            is UiState.Success -> {
                if (ls.data.isEmpty()) {
                    item {
                        Text("لا توجد عمليات إدارية مسجلة بعد.", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    }
                } else {
                    items(ls.data, key = { it.id }) { log: AdminLog ->
                        Surface(
                            color = DarkGlassCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.6.dp, DarkPurpleBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(log.action, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = GoldLight)
                                if (log.target.isNotBlank()) {
                                    Text("الهدف: ${log.target}", style = MaterialTheme.typography.labelSmall, color = PureWhite)
                                }
                                if (log.details.isNotBlank()) {
                                    Text(log.details, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                                }
                                HorizontalDivider(color = DarkPurpleBorder.copy(alpha = 0.25f), modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnerKpiTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = DarkGlassCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.9.dp, GoldBorder.copy(alpha = 0.55f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = GoldHighlight,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SlateMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
