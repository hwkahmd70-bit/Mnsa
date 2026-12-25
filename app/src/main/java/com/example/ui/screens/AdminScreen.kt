package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DifficultyLevel
import com.example.data.Exam
import com.example.data.Question
import com.example.data.StudyTrack
import com.example.data.Subject
import com.example.data.UiState
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.TrackBadge

@Composable
fun AdminScreen(
    subjectsState: UiState<List<Subject>>,
    examsState: UiState<List<Exam>>,
    questionsState: UiState<List<Question>>,
    isBusy: Boolean,
    onSeedCurriculum: () -> Unit,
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

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AdminPanelSettings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp),
                )
                Column {
                    Text(
                        text = "لوحة الإدارة",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "إدارة المواد والاختبارات المؤقتة وبنك الأسئلة مباشرة في Firestore",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Admin Summary Counts
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AdminMetricCard("المواد", "${subjects.size}", Modifier.weight(1f))
                AdminMetricCard("الاختبارات", "${exams.size}", Modifier.weight(1f))
                AdminMetricCard("الأسئلة", "${questions.size}", Modifier.weight(1f))
            }
        }

        // One-tap Seed Button
        item {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "تهيئة المنهج السوري الرسمي",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "يضيف مواد واختبارات وأسئلة نموذجية للتاسع والعلمي والأدبي إلى قاعدة البيانات السحابية.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onSeedCurriculum,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("admin_seed_button"),
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                            )
                            Spacer(Modifier.width(8.dp))
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(stringResource(R.string.seed_curriculum_btn))
                    }
                }
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = section == 0,
                    onClick = { section = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 3),
                ) { Text("المواد") }
                SegmentedButton(
                    selected = section == 1,
                    onClick = { section = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 3),
                ) { Text("الاختبارات") }
                SegmentedButton(
                    selected = section == 2,
                    onClick = { section = 2 },
                    shape = SegmentedButtonDefaults.itemShape(2, 3),
                ) { Text("الأسئلة") }
            }
        }

        item {
            OutlinedButton(
                onClick = {
                    when (section) {
                        0 -> showAddSubject = true
                        1 -> showAddExam = true
                        else -> showAddQuestion = true
                    }
                },
                enabled = section == 0 || subjects.isNotEmpty(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_add_button"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(
                    when (section) {
                        0 -> "إضافة مادة جديدة"
                        1 -> "إضافة اختبار مؤقت جديد"
                        else -> "إضافة سؤال جديد"
                    }
                )
            }
        }

        when (section) {
            0 -> items(subjects, key = { it.id }) { s ->
                AdminListCard(
                    title = s.nameAr,
                    subtitle = "${s.examCount} اختبار • ${s.questionCount} سؤال",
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
                    subtitle = "${e.subjectName} • ${e.durationMinutes} د • ${e.questionCount} سؤال",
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
private fun AdminMetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TrackBadge(trackCode)
                    if (difficultyCode != null) DifficultyBadge(difficultyCode)
                    Surface(
                        color = if (published) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = if (published) "منشور" else "مسودة",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (published) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
            IconButton(onClick = onTogglePublish) {
                Icon(
                    imageVector = if (published) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                    contentDescription = if (published) "إخفاء" else "نشر",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "حذف",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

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
        title = { Text("إضافة مادة دراسية") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم المادة (مثال: الجغرافيا)") },
                    singleLine = true,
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
                            modifier = Modifier.height(48.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onSave(name.trim(), track, iconKey, "#0F5C4D") },
                enabled = name.isNotBlank(),
            ) { Text("حفظ") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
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
        title = { Text("إضافة اختبار مؤقت") },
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
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("وصف مختصر") },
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
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = yearLabel,
                        onValueChange = { yearLabel = it },
                        label = { Text("الدورة") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DifficultyLevel.entries.forEach { d ->
                        FilterChip(
                            selected = difficulty == d,
                            onClick = { difficulty = d },
                            label = { Text(d.labelAr) },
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
            ) { Text("إنشاء") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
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
        title = { Text("إضافة سؤال جديد") },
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
                            modifier = Modifier.height(48.dp),
                        )
                        subjectExams.forEach { ex ->
                            FilterChip(
                                selected = selectedExamId == ex.id,
                                onClick = { selectedExamId = ex.id },
                                label = { Text(ex.title.take(18)) },
                                modifier = Modifier.height(48.dp),
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("نص السؤال") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(value = opt0, onValueChange = { opt0 = it }, label = { Text("الخيار 1") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = opt1, onValueChange = { opt1 = it }, label = { Text("الخيار 2") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = opt2, onValueChange = { opt2 = it }, label = { Text("الخيار 3") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = opt3, onValueChange = { opt3 = it }, label = { Text("الخيار 4") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("اختر رقم الإجابة الصحيحة:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    validOptions.indices.forEach { idx ->
                        FilterChip(
                            selected = correctIdx == idx,
                            onClick = { correctIdx = idx },
                            label = { Text("${idx + 1}") },
                            modifier = Modifier.height(48.dp),
                        )
                    }
                }
                OutlinedTextField(
                    value = explanation,
                    onValueChange = { explanation = it },
                    label = { Text("الشرح والتفسير") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = topicTag,
                    onValueChange = { topicTag = it },
                    label = { Text("الوحدة / الموضوع") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DifficultyLevel.entries.forEach { d ->
                        FilterChip(
                            selected = difficulty == d,
                            onClick = { difficulty = d },
                            label = { Text(d.labelAr) },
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
            ) { Text("حفظ السؤال") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        },
    )
}
