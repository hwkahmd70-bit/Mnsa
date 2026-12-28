package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumLesson
import com.example.data.CurriculumUnit
import com.example.data.Exam
import com.example.data.Question
import com.example.data.StudyTrack
import com.example.data.Subject
import com.example.data.SyrianCurriculumCatalog
import com.example.ui.theme.DarkGlassCard
import com.example.ui.theme.DarkGlassElevated
import com.example.ui.theme.DarkPurpleBorder
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LightLavenderBackgroundBrush
import com.example.ui.theme.OnGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleInk
import com.example.ui.theme.RoyalPurpleDark
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.RoyalPurplePrimary
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftTextOnNavy

/**
 * Full Subject → Units → Lessons → Question Bank → Exams drill-down screen.
 * Shows honest empty notice «لم تتم إضافة الأسئلة بعد» whenever a subject or lesson has 0 real questions.
 */
@Composable
fun SubjectDetailScreen(
    subject: Subject,
    units: List<CurriculumUnit>,
    lessons: List<CurriculumLesson>,
    exams: List<Exam>,
    questions: List<Question>,
    onBack: () -> Unit,
    onOpenExams: () -> Unit,
    onOpenBank: () -> Unit,
    onStartPractice: () -> Unit,
    onStartExam: (Exam) -> Unit,
    onAskAiTutor: (prompt: String) -> Unit,
) {
    BackHandler { onBack() }

    val subjectQuestions = remember(questions, subject.id) {
        questions.filter { it.subjectId == subject.id && it.published }
    }
    val subjectExams = remember(exams, subject.id) {
        exams.filter { it.subjectId == subject.id && it.published }
    }

    // Use Firestore units/lessons when available, falling back to structural catalog taxonomy (ZERO fake questions!)
    val displayUnits = remember(units, lessons, subject.id) {
        val remoteUnits = units.filter { it.subjectId == subject.id }
        if (remoteUnits.isNotEmpty()) {
            remoteUnits.map { u ->
                Triple(
                    u.id,
                    u.title,
                    lessons.filter { it.unitId == u.id }.map { it.title },
                )
            }
        } else {
            val catalog = SyrianCurriculumCatalog.allSubjects.firstOrNull { it.id == subject.id }
            catalog?.units?.map { Triple(it.id, it.title, it.lessons) }.orEmpty()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightLavenderBackgroundBrush),
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(RoyalPurpleDeep, RoyalPurpleDark, RoyalPurplePrimary)))
                .padding(horizontal = 12.dp, vertical = 14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("subject_detail_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = GoldHighlight)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = subject.nameAr,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = GoldHighlight,
                        )
                        Text(
                            text = "${StudyTrack.fromCode(subject.track).labelAr} • ${subjectQuestions.size} سؤالاً منشوراً • ${subjectExams.size} اختباراً",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftTextOnNavy,
                        )
                    }
                    IconButton(
                        onClick = { onAskAiTutor("أريد شرحاً مبسطاً لمادة ${subject.nameAr} (${StudyTrack.fromCode(subject.track).labelAr})") },
                        modifier = Modifier.testTag("subject_ask_ai_button"),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = "المساعد الذكي", tint = GoldHighlight)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                    Button(
                        onClick = onStartPractice,
                        enabled = subjectQuestions.isNotEmpty(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("subject_start_practice_button"),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("تدريب سريع", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onOpenBank,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GoldBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldHighlight),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("subject_open_bank_button"),
                    ) {
                        Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("بنك الأسئلة", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (subjectQuestions.isEmpty()) {
                item {
                    Surface(
                        color = DarkGlassCard,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth().testTag("empty_subject_questions_notice"),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = GoldHighlight, modifier = Modifier.size(36.dp))
                            Text(
                                text = "لم تتم إضافة الأسئلة بعد",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "تم تنظيم هيكل المادة والوحدات والدروس جاهزاً لاستقبال الأسئلة الرسمية المعتمدة من المالك.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateMuted,
                                textAlign = TextAlign.Center,
                            )
                            OutlinedButton(
                                onClick = { onAskAiTutor("اشرح لي أهم مفاهيم مادة ${subject.nameAr} ل${StudyTrack.fromCode(subject.track).labelAr}") },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, GoldPrimary),
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldHighlight, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("اسأل المساعد الذكي عن المادة", color = GoldHighlight, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (subjectExams.isNotEmpty()) {
                item {
                    Text(
                        text = "الاختبارات المتاحة (${subjectExams.size})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = GoldHighlight,
                    )
                }
                items(subjectExams, key = { it.id }) { exam ->
                    Surface(
                        color = DarkGlassCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(0.9.dp, GoldBorder.copy(alpha = 0.6f)),
                        shadowElevation = 4.dp,
                        onClick = { onStartExam(exam) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(color = DarkGlassElevated, shape = CircleShape, modifier = Modifier.size(40.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Quiz, contentDescription = null, tint = GoldHighlight)
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(exam.title, fontWeight = FontWeight.Bold, color = PureWhite)
                                Text(
                                    text = "${exam.durationMinutes} دقيقة • ${exam.yearLabel.ifBlank { "نموذج تدريبي" }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateMuted,
                                )
                            }
                            Text("ابدأ", color = GoldHighlight, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Text(
                    text = "الوحدات والدروس (${displayUnits.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = GoldHighlight,
                )
            }

            if (displayUnits.isEmpty()) {
                item {
                    Surface(
                        color = DarkGlassCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(0.8.dp, DarkPurpleBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "لم تتم إضافة الوحدات لهذه المادة بعد.",
                            modifier = Modifier.padding(18.dp),
                            color = SlateMuted,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                items(displayUnits, key = { it.first }) { (_, unitTitle, unitLessons) ->
                    val unitQCount = subjectQuestions.count {
                        it.unitTitle.equals(unitTitle, ignoreCase = true) ||
                            it.topicTag.contains(unitTitle.take(8), ignoreCase = true)
                    }
                    Surface(
                        color = DarkGlassCard,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, DarkPurpleBorder),
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = GoldHighlight)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = unitTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PureWhite,
                                    modifier = Modifier.weight(1f),
                                )
                                Surface(color = DarkGlassElevated, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        text = if (unitQCount == 0) "قريباً" else "$unitQCount سؤال",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = GoldHighlight,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            unitLessons.forEach { lessonTitle ->
                                val lessonQCount = subjectQuestions.count {
                                    it.lessonTitle.equals(lessonTitle, ignoreCase = true) ||
                                        it.topicTag.contains(lessonTitle.take(6), ignoreCase = true)
                                }
                                Surface(
                                    color = DarkGlassElevated,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(0.6.dp, DarkPurpleBorder.copy(alpha = 0.6f)),
                                    onClick = {
                                        onAskAiTutor("اشرح لي درس «$lessonTitle» من وحدة «$unitTitle» في مادة ${subject.nameAr}")
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = lessonTitle,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = PureWhite,
                                            )
                                            Text(
                                                text = if (lessonQCount == 0) "لم تتم إضافة الأسئلة بعد • اضغط للشرح الذكي" else "$lessonQCount سؤال • اضغط للشرح الذكي",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SlateMuted,
                                            )
                                        }
                                        Icon(
                                            Icons.Rounded.AutoAwesome,
                                            contentDescription = "شرح بالمساعد الذكي",
                                            tint = GoldHighlight,
                                            modifier = Modifier.size(18.dp),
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
}
