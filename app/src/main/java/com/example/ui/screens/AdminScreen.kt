package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DifficultyLevel
import com.example.data.Exam
import com.example.data.Question
import com.example.data.StudyTrack
import com.example.data.Subject
import com.example.data.UiState
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.MetallicGoldButton
import com.example.ui.components.RoyalGoldCard
import com.example.ui.components.RoyalPageHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TrackBadge
import com.example.ui.components.WhiteContentCard
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import com.example.ui.theme.DarkGlassCard
import com.example.ui.theme.DarkGlassElevated
import com.example.ui.theme.DarkInputBg
import com.example.ui.theme.DarkPurpleBorder
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LightLavenderBackgroundBrush
import com.example.ui.theme.OnGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleInk
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.SlateMuted

@Composable
fun AdminScreen(
    subjectsState: UiState<List<Subject>>,
    examsState: UiState<List<Exam>>,
    questionsState: UiState<List<Question>>,
    isBusy: Boolean,
    onSeedCurriculum: () -> Unit,
    onSyncFullCurriculum: () -> Unit = {},
    onOpenOwnerAiRoom: () -> Unit = {},
    onCreateSubject: (String, StudyTrack, String, String) -> Unit,
    onToggleSubject: (Subject) -> Unit,
    onDeleteSubject: (String) -> Unit,
    onCreateExam: (String, String, Subject, Long, DifficultyLevel, String) -> Unit,
    onToggleExam: (Exam) -> Unit,
    onDeleteExam: (Exam) -> Unit,
    onCreateQuestion: (Subject, String, String, List<String>, Int, String, DifficultyLevel, String) -> Unit,
    onToggleQuestion: (Question) -> Unit,
    onDeleteQuestion: (String) -> Unit,
) {
    val subjects = (subjectsState as? UiState.Success)?.data.orEmpty()
    val exams = (examsState as? UiState.Success)?.data.orEmpty()
    val questions = (questionsState as? UiState.Success)?.data.orEmpty()

    var section by remember { mutableIntStateOf(0) } // 0=subjects, 1=exams, 2=questions
    var showAddSubject by remember { mutableStateOf(false) }
    var showAddExam by remember { mutableStateOf(false) }
    var showAddQuestion by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightLavenderBackgroundBrush),
    ) {
        RoyalPageHeader(
            title = "لوحة الإدارة",
            subtitle = "إدارة المواد والاختبارات وبنك الأسئلة",
            trailing = {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(RoyalPurpleDeep)
                        .border(1.4.dp, GoldPrimary, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = GoldHighlight,
                        modifier = Modifier.size(26.dp),
                    )
                }
            },
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Exclusive Owner Smart AI Room Banner (owner/admin only)
            item {
                RoyalGoldCard(
                    onClick = onOpenOwnerAiRoom,
                    shape = RoundedCornerShape(22.dp),
                    borderWidth = 1.6.dp,
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_open_owner_ai_room_button"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(GoldPrimary.copy(alpha = 0.2f))
                                .border(1.2.dp, GoldHighlight, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "غرفة المالك الذكية AI",
                                tint = GoldHighlight,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "غرفة المالك الذكية AI",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = GoldHighlight,
                            )
                            Text(
                                text = "توليد الأسئلة من PDF + مساعد تطوير التطبيق + سجل الاستيراد",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.9f),
                            )
                        }
                    }
                }
            }

            // Full Official Syrian Curriculum Sync (ZERO fake questions)
            item {
                WhiteContentCard(
                    onClick = { if (!isBusy) onSyncFullCurriculum() },
                    shape = RoundedCornerShape(18.dp),
                    glowingPurpleBorder = true,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_sync_full_curriculum_button"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = GoldHighlight,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "مزامنة كامل المنهاج السوري (مواد ووحدات دون أسئلة وهمية)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = PurpleInk,
                            )
                            Text(
                                text = "يضيف جميع المواد والوحدات والدروس الناقصة للتاسع والعلمي والأدبي دون المساس بأي بيانات موجودة.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateMuted,
                            )
                        }
                    }
                }
            }

            // 2×2 Royal Purple & Gold Admin Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AdminGridTile(
                            icon = Icons.Rounded.MenuBook,
                            title = "إدارة المواد",
                            count = "${subjects.size}",
                            selected = section == 0,
                            onClick = { section = 0 },
                            modifier = Modifier.weight(1f),
                        )
                        AdminGridTile(
                            icon = Icons.Rounded.Assignment,
                            title = "إدارة الاختبارات",
                            count = "${exams.size}",
                            selected = section == 1,
                            onClick = { section = 1 },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AdminGridTile(
                            icon = Icons.Rounded.Quiz,
                            title = "بنك الأسئلة",
                            count = "${questions.size}",
                            selected = section == 2,
                            onClick = { section = 2 },
                            modifier = Modifier.weight(1f),
                        )
                        AdminGridTile(
                            icon = Icons.Rounded.AutoAwesome,
                            title = "تهيئة المنهج",
                            count = if (isBusy) "..." else "أساسي",
                            selected = false,
                            onClick = { if (!isBusy) onSeedCurriculum() },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_seed_button"),
                        )
                    }
                }
            }

            // Metallic Gold Primary Action CTA
            item {
                val addLabel = when (section) {
                    0 -> "إضافة مادة دراسية"
                    1 -> "إضافة اختبار جديد"
                    else -> "إضافة سؤال جديد"
                }
                MetallicGoldButton(
                    text = addLabel,
                    icon = Icons.Rounded.Add,
                    enabled = !isBusy && (section == 0 || subjects.isNotEmpty()),
                    onClick = {
                        when (section) {
                            0 -> showAddSubject = true
                            1 -> if (subjects.isNotEmpty()) showAddExam = true
                            else -> if (subjects.isNotEmpty()) showAddQuestion = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "admin_add_button",
                )
            }

            when (section) {
                0 -> items(subjects, key = { it.id }) { s ->
                    AdminListCard(
                        title = s.nameAr,
                        subtitle = "أيقونة: ${s.iconKey}",
                        trackCode = s.track,
                        published = s.published,
                        difficultyCode = null,
                        onTogglePublish = { onToggleSubject(s) },
                        onDelete = { onDeleteSubject(s.id) },
                    )
                }
                1 -> items(exams, key = { it.id }) { e ->
                    AdminListCard(
                        title = e.title,
                        subtitle = "${e.subjectName} • ${e.durationMinutes} د • ${e.yearLabel}",
                        trackCode = e.track,
                        published = e.published,
                        difficultyCode = e.difficulty,
                        onTogglePublish = { onToggleExam(e) },
                        onDelete = { onDeleteExam(e) },
                    )
                }
                else -> items(questions, key = { it.id }) { q ->
                    AdminListCard(
                        title = q.text,
                        subtitle = "${q.subjectName} • ${q.topicTag.ifBlank { "عام" }}",
                        trackCode = q.track,
                        published = q.published,
                        difficultyCode = q.difficulty,
                        onTogglePublish = { onToggleQuestion(q) },
                        onDelete = { onDeleteQuestion(q.id) },
                    )
                }
            }
        }
    }

    if (showAddSubject) {
        AddSubjectDialog(
            onDismiss = { showAddSubject = false },
            onSave = { name, track, iconKey, colorHex ->
                showAddSubject = false
                onCreateSubject(name, track, iconKey, colorHex)
            },
        )
    }

    if (showAddExam && subjects.isNotEmpty()) {
        AddExamDialog(
            subjects = subjects,
            onDismiss = { showAddExam = false },
            onSave = { title, desc, subj, mins, diff, year ->
                showAddExam = false
                onCreateExam(title, desc, subj, mins, diff, year)
            },
        )
    }

    if (showAddQuestion && subjects.isNotEmpty()) {
        AddQuestionDialog(
            subjects = subjects,
            exams = exams,
            onDismiss = { showAddQuestion = false },
            onSave = { subj, examId, text, options, correctIdx, explanation, diff, tag ->
                showAddQuestion = false
                onCreateQuestion(subj, examId, text, options, correctIdx, explanation, diff, tag)
            },
        )
    }
}

@Composable
private fun AdminGridTile(
    icon: ImageVector,
    title: String,
    count: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RoyalGoldCard(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        borderWidth = if (selected) 2.2.dp else 1.dp,
        contentPadding = PaddingValues(vertical = 16.dp, horizontal = 12.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) GoldHighlight else GoldLight,
                modifier = Modifier.size(28.dp),
            )
            Text(
                text = count,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = GoldHighlight,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = PureWhite,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AdminListCard(
    title: String,
    subtitle: String,
    trackCode: String,
    published: Boolean,
    difficultyCode: String?,
    onTogglePublish: () -> Unit,
    onDelete: () -> Unit,
) {
    WhiteContentCard(
        shape = RoundedCornerShape(18.dp),
        glowingPurpleBorder = false,
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = PurpleInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted,
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TrackBadge(trackCode, onLightSurface = true)
                    if (difficultyCode != null) DifficultyBadge(difficultyCode, lightSurface = true)
                    StatusPill(
                        label = if (published) "منشور" else "مسودة",
                        isSuccess = published,
                    )
                }
            }
            IconButton(onClick = onTogglePublish) {
                Icon(
                    imageVector = if (published) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                    contentDescription = if (published) "إخفاء" else "نشر",
                    tint = GoldHighlight,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "حذف",
                    tint = ErrorCrimson,
                )
            }
        }
    }
}

@Composable
private fun adminDarkFieldColors() = OutlinedTextFieldDefaults.colors(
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
private fun adminDarkChipColors() = FilterChipDefaults.filterChipColors(
    containerColor = DarkGlassElevated,
    labelColor = PureWhite,
    selectedContainerColor = GoldPrimary,
    selectedLabelColor = OnGold,
)

@Composable
private fun AddSubjectDialog(
    onDismiss: () -> Unit,
    onSave: (String, StudyTrack, String, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var track by remember { mutableStateOf(StudyTrack.BAC_SCI) }
    val icons = listOf("math" to "رياضيات", "physics" to "فيزياء", "chemistry" to "كيمياء", "biology" to "علوم", "arabic" to "عربي", "history" to "تاريخ")
    var iconKey by remember { mutableStateOf("math") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkGlassCard,
        titleContentColor = PureWhite,
        textContentColor = SlateMuted,
        title = { Text("إضافة مادة دراسية", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم المادة (مثال: الجغرافيا)") },
                    singleLine = true,
                    colors = adminDarkFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StudyTrack.entries.forEach { t ->
                        FilterChip(
                            selected = track == t,
                            onClick = { track = t },
                            label = { Text(t.shortLabelAr) },
                            colors = adminDarkChipColors(),
                            modifier = Modifier.height(48.dp),
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    icons.forEach { (key, label) ->
                        FilterChip(
                            selected = iconKey == key,
                            onClick = { iconKey = key },
                            label = { Text(label) },
                            colors = adminDarkChipColors(),
                            modifier = Modifier.height(48.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onSave(name.trim(), track, iconKey, "#470091") },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold),
            ) { Text("حفظ", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء", color = GoldHighlight, fontWeight = FontWeight.Bold) }
        },
    )
}

@Composable
private fun AddExamDialog(
    subjects: List<Subject>,
    onDismiss: () -> Unit,
    onSave: (String, String, Subject, Long, DifficultyLevel, String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var yearLabel by remember { mutableStateOf("دورة 2025") }
    var durationText by remember { mutableStateOf("15") }
    var selectedSubject by remember { mutableStateOf(subjects.first()) }
    var difficulty by remember { mutableStateOf(DifficultyLevel.MEDIUM) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkGlassCard,
        titleContentColor = PureWhite,
        textContentColor = SlateMuted,
        title = { Text("إضافة اختبار مؤقت", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان الاختبار") },
                    singleLine = true,
                    colors = adminDarkFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("وصف مختصر") },
                    colors = adminDarkFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    subjects.forEach { s ->
                        FilterChip(
                            selected = selectedSubject.id == s.id,
                            onClick = { selectedSubject = s },
                            label = { Text("${s.nameAr} (${StudyTrack.fromCode(s.track).shortLabelAr})") },
                            colors = adminDarkChipColors(),
                            modifier = Modifier.height(48.dp),
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it.filter(Char::isDigit).take(3) },
                        label = { Text("المدة (د)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = adminDarkFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = yearLabel,
                        onValueChange = { yearLabel = it },
                        label = { Text("الدورة") },
                        singleLine = true,
                        colors = adminDarkFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DifficultyLevel.entries.forEach { d ->
                        FilterChip(
                            selected = difficulty == d,
                            onClick = { difficulty = d },
                            label = { Text(d.labelAr) },
                            colors = adminDarkChipColors(),
                            modifier = Modifier.height(48.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val mins = (durationText.toLongOrNull() ?: 15L).coerceIn(1L, 240L)
                    onSave(title, desc, selectedSubject, mins, difficulty, yearLabel)
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold),
            ) { Text("إنشاء", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء", color = GoldHighlight, fontWeight = FontWeight.Bold) }
        },
    )
}

@Composable
private fun AddQuestionDialog(
    subjects: List<Subject>,
    exams: List<Exam>,
    onDismiss: () -> Unit,
    onSave: (Subject, String, String, List<String>, Int, String, DifficultyLevel, String) -> Unit,
) {
    var selectedSubject by remember { mutableStateOf(subjects.first()) }
    var selectedExamId by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }
    var opt0 by remember { mutableStateOf("") }
    var opt1 by remember { mutableStateOf("") }
    var opt2 by remember { mutableStateOf("") }
    var opt3 by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var explanation by remember { mutableStateOf("") }
    var topicTag by remember { mutableStateOf("") }
    var difficulty by remember { mutableStateOf(DifficultyLevel.MEDIUM) }

    val subjectExams = exams.filter { it.subjectId == selectedSubject.id }
    val validOptions = listOf(opt0, opt1, opt2, opt3).map { it.trim() }.filter { it.isNotEmpty() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkGlassCard,
        titleContentColor = PureWhite,
        textContentColor = SlateMuted,
        title = { Text("إضافة سؤال جديد", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    subjects.forEach { s ->
                        FilterChip(
                            selected = selectedSubject.id == s.id,
                            onClick = {
                                selectedSubject = s
                                selectedExamId = ""
                            },
                            label = { Text("${s.nameAr} (${StudyTrack.fromCode(s.track).shortLabelAr})") },
                            colors = adminDarkChipColors(),
                            modifier = Modifier.height(48.dp),
                        )
                    }
                }
                if (subjectExams.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        FilterChip(
                            selected = selectedExamId.isEmpty(),
                            onClick = { selectedExamId = "" },
                            label = { Text("بنك عام") },
                            colors = adminDarkChipColors(),
                            modifier = Modifier.height(48.dp),
                        )
                        subjectExams.forEach { ex ->
                            FilterChip(
                                selected = selectedExamId == ex.id,
                                onClick = { selectedExamId = ex.id },
                                label = { Text(ex.title.take(18)) },
                                colors = adminDarkChipColors(),
                                modifier = Modifier.height(48.dp),
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("نص السؤال") },
                    colors = adminDarkFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(value = opt0, onValueChange = { opt0 = it }, label = { Text("الخيار 1") }, singleLine = true, colors = adminDarkFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = opt1, onValueChange = { opt1 = it }, label = { Text("الخيار 2") }, singleLine = true, colors = adminDarkFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = opt2, onValueChange = { opt2 = it }, label = { Text("الخيار 3") }, singleLine = true, colors = adminDarkFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = opt3, onValueChange = { opt3 = it }, label = { Text("الخيار 4") }, singleLine = true, colors = adminDarkFieldColors(), modifier = Modifier.fillMaxWidth())
                Text("اختر رقم الإجابة الصحيحة:", style = MaterialTheme.typography.labelMedium, color = PureWhite)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    validOptions.indices.forEach { idx ->
                        FilterChip(
                            selected = correctIdx == idx,
                            onClick = { correctIdx = idx },
                            label = { Text("${idx + 1}") },
                            colors = adminDarkChipColors(),
                            modifier = Modifier.height(48.dp),
                        )
                    }
                }
                OutlinedTextField(
                    value = explanation,
                    onValueChange = { explanation = it },
                    label = { Text("الشرح والتفسير") },
                    colors = adminDarkFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = topicTag,
                    onValueChange = { topicTag = it },
                    label = { Text("الوحدة / الموضوع") },
                    singleLine = true,
                    colors = adminDarkFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DifficultyLevel.entries.forEach { d ->
                        FilterChip(
                            selected = difficulty == d,
                            onClick = { difficulty = d },
                            label = { Text(d.labelAr) },
                            colors = adminDarkChipColors(),
                            modifier = Modifier.height(48.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        selectedSubject,
                        selectedExamId,
                        text,
                        validOptions,
                        correctIdx.coerceIn(0, validOptions.lastIndex),
                        explanation,
                        difficulty,
                        topicTag,
                    )
                },
                enabled = text.isNotBlank() && validOptions.size >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold),
            ) { Text("حفظ السؤال", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء", color = GoldHighlight, fontWeight = FontWeight.Bold) }
        },
    )
}
