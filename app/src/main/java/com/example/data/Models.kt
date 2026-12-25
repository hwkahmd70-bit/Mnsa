package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val ADMIN_EMAIL = "hwkahmd70@gmail.com"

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
    val colorHex: String = "#0F5C4D",
    val questionCount: Long = 0L,
    val examCount: Long = 0L,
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
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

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
)
