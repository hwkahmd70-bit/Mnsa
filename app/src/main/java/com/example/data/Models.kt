package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val ADMIN_EMAIL = "hwkahmd70@gmail.com"

enum class EntryPortal {
    STUDENT,
    OWNER,
}

sealed interface AdminAccessState {
    data object Checking : AdminAccessState
    data class Authorized(val source: String) : AdminAccessState
    data class Denied(val reasonAr: String) : AdminAccessState
}

/**
 * Pure server-backed authorization evaluator.
 * - Grants owner access ONLY when Firestore `/admins/{uid}` exists OR `email_verified == true`
 *   matches the designated owner email.
 * - Never trusts unverified emails, client-stored flags, or hardcoded passwords/secret codes.
 */
object AdminAccessPolicy {
    fun evaluate(
        email: String?,
        isEmailVerified: Boolean,
        hasServerAdminDoc: Boolean,
    ): AdminAccessState = when {
        hasServerAdminDoc -> AdminAccessState.Authorized("firestore_admin_registry")
        isEmailVerified && email.equals(ADMIN_EMAIL, ignoreCase = true) ->
            AdminAccessState.Authorized("verified_owner_email")
        email.equals(ADMIN_EMAIL, ignoreCase = true) && !isEmailVerified ->
            AdminAccessState.Denied(
                "تم التعرف على بريد المالك لكنه غير موثّق بعد في Firebase Authentication. " +
                    "وثّق البريد أو أضف مستند الصلاحية في admins/{UID} من لوحة Firebase Console."
            )
        else ->
            AdminAccessState.Denied(
                "هذا الحساب مسجّل كحساب طالب ولا يملك صلاحية الوصول إلى غرفة المالك والإدارة."
            )
    }
}

enum class StudyTrack(val code: String, val labelAr: String, val shortLabelAr: String) {
    GRADE_9("grade_9", "الصف التاسع الأساسي", "التاسع"),
    BAC_SCI("bac_sci", "البكالوريا العلمي", "العلمي"),
    BAC_LIT("bac_lit", "البكالوريا الأدبي", "الأدبي");

    companion object {
        fun fromCode(code: String?): StudyTrack =
            entries.firstOrNull { it.code == code } ?: BAC_SCI
    }
}

enum class DifficultyLevel(val code: String, val labelAr: String) {
    EASY("easy", "سهل"),
    MEDIUM("medium", "متوسط"),
    HARD("hard", "متقدم");

    companion object {
        fun fromCode(code: String?): DifficultyLevel =
            entries.firstOrNull { it.code == code } ?: MEDIUM
    }
}

enum class QuestionType(val code: String, val labelAr: String) {
    MCQ("mcq", "اختيار من متعدد"),
    TRUE_FALSE("true_false", "صح أو خطأ"),
    EXPLAIN("explain", "علّل / فسّر"),
    DEFINE("define", "تعاريف ومصطلحات"),
    FILL_BLANK("fill_blank", "أكمل الفراغات"),
    COMPARE("compare", "مقارنة"),
    COMPREHENSION("comprehension", "فهم وتحليل نص"),
    PROBLEM("problem", "مسألة / تطبيق"),
    DIAGRAM_TABLE("diagram_table", "جدول / مخطط"),
    INTERPRET("interpret", "تفسير وتحليل"),
    LIST_ITEMS("list_items", "تعداد وعناصر"),
    SYNTHESIS("synthesis", "سؤال شامل / تركيبي");

    companion object {
        fun fromCode(code: String?): QuestionType =
            entries.firstOrNull { it.code == code } ?: MCQ
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val selectedTrack: String = StudyTrack.BAC_SCI.code,
    val totalExamsTaken: Long = 0L,
    val totalCorrect: Long = 0L,
    val totalAnswered: Long = 0L,
    val bestScorePercent: Long = 0L,
    val streakDays: Long = 0L,
    @ServerTimestamp val lastExamAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val trackEnum: StudyTrack
        get() = StudyTrack.fromCode(selectedTrack)

    val accuracyPercent: Int
        get() = if (totalAnswered > 0L) ((totalCorrect * 100L) / totalAnswered).toInt().coerceIn(0, 100) else 0
}

@Keep
@IgnoreExtraProperties
data class Subject(
    @DocumentId val id: String = "",
    val nameAr: String = "",
    val track: String = StudyTrack.BAC_SCI.code,
    val iconKey: String = "book",
    val colorHex: String = "#4B0099",
    val questionCount: Long = 0L,
    val examCount: Long = 0L,
    val orderIndex: Long = 0L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CurriculumUnit(
    @DocumentId val id: String = "",
    val subjectId: String = "",
    val subjectName: String = "",
    val track: String = StudyTrack.BAC_SCI.code,
    val title: String = "",
    val orderIndex: Long = 0L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CurriculumLesson(
    @DocumentId val id: String = "",
    val unitId: String = "",
    val unitTitle: String = "",
    val subjectId: String = "",
    val subjectName: String = "",
    val track: String = StudyTrack.BAC_SCI.code,
    val title: String = "",
    val orderIndex: Long = 0L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Exam(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val track: String = StudyTrack.BAC_SCI.code,
    val subjectId: String = "",
    val subjectName: String = "",
    val durationMinutes: Long = 20L,
    val questionCount: Long = 0L,
    val difficulty: String = DifficultyLevel.MEDIUM.code,
    val yearLabel: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Question(
    @DocumentId val id: String = "",
    val track: String = StudyTrack.BAC_SCI.code,
    val subjectId: String = "",
    val subjectName: String = "",
    val examId: String = "",
    val text: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val explanation: String = "",
    val difficulty: String = DifficultyLevel.MEDIUM.code,
    val topicTag: String = "",
    val unitId: String = "",
    val unitTitle: String = "",
    val lessonId: String = "",
    val lessonTitle: String = "",
    val questionType: String = QuestionType.MCQ.code,
    val modelAnswer: String = "",
    val pageNumber: Long = 0L,
    val sourcePdfName: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val typeEnum: QuestionType
        get() = QuestionType.fromCode(questionType)
}

@Keep
@IgnoreExtraProperties
data class ExamAttempt(
    @DocumentId val id: String = "",
    val examId: String = "",
    val examTitle: String = "",
    val subjectId: String = "",
    val subjectName: String = "",
    val track: String = StudyTrack.BAC_SCI.code,
    val score: Long = 0L,
    val totalQuestions: Long = 0L,
    val scorePercent: Long = 0L,
    val durationSeconds: Long = 0L,
    val mode: String = "timed",
    val wrongQuestionIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Bookmark(
    @DocumentId val id: String = "",
    val questionId: String = "",
    val subjectId: String = "",
    val subjectName: String = "",
    val track: String = StudyTrack.BAC_SCI.code,
    val questionText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PdfImportJob(
    @DocumentId val id: String = "",
    val fileName: String = "",
    val track: String = StudyTrack.BAC_SCI.code,
    val subjectId: String = "",
    val subjectName: String = "",
    val totalPages: Long = 0L,
    val lastProcessedPage: Long = 0L,
    val generatedDraftCount: Long = 0L,
    val publishedCount: Long = 0L,
    val status: String = "ready", // ready, processing, review, completed, error
    val lastError: String = "",
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AiQuestionDraft(
    @DocumentId val id: String = "",
    val jobId: String = "",
    val track: String = StudyTrack.BAC_SCI.code,
    val subjectId: String = "",
    val subjectName: String = "",
    val unitTitle: String = "",
    val lessonTitle: String = "",
    val questionType: String = QuestionType.MCQ.code,
    val text: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val modelAnswer: String = "",
    val explanation: String = "",
    val difficulty: String = DifficultyLevel.MEDIUM.code,
    val pageNumber: Long = 1L,
    val sourcePdfName: String = "",
    val isDuplicate: Boolean = false,
    val duplicateReason: String = "",
    val approved: Boolean = true,
    val published: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val typeEnum: QuestionType
        get() = QuestionType.fromCode(questionType)
}

@Keep
@IgnoreExtraProperties
data class AiChatMessage(
    @DocumentId val id: String = "",
    val role: String = "user", // user, model
    val content: String = "",
    val track: String = StudyTrack.BAC_SCI.code,
    val subjectName: String = "",
    val assistantMode: String = "student_tutor", // student_tutor, owner_dev
    @ServerTimestamp val createdAt: Timestamp? = null,
)

sealed interface AiStreamState {
    data object Idle : AiStreamState
    data object Loading : AiStreamState
    data class Streaming(val text: String) : AiStreamState
    data class Success(val text: String) : AiStreamState
    data class Error(val message: String) : AiStreamState
}

@Keep
@IgnoreExtraProperties
data class AppSettings(
    @DocumentId val id: String = "global",
    val showCorrectAnswersAfterExam: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AdminLog(
    @DocumentId val id: String = "",
    val action: String = "",
    val target: String = "",
    val details: String = "",
    val actorUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

data class OwnerStatsSummary(
    val totalUsers: Int = 0,
    val activeStudents: Int = 0,
    val totalExamsTaken: Int = 0,
    val totalQuestions: Int = 0,
    val totalSubjects: Int = 0,
    val totalExams: Int = 0,
    val usersByTrack: Map<String, Int> = emptyMap(),
    val questionsBySubject: List<Pair<String, Int>> = emptyList(),
    val students: List<UserProfile> = emptyList(),
)

data class ExamResultSummary(
    val examTitle: String,
    val subjectName: String,
    val track: StudyTrack,
    val score: Int,
    val totalQuestions: Int,
    val scorePercent: Int,
    val durationSeconds: Int,
    val questions: List<Question>,
    val selectedAnswers: Map<String, Int>,
    val showCorrectAnswers: Boolean = true,
)
