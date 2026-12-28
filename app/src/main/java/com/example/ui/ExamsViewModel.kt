package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppSettings
import com.example.data.Bookmark
import com.example.data.CurriculumAndAiRepository
import com.example.data.CurriculumLesson
import com.example.data.CurriculumUnit
import com.example.data.DifficultyLevel
import com.example.data.Exam
import com.example.data.ExamAttempt
import com.example.data.ExamResultSummary
import com.example.data.ExamsRepository
import com.example.data.Question
import com.example.data.StudyTrack
import com.example.data.Subject
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.friendlyErrorMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    HOME,
    LIBRARY,
    STUDY_ROOMS,
    CHALLENGES,
    SUBJECTS,
    SUBJECT_DETAIL,
    EXAMS,
    BANK,
    STATS,
    PROFILE,
    STUDENT_AI_TUTOR,
    ADMIN,
    OWNER_AI_ROOM,
}

data class ActiveExamSession(
    val examId: String,
    val title: String,
    val subjectId: String,
    val subjectName: String,
    val track: StudyTrack,
    val mode: String,
    val questions: List<Question>,
    val currentIndex: Int = 0,
    val selectedAnswers: Map<String, Int> = emptyMap(),
    val totalSeconds: Int,
    val remainingSeconds: Int,
    val isSubmitting: Boolean = false,
)

class ExamsViewModel(
    private val repository: ExamsRepository,
    val currentUserId: String,
    private val displayName: String,
    private val email: String?,
    private val curriculumRepo: CurriculumAndAiRepository? = null,
    isOwnerSession: Boolean = false,
) : ViewModel() {

    val isAdmin: Boolean = isOwnerSession && repository.isCurrentUserAdmin()

    private fun <T> Flow<T>.toUiStateFlow(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val rootError = fsError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(friendlyErrorMessage(rootError)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading,
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiStateFlow("profile")

    val subjectsState: StateFlow<UiState<List<Subject>>> =
        repository.observeSubjects(currentUserId, isAdmin).toUiStateFlow("subjects")

    val examsState: StateFlow<UiState<List<Exam>>> =
        repository.observeExams(currentUserId, isAdmin).toUiStateFlow("exams")

    val questionsState: StateFlow<UiState<List<Question>>> =
        repository.observeQuestions(currentUserId, isAdmin).toUiStateFlow("questions")

    val attemptsState: StateFlow<UiState<List<ExamAttempt>>> =
        repository.observeAttempts(currentUserId).toUiStateFlow("attempts")

    val bookmarksState: StateFlow<UiState<List<Bookmark>>> =
        repository.observeBookmarks(currentUserId).toUiStateFlow("bookmarks")

    val unitsState: StateFlow<UiState<List<CurriculumUnit>>> =
        (curriculumRepo?.observeUnits(currentUserId, isAdmin) ?: kotlinx.coroutines.flow.flowOf(emptyList()))
            .toUiStateFlow("units")

    val lessonsState: StateFlow<UiState<List<CurriculumLesson>>> =
        (curriculumRepo?.observeLessons(currentUserId, isAdmin) ?: kotlinx.coroutines.flow.flowOf(emptyList()))
            .toUiStateFlow("lessons")

    val appSettingsState: StateFlow<AppSettings> =
        (curriculumRepo?.observeAppSettings(currentUserId) ?: kotlinx.coroutines.flow.flowOf(AppSettings()))
            .catch { e ->
                if (e is CancellationException) throw e
                emit(AppSettings())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AppSettings())

    private val _selectedTrack = MutableStateFlow(StudyTrack.BAC_SCI)
    val selectedTrack: StateFlow<StudyTrack> = _selectedTrack.asStateFlow()

    private val _activeTab = MutableStateFlow(AppTab.HOME)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _selectedExamSubjectId = MutableStateFlow<String?>(null)
    val selectedExamSubjectId: StateFlow<String?> = _selectedExamSubjectId.asStateFlow()

    private val _selectedBankSubjectId = MutableStateFlow<String?>(null)
    val selectedBankSubjectId: StateFlow<String?> = _selectedBankSubjectId.asStateFlow()

    private val _detailSubject = MutableStateFlow<Subject?>(null)
    val detailSubject: StateFlow<Subject?> = _detailSubject.asStateFlow()

    private val _tutorSubjectName = MutableStateFlow<String?>(null)
    val tutorSubjectName: StateFlow<String?> = _tutorSubjectName.asStateFlow()

    private val _tutorInitialPrompt = MutableStateFlow<String?>(null)
    val tutorInitialPrompt: StateFlow<String?> = _tutorInitialPrompt.asStateFlow()

    private val _activeSession = MutableStateFlow<ActiveExamSession?>(null)
    val activeSession: StateFlow<ActiveExamSession?> = _activeSession.asStateFlow()

    private val _examResult = MutableStateFlow<ExamResultSummary?>(null)
    val examResult: StateFlow<ExamResultSummary?> = _examResult.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private var timerJob: Job? = null
    private var syncedTrackFromProfile = false

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserId, displayName, email)
                .onFailure { _feedbackMessage.value = friendlyErrorMessage(it) }
        }
        viewModelScope.launch {
            profileState.collect { state ->
                if (state is UiState.Success && state.data != null && !syncedTrackFromProfile) {
                    syncedTrackFromProfile = true
                    _selectedTrack.value = state.data.trackEnum
                }
            }
        }
    }

    fun consumeFeedback() {
        _feedbackMessage.value = null
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun openExamsForSubject(subjectId: String?) {
        _selectedExamSubjectId.value = subjectId
        _activeTab.value = AppTab.EXAMS
    }

    fun openBankForSubject(subjectId: String?) {
        _selectedBankSubjectId.value = subjectId
        _activeTab.value = AppTab.BANK
    }

    fun filterExamsBySubject(subjectId: String?) {
        _selectedExamSubjectId.value = subjectId
    }

    fun filterBankBySubject(subjectId: String?) {
        _selectedBankSubjectId.value = subjectId
    }

    fun openSubjectDetail(subject: Subject) {
        _detailSubject.value = subject
        _activeTab.value = AppTab.SUBJECT_DETAIL
    }

    fun openStudentAiTutor(subjectName: String? = null, initialPrompt: String? = null) {
        _tutorSubjectName.value = subjectName
        _tutorInitialPrompt.value = initialPrompt
        _activeTab.value = AppTab.STUDENT_AI_TUTOR
    }

    fun openOwnerAiRoom() {
        if (!isAdmin) return
        _activeTab.value = AppTab.OWNER_AI_ROOM
    }

    fun selectTrack(track: StudyTrack) {
        _selectedTrack.value = track
        _selectedExamSubjectId.value = null
        _selectedBankSubjectId.value = null
        viewModelScope.launch {
            repository.updateSelectedTrack(currentUserId, track)
                .onFailure { _feedbackMessage.value = friendlyErrorMessage(it) }
        }
    }

    // --- Timed Exam Runner ---
    fun startExam(exam: Exam, allQuestions: List<Question>) {
        val examQuestions = allQuestions
            .filter { it.examId == exam.id && it.published }
            .ifEmpty {
                allQuestions.filter { it.subjectId == exam.subjectId && it.published }
            }
        if (examQuestions.isEmpty()) {
            _feedbackMessage.value = "لا توجد أسئلة منشورة لهذا الاختبار بعد."
            return
        }
        val seconds = (exam.durationMinutes.coerceIn(1L, 240L) * 60L).toInt()
        _examResult.value = null
        _activeSession.value = ActiveExamSession(
            examId = exam.id,
            title = exam.title,
            subjectId = exam.subjectId,
            subjectName = exam.subjectName,
            track = StudyTrack.fromCode(exam.track),
            mode = "timed",
            questions = examQuestions,
            totalSeconds = seconds,
            remainingSeconds = seconds,
        )
        startTimer()
    }

    fun startQuickPractice(track: StudyTrack, subject: Subject?, allQuestions: List<Question>) {
        val pool = allQuestions.filter {
            it.published &&
                it.track == track.code &&
                (subject == null || it.subjectId == subject.id)
        }.shuffled().take(10)
        if (pool.isEmpty()) {
            _feedbackMessage.value = "لا توجد أسئلة كافية للتدريب في هذا الفرع حالياً."
            return
        }
        val seconds = (pool.size * 90).coerceAtLeast(180)
        _examResult.value = null
        _activeSession.value = ActiveExamSession(
            examId = subject?.id?.let { "practice_$it" } ?: "practice_${track.code}",
            title = subject?.let { "تدريب سريع: ${it.nameAr}" } ?: "تدريب شامل: ${track.shortLabelAr}",
            subjectId = subject?.id ?: "general",
            subjectName = subject?.nameAr ?: "شامل",
            track = track,
            mode = "practice",
            questions = pool,
            totalSeconds = seconds,
            remainingSeconds = seconds,
        )
        startTimer()
    }

    fun startCustomExam(
        track: StudyTrack,
        subject: Subject?,
        unitTitle: String?,
        lessonTitle: String?,
        durationMinutes: Int,
        questionLimit: Int,
        randomize: Boolean,
        allQuestions: List<Question>,
    ) {
        val basePool = allQuestions.filter { q ->
            q.published &&
                q.track == track.code &&
                (subject == null || q.subjectId == subject.id) &&
                (unitTitle.isNullOrBlank() || q.unitTitle.equals(unitTitle, ignoreCase = true) || q.topicTag.contains(unitTitle.take(8), ignoreCase = true)) &&
                (lessonTitle.isNullOrBlank() || q.lessonTitle.equals(lessonTitle, ignoreCase = true) || q.topicTag.contains(lessonTitle.take(6), ignoreCase = true))
        }
        val ordered = if (randomize) basePool.shuffled() else basePool
        val pool = ordered.take(questionLimit.coerceIn(1, 100))
        if (pool.isEmpty()) {
            _feedbackMessage.value = "لا توجد أسئلة منشورة مطابقة للخيارات المحددة بعد."
            return
        }
        val seconds = (durationMinutes.coerceIn(1, 180) * 60)
        val title = buildString {
            when {
                !lessonTitle.isNullOrBlank() -> append("اختبار الدرس: $lessonTitle")
                !unitTitle.isNullOrBlank() -> append("اختبار الوحدة: $unitTitle")
                subject != null -> append(if (randomize) "اختبار عشوائي: ${subject.nameAr}" else "اختبار المادة: ${subject.nameAr}")
                else -> append(if (randomize) "اختبار عشوائي شامل: ${track.shortLabelAr}" else "اختبار شامل: ${track.shortLabelAr}")
            }
        }
        _examResult.value = null
        _activeSession.value = ActiveExamSession(
            examId = "custom_${subject?.id ?: track.code}",
            title = title.take(120),
            subjectId = subject?.id ?: "general",
            subjectName = subject?.nameAr ?: "شامل",
            track = track,
            mode = if (randomize) "practice" else "timed",
            questions = pool,
            totalSeconds = seconds,
            remainingSeconds = seconds,
        )
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _activeSession.value ?: break
                if (current.isSubmitting) break
                if (current.remainingSeconds <= 1) {
                    _activeSession.update { it?.copy(remainingSeconds = 0) }
                    submitActiveExam()
                    break
                } else {
                    _activeSession.update { it?.copy(remainingSeconds = it.remainingSeconds - 1) }
                }
            }
        }
    }

    fun selectAnswer(questionId: String, optionIndex: Int) {
        _activeSession.update { session ->
            session?.copy(
                selectedAnswers = session.selectedAnswers + (questionId to optionIndex)
            )
        }
    }

    fun goToQuestion(index: Int) {
        _activeSession.update { session ->
            if (session == null || session.questions.isEmpty()) session
            else session.copy(currentIndex = index.coerceIn(0, session.questions.lastIndex))
        }
    }

    fun exitExam() {
        timerJob?.cancel()
        _activeSession.value = null
    }

    fun dismissExamResult() {
        _examResult.value = null
    }

    fun submitActiveExam() {
        val session = _activeSession.value ?: return
        if (session.isSubmitting) return
        timerJob?.cancel()
        _activeSession.update { it?.copy(isSubmitting = true) }

        val correctCount = session.questions.count { q ->
            session.selectedAnswers[q.id] == q.correctIndex.toInt()
        }
        val wrongIds = session.questions
            .filter { q -> session.selectedAnswers[q.id] != q.correctIndex.toInt() }
            .map { it.id }
        val total = session.questions.size
        val percent = if (total > 0) ((correctCount * 100) / total).coerceIn(0, 100) else 0
        val elapsed = (session.totalSeconds - session.remainingSeconds).coerceAtLeast(1)

        val currentProfile = (profileState.value as? UiState.Success)?.data

        viewModelScope.launch {
            val result = repository.recordExamAttempt(
                userId = currentUserId,
                examId = session.examId,
                examTitle = session.title,
                subjectId = session.subjectId,
                subjectName = session.subjectName,
                track = session.track,
                score = correctCount,
                totalQuestions = total,
                durationSeconds = elapsed,
                mode = session.mode,
                wrongQuestionIds = wrongIds,
                currentProfile = currentProfile,
            )
            result.onFailure {
                _feedbackMessage.value = "تم حساب نتيجتك محلياً لكن تعذر حفظها: ${friendlyErrorMessage(it)}"
            }
            _activeSession.value = null
            _examResult.value = ExamResultSummary(
                examTitle = session.title,
                subjectName = session.subjectName,
                track = session.track,
                score = correctCount,
                totalQuestions = total,
                scorePercent = percent,
                durationSeconds = elapsed,
                questions = session.questions,
                selectedAnswers = session.selectedAnswers,
                showCorrectAnswers = appSettingsState.value.showCorrectAnswersAfterExam,
            )
        }
    }

    // --- Bookmarks & Attempts ---
    fun toggleBookmark(question: Question, isCurrentlyBookmarked: Boolean) {
        viewModelScope.launch {
            repository.toggleBookmark(currentUserId, question, isCurrentlyBookmarked)
                .onSuccess {
                    _feedbackMessage.value = if (isCurrentlyBookmarked) "تمت إزالة السؤال من المفضلة" else "تم حفظ السؤال في المفضلة"
                }
                .onFailure { _feedbackMessage.value = friendlyErrorMessage(it) }
        }
    }

    fun deleteAttempt(attemptId: String) {
        viewModelScope.launch {
            repository.deleteAttempt(currentUserId, attemptId)
                .onFailure { _feedbackMessage.value = friendlyErrorMessage(it) }
        }
    }

    // --- Admin Actions ---
    fun seedCurriculum() {
        if (!isAdmin || _isBusy.value) return
        _isBusy.value = true
        viewModelScope.launch {
            repository.seedSyrianCurriculum()
                .onSuccess { count ->
                    _feedbackMessage.value = "تمت تهيئة المنهج السوري بنجاح ($count عنصراً)."
                }
                .onFailure { _feedbackMessage.value = friendlyErrorMessage(it) }
            _isBusy.value = false
        }
    }

    fun syncFullCurriculumTaxonomy() {
        val cRepo = curriculumRepo ?: return
        if (!isAdmin || _isBusy.value) return
        _isBusy.value = true
        viewModelScope.launch {
            cRepo.syncFullCurriculumTaxonomy()
                .onSuccess { count ->
                    _feedbackMessage.value = if (count > 0) {
                        "تمت إضافة $count عنصراً جديداً (مواد ووحدات ودروس دون أي أسئلة وهمية)."
                    } else {
                        "جميع مواد ووحدات المنهاج السوري مضافة مسبقاً."
                    }
                    if (count > 0) {
                        cRepo.logAdminAction("مزامنة المنهاج السوري", "مواد ووحدات ودروس", "تمت إضافة $count عنصراً")
                    }
                }
                .onFailure { _feedbackMessage.value = friendlyErrorMessage(it) }
            _isBusy.value = false
        }
    }

    fun createSubject(nameAr: String, track: StudyTrack, iconKey: String, colorHex: String) {
        if (!isAdmin) return
        _isBusy.value = true
        val existingCount = ((subjectsState.value as? UiState.Success)?.data?.size ?: 0).toLong() + 1L
        viewModelScope.launch {
            repository.createSubject(nameAr, track, iconKey, colorHex, existingCount, published = true)
                .onSuccess {
                    _feedbackMessage.value = "تمت إضافة المادة بنجاح."
                    curriculumRepo?.logAdminAction("إضافة مادة", nameAr, track.labelAr)
                }
                .onFailure { _feedbackMessage.value = friendlyErrorMessage(it) }
            _isBusy.value = false
        }
    }

    fun toggleSubjectPublished(subject: Subject) {
        viewModelScope.launch {
            repository.toggleSubjectPublished(subject.id, !subject.published)
                .onFailure { _feedbackMessage.value = friendlyErrorMessage(it) }
        }
    }

    fun deleteSubject(subjectId: String) {
        viewModelScope.launch {
            repository.deleteSubject(subjectId)
                .onSuccess { _feedbackMessage.value = "تم حذف المادة." }
                .onFailure { _feedbackMessage.value = friendlyErrorMessage(it) }
        }
    }

    fun createExam(
        title: String,
        description: String,
        subject: Subject,
        durationMinutes: Long,
        difficulty: DifficultyLevel,
        yearLabel: String,
    ) {
        if (!isAdmin) return
        _isBusy.value = true
        viewModelScope.launch {
            repository.createExam(title, description, subject, durationMinutes, difficulty, yearLabel, published = true)
                .onSuccess { _feedbackMessage.value = "تمت إضافة الاختبار بنجاح." }
                .onFailure { _feedbackMessage.value = friendlyErrorMessage(it) }
            _isBusy.value = false
        }
    }

    fun toggleExamPublished(exam: Exam) {
        viewModelScope.launch {
            repository.toggleExamPublished(exam.id, !exam.published)
                .onFailure { _feedbackMessage.value = friendlyErrorMessage(it) }
        }
    }

    fun deleteExam(exam: Exam) {
        viewModelScope.launch {
            repository.deleteExam(exam)
                .onSuccess { _feedbackMessage.value = "تم حذف الاختبار." }
                .onFailure { _feedbackMessage.value = friendlyErrorMessage(it) }
        }
    }

    fun createQuestion(
        subject: Subject,
        examId: String,
        text: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String,
        difficulty: DifficultyLevel,
        topicTag: String,
    ) {
        if (!isAdmin) return
        _isBusy.value = true
        viewModelScope.launch {
            repository.createQuestion(subject, examId, text, options, correctIndex, explanation, difficulty, topicTag, published = true)
                .onSuccess { _feedbackMessage.value = "تمت إضافة السؤال بنجاح." }
                .onFailure { _feedbackMessage.value = friendlyErrorMessage(it) }
            _isBusy.value = false
        }
    }

    fun toggleQuestionPublished(question: Question) {
        viewModelScope.launch {
            repository.toggleQuestionPublished(question.id, !question.published)
                .onFailure { _feedbackMessage.value = friendlyErrorMessage(it) }
        }
    }

    fun deleteQuestion(questionId: String) {
        viewModelScope.launch {
            repository.deleteQuestion(questionId)
                .onSuccess { _feedbackMessage.value = "تم حذف السؤال." }
                .onFailure { _feedbackMessage.value = friendlyErrorMessage(it) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    private companion object {
        const val TAG = "ExamsVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
