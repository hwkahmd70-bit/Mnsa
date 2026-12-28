package com.example.ui

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminLog
import com.example.data.AiChatMessage
import com.example.data.AiQuestionDraft
import com.example.data.AiService
import com.example.data.AiStreamState
import com.example.data.AppSettings
import com.example.data.CurriculumAndAiRepository
import com.example.data.OwnerStatsSummary
import com.example.data.PdfBatchRenderer
import com.example.data.PdfImportJob
import com.example.data.Question
import com.example.data.QuestionType
import com.example.data.StudyTrack
import com.example.data.Subject
import com.example.data.UiState
import com.example.data.friendlyErrorMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class PdfPublishMode(val labelAr: String) {
    REVIEW_BEFORE_PUBLISH("مراجعة ثم اعتماد"),
    AUTO_ADD_AFTER_QUALITY_CHECK("إضافة تلقائية بعد فحص الجودة"),
}

data class SelectedPdfState(
    val uri: Uri? = null,
    val fileName: String = "",
    val totalPages: Int = 0,
    val startPage: Int = 1,
    val endPage: Int = 2,
    val activeJobId: String = "",
)

/**
 * Isolated ViewModel powering the Owner Smart AI Room (owner/admin ONLY).
 * Handles PDF batch extraction -> review drafts OR quality-checked auto-publish,
 * Owner stats/logs/settings, plus the honest Owner App Dev Assistant.
 */
class OwnerAiViewModel(
    private val aiRepo: CurriculumAndAiRepository,
    private val ownerUserId: String,
) : ViewModel() {

    val pdfJobsState: StateFlow<UiState<List<PdfImportJob>>> = aiRepo.observePdfImportJobs(ownerUserId)
        .map<List<PdfImportJob>, UiState<List<PdfImportJob>>> { UiState.Success(it) }
        .catch { e ->
            if (e is CancellationException) throw e
            Log.w(TAG, "pdf_imports observe failed", e)
            emit(UiState.Error(friendlyErrorMessage(e)))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val draftsState: StateFlow<UiState<List<AiQuestionDraft>>> = aiRepo.observeAiDrafts(ownerUserId)
        .map<List<AiQuestionDraft>, UiState<List<AiQuestionDraft>>> { UiState.Success(it) }
        .catch { e ->
            if (e is CancellationException) throw e
            Log.w(TAG, "ai_drafts observe failed", e)
            emit(UiState.Error(friendlyErrorMessage(e)))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    // In-session editable drafts merged with Firestore drafts so owner can review even before saving
    private val _sessionDrafts = MutableStateFlow<List<AiQuestionDraft>>(emptyList())
    val sessionDrafts: StateFlow<List<AiQuestionDraft>> = _sessionDrafts.asStateFlow()

    private val _selectedPdf = MutableStateFlow(SelectedPdfState())
    val selectedPdf: StateFlow<SelectedPdfState> = _selectedPdf.asStateFlow()

    private val _extractionState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val extractionState: StateFlow<AiStreamState> = _extractionState.asStateFlow()

    private val _lastDetectionNote = MutableStateFlow<String?>(null)
    val lastDetectionNote: StateFlow<String?> = _lastDetectionNote.asStateFlow()

    private val _feedback = MutableStateFlow<String?>(null)
    val feedback: StateFlow<String?> = _feedback.asStateFlow()

    private val _isPublishing = MutableStateFlow(false)
    val isPublishing: StateFlow<Boolean> = _isPublishing.asStateFlow()

    private val _publishMode = MutableStateFlow(PdfPublishMode.REVIEW_BEFORE_PUBLISH)
    val publishMode: StateFlow<PdfPublishMode> = _publishMode.asStateFlow()

    val appSettingsState: StateFlow<AppSettings> = aiRepo.observeAppSettings(ownerUserId)
        .catch { e ->
            if (e is CancellationException) throw e
            emit(AppSettings())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppSettings())

    val adminLogsState: StateFlow<UiState<List<AdminLog>>> = aiRepo.observeAdminLogs(ownerUserId)
        .map<List<AdminLog>, UiState<List<AdminLog>>> { UiState.Success(it) }
        .catch { e ->
            if (e is CancellationException) throw e
            emit(UiState.Error(friendlyErrorMessage(e)))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _ownerStatsState = MutableStateFlow<UiState<OwnerStatsSummary>>(UiState.Loading)
    val ownerStatsState: StateFlow<UiState<OwnerStatsSummary>> = _ownerStatsState.asStateFlow()

    // Separate Owner Admin AI Assistant history (management, curriculum, exams, strategy)
    private val _adminChatMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val adminChatMessages: StateFlow<List<AiChatMessage>> = _adminChatMessages.asStateFlow()

    private val _adminStreamState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val adminStreamState: StateFlow<AiStreamState> = _adminStreamState.asStateFlow()

    // Separate Owner App Dev Assistant history (in-memory for honest session planning)
    private val _devChatMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val devChatMessages: StateFlow<List<AiChatMessage>> = _devChatMessages.asStateFlow()

    private val _devStreamState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val devStreamState: StateFlow<AiStreamState> = _devStreamState.asStateFlow()

    init {
        refreshOwnerStats()
    }

    fun setPublishMode(mode: PdfPublishMode) {
        _publishMode.value = mode
    }

    fun refreshOwnerStats() {
        viewModelScope.launch {
            _ownerStatsState.value = UiState.Loading
            aiRepo.fetchOwnerStats()
                .onSuccess { _ownerStatsState.value = UiState.Success(it) }
                .onFailure { _ownerStatsState.value = UiState.Error(friendlyErrorMessage(it)) }
        }
    }

    fun setShowCorrectAnswers(enabled: Boolean) {
        viewModelScope.launch {
            aiRepo.updateShowCorrectAnswers(enabled)
                .onSuccess {
                    _feedback.value = if (enabled) {
                        "تم تفعيل إظهار الإجابات الصحيحة بعد الاختبار."
                    } else {
                        "تم إخفاء الإجابات الصحيحة بعد الاختبار."
                    }
                }
                .onFailure { _feedback.value = friendlyErrorMessage(it) }
        }
    }

    fun consumeFeedback() {
        _feedback.value = null
    }

    fun inspectSelectedPdf(context: Context, uri: Uri, track: StudyTrack, subject: Subject?) {
        viewModelScope.launch {
            _extractionState.value = AiStreamState.Streaming("جاري فحص ملف PDF وعدد الصفحات...")
            PdfBatchRenderer.inspectPdf(context, uri)
                .onSuccess { meta ->
                    val end = meta.pageCount.coerceAtMost(2)
                    val jobId = "pdf_${UUID.randomUUID().toString().replace("-", "").take(14)}"
                    _selectedPdf.value = SelectedPdfState(
                        uri = uri,
                        fileName = meta.fileName,
                        totalPages = meta.pageCount,
                        startPage = 1,
                        endPage = end,
                        activeJobId = jobId,
                    )
                    _extractionState.value = AiStreamState.Idle
                    _feedback.value = "تم فتح الملف: ${meta.fileName} (${meta.pageCount} صفحة)."

                    aiRepo.upsertPdfImportJob(
                        PdfImportJob(
                            id = jobId,
                            fileName = meta.fileName,
                            track = track.code,
                            subjectId = subject?.id.orEmpty(),
                            subjectName = subject?.nameAr.orEmpty(),
                            totalPages = meta.pageCount.toLong(),
                            lastProcessedPage = 0L,
                            status = "ready",
                        )
                    )
                }
                .onFailure { e ->
                    _extractionState.value = AiStreamState.Error(e.message ?: "تعذر قراءة ملف PDF.")
                }
        }
    }

    fun updatePageRange(startPage: Int, endPage: Int) {
        _selectedPdf.update { current ->
            val max = current.totalPages.coerceAtLeast(1)
            val s = startPage.coerceIn(1, max)
            // Keep max batch at 3 pages to stay well under Gemini inline payload & latency limits
            val e = endPage.coerceIn(s, (s + 2).coerceAtMost(max))
            current.copy(startPage = s, endPage = e)
        }
    }

    fun advanceToNextBatch() {
        _selectedPdf.update { current ->
            if (current.totalPages <= 0) return@update current
            val nextStart = (current.endPage + 1).coerceAtMost(current.totalPages)
            val nextEnd = (nextStart + 1).coerceAtMost(current.totalPages)
            current.copy(startPage = nextStart, endPage = nextEnd)
        }
    }

    fun extractBatch(
        context: Context,
        track: StudyTrack,
        subject: Subject?,
        preferredUnit: String,
        preferredLesson: String,
        requestedTypes: Set<QuestionType>,
        existingQuestions: List<Question>,
    ) {
        val pdf = _selectedPdf.value
        val uri = pdf.uri
        if (uri == null) {
            _extractionState.value = AiStreamState.Error("اختر ملف PDF أولاً من جهازك.")
            return
        }
        viewModelScope.launch {
            _extractionState.value = AiStreamState.Streaming("جاري تجهيز الصفحات ${pdf.startPage}–${pdf.endPage}...")
            val renderResult = PdfBatchRenderer.renderPageRange(
                context = context,
                uri = uri,
                startPageOneIndexed = pdf.startPage,
                endPageOneIndexed = pdf.endPage,
            )
            val pages = renderResult.getOrElse { err ->
                _extractionState.value = AiStreamState.Error(err.message ?: "تعذر عرض صفحات PDF.")
                return@launch
            }
            try {
                val existingTexts = existingQuestions
                    .filter { subject == null || it.subjectId == subject.id }
                    .map { it.text } + _sessionDrafts.value.map { it.text }

                val extraction = AiService.extractQuestionsFromPdfPages(
                    pages = pages,
                    jobId = pdf.activeJobId.ifBlank { "pdf_local" },
                    sourcePdfName = pdf.fileName,
                    selectedTrack = track,
                    selectedSubject = subject,
                    preferredUnitTitle = preferredUnit,
                    preferredLessonTitle = preferredLesson,
                    requestedTypes = requestedTypes,
                    existingQuestionTexts = existingTexts,
                    onProgressText = { statusText ->
                        _extractionState.value = AiStreamState.Streaming(statusText)
                    },
                )

                extraction
                    .onSuccess { res ->
                        // Persist drafts first as owner-only records
                        aiRepo.saveAiDrafts(res.drafts)
                        val mode = _publishMode.value
                        if (mode == PdfPublishMode.AUTO_ADD_AFTER_QUALITY_CHECK && subject != null) {
                            val passing = res.drafts.filter { passesAutoQualityCheck(it, subject) }
                            val flagged = res.drafts.filterNot { passesAutoQualityCheck(it, subject) }
                            val autoPublished = if (passing.isNotEmpty()) {
                                aiRepo.publishApprovedDrafts(passing, subject).getOrDefault(0)
                            } else 0
                            _sessionDrafts.update { current -> flagged + current }
                            _lastDetectionNote.value = buildString {
                                append("تم التحليل — الصف: ${StudyTrack.fromCode(res.detectedTrackCode).labelAr}")
                                if (res.detectedSubjectName.isNotBlank()) append(" • المادة: ${res.detectedSubjectName}")
                                if (res.detectedUnitTitle.isNotBlank()) append(" • الوحدة: ${res.detectedUnitTitle}")
                                if (res.detectedLessonTitle.isNotBlank()) append(" • الدرس: ${res.detectedLessonTitle}")
                            }
                            _extractionState.value = AiStreamState.Success(
                                "الإضافة التلقائية: نُشر $autoPublished سؤالاً مجتازاً لفحص الجودة" +
                                    if (flagged.isNotEmpty()) " وبقيت ${flagged.size} مسودة للمراجعة اليدوية." else "."
                            )
                            if (autoPublished > 0) {
                                aiRepo.logAdminAction(
                                    action = "إضافة تلقائية من PDF",
                                    target = subject.nameAr,
                                    details = "تم نشر $autoPublished سؤالاً من ${pdf.fileName} (ص ${pdf.startPage}-${pdf.endPage})",
                                )
                            }
                        } else {
                            _sessionDrafts.update { current -> res.drafts + current }
                            _lastDetectionNote.value = buildString {
                                append("تم التحليل — الصف المكتشف: ${StudyTrack.fromCode(res.detectedTrackCode).labelAr}")
                                if (res.detectedSubjectName.isNotBlank()) append(" • المادة: ${res.detectedSubjectName}")
                                if (res.detectedUnitTitle.isNotBlank()) append(" • الوحدة: ${res.detectedUnitTitle}")
                                if (res.detectedLessonTitle.isNotBlank()) append(" • الدرس: ${res.detectedLessonTitle}")
                            }
                            val dupCount = res.drafts.count { it.isDuplicate }
                            _extractionState.value = AiStreamState.Success(
                                "تم استخراج ${res.drafts.size} سؤالاً للمراجعة" +
                                    if (dupCount > 0) " (تم تمييز $dupCount سؤالاً مشابهاً لمنع التكرار)." else "."
                            )
                        }
                        if (pdf.activeJobId.isNotBlank()) {
                            aiRepo.upsertPdfImportJob(
                                PdfImportJob(
                                    id = pdf.activeJobId,
                                    fileName = pdf.fileName,
                                    track = track.code,
                                    subjectId = subject?.id.orEmpty(),
                                    subjectName = subject?.nameAr ?: res.detectedSubjectName,
                                    totalPages = pdf.totalPages.toLong(),
                                    lastProcessedPage = pdf.endPage.toLong(),
                                    generatedDraftCount = res.drafts.size.toLong(),
                                    status = if (mode == PdfPublishMode.AUTO_ADD_AFTER_QUALITY_CHECK) "completed" else "review",
                                )
                            )
                        }
                    }
                    .onFailure { err ->
                        _extractionState.value = AiStreamState.Error(err.message ?: "فشل استخراج الأسئلة.")
                        if (pdf.activeJobId.isNotBlank()) {
                            aiRepo.upsertPdfImportJob(
                                PdfImportJob(
                                    id = pdf.activeJobId,
                                    fileName = pdf.fileName,
                                    track = track.code,
                                    subjectId = subject?.id.orEmpty(),
                                    subjectName = subject?.nameAr.orEmpty(),
                                    totalPages = pdf.totalPages.toLong(),
                                    lastProcessedPage = (pdf.startPage - 1).coerceAtLeast(0).toLong(),
                                    status = "error",
                                    lastError = err.message.orEmpty(),
                                )
                            )
                        }
                    }
            } finally {
                pages.forEach { page ->
                    if (!page.bitmap.isRecycled) page.bitmap.recycle()
                }
            }
        }
    }

    fun updateDraft(updated: AiQuestionDraft) {
        _sessionDrafts.update { list -> list.map { if (it.id == updated.id) updated else it } }
    }

    fun toggleDraftApproved(draftId: String) {
        _sessionDrafts.update { list ->
            list.map { if (it.id == draftId) it.copy(approved = !it.approved) else it }
        }
    }

    fun removeDraft(draftId: String) {
        _sessionDrafts.update { list -> list.filterNot { it.id == draftId } }
        viewModelScope.launch { aiRepo.deleteAiDraft(draftId) }
    }

    fun publishApprovedDrafts(targetSubject: Subject, fallbackDrafts: List<AiQuestionDraft>) {
        if (_isPublishing.value) return
        val combined = (_sessionDrafts.value + fallbackDrafts).distinctBy { it.id }
        val approved = combined.filter { it.approved }
        if (approved.isEmpty()) {
            _feedback.value = "حدد سؤالاً واحداً على الأقل للموافقة قبل النشر."
            return
        }
        _isPublishing.value = true
        viewModelScope.launch {
            aiRepo.publishApprovedDrafts(approved, targetSubject)
                .onSuccess { count ->
                    val publishedIds = approved.map { it.id }.toSet()
                    _sessionDrafts.update { list -> list.filterNot { it.id in publishedIds } }
                    _feedback.value = "تم اعتماد ونشر $count سؤالاً فعلياً ضمن مادة ${targetSubject.nameAr}."
                    aiRepo.logAdminAction(
                        action = "اعتماد ونشر أسئلة PDF",
                        target = targetSubject.nameAr,
                        details = "تم نشر $count سؤالاً بعد المراجعة",
                    )
                }
                .onFailure { err ->
                    _feedback.value = "تعذر النشر: ${friendlyErrorMessage(err)}"
                }
            _isPublishing.value = false
        }
    }

    // --- Owner App Dev Assistant (Honest planning & architecture advisor) ---
    fun sendDevAssistantPrompt(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty() || _devStreamState.value is AiStreamState.Streaming) return
        val userMsg = AiChatMessage(
            id = "dev_u_${System.currentTimeMillis()}",
            role = "user",
            content = clean,
            assistantMode = "owner_dev",
        )
        val historySnapshot = _devChatMessages.value
        _devChatMessages.update { it + userMsg }
        _devStreamState.value = AiStreamState.Loading

        viewModelScope.launch {
            AiService.streamOwnerDevReply(
                history = historySnapshot,
                userMessage = clean,
                onChunk = { partial ->
                    _devStreamState.value = AiStreamState.Streaming(partial)
                },
            ).onSuccess { reply ->
                _devChatMessages.update {
                    it + AiChatMessage(
                        id = "dev_m_${System.currentTimeMillis()}",
                        role = "model",
                        content = reply,
                        assistantMode = "owner_dev",
                    )
                }
                _devStreamState.value = AiStreamState.Idle
            }.onFailure { err ->
                _devStreamState.value = AiStreamState.Error(err.message ?: "تعذر الاتصال بمساعد التطوير.")
            }
        }
    }

    // --- Owner Admin AI Assistant (Independent platform management advisor) ---
    fun sendAdminAssistantPrompt(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty() || _adminStreamState.value is AiStreamState.Streaming) return
        val userMsg = AiChatMessage(
            id = "adm_u_${System.currentTimeMillis()}",
            role = "user",
            content = clean,
            assistantMode = AiService.ROLE_OWNER_ADMIN,
        )
        val historySnapshot = _adminChatMessages.value
        _adminChatMessages.update { it + userMsg }
        _adminStreamState.value = AiStreamState.Loading

        viewModelScope.launch {
            AiService.streamOwnerAdminReply(
                history = historySnapshot,
                userMessage = clean,
                onChunk = { partial ->
                    _adminStreamState.value = AiStreamState.Streaming(partial)
                },
            ).onSuccess { reply ->
                _adminChatMessages.update {
                    it + AiChatMessage(
                        id = "adm_m_${System.currentTimeMillis()}",
                        role = "model",
                        content = reply,
                        assistantMode = AiService.ROLE_OWNER_ADMIN,
                    )
                }
                _adminStreamState.value = AiStreamState.Idle
            }.onFailure { err ->
                _adminStreamState.value = AiStreamState.Error(err.message ?: "تعذر الاتصال بمساعد الإدارة.")
            }
        }
    }

    fun clearAdminChat() {
        _adminChatMessages.value = emptyList()
        _adminStreamState.value = AiStreamState.Idle
    }

    fun clearDevChat() {
        _devChatMessages.value = emptyList()
        _devStreamState.value = AiStreamState.Idle
    }

    companion object {
        private const val TAG = "OwnerAiVM"

        /**
         * Strict quality gate for automatic PDF publishing:
         * - Non-empty question text (>= 8 chars)
         * - Not flagged as duplicate
         * - Subject & track match targetSubject
         * - Objective questions (MCQ / TRUE_FALSE) have valid options (>= 2) and in-range correctIndex
         * - Open-ended questions have a non-empty modelAnswer or explanation
         */
        fun passesAutoQualityCheck(draft: AiQuestionDraft, targetSubject: Subject): Boolean {
            if (draft.text.trim().length < 8) return false
            if (draft.isDuplicate) return false
            if (draft.subjectId.isNotBlank() && draft.subjectId != targetSubject.id) return false
            if (draft.track != targetSubject.track) return false
            return when (draft.typeEnum) {
                QuestionType.MCQ, QuestionType.TRUE_FALSE -> {
                    draft.options.size >= 2 &&
                        draft.options.all { it.isNotBlank() } &&
                        draft.correctIndex in 0L..draft.options.lastIndex.toLong()
                }
                else -> draft.modelAnswer.isNotBlank() || draft.explanation.isNotBlank()
            }
        }
    }
}
