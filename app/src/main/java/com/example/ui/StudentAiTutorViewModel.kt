package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiChatMessage
import com.example.data.AiService
import com.example.data.AiStreamState
import com.example.data.CurriculumAndAiRepository
import com.example.data.StudyTrack
import com.example.data.SyrianCurriculumCatalog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class StudentAiSessionMode {
    STANDALONE,
    AUTHENTICATED_SYNCED,
}

fun interface StudentAiBackend {
    suspend fun streamReply(
        track: StudyTrack,
        subjectName: String?,
        history: List<AiChatMessage>,
        userMessage: String,
        onChunk: (String) -> Unit,
    ): Result<String>
}

interface StudentAiHistoryStore {
    fun observeMessages(userId: String): kotlinx.coroutines.flow.Flow<List<AiChatMessage>>
    suspend fun appendMessage(
        userId: String,
        role: String,
        content: String,
        track: StudyTrack,
        subjectName: String,
    ): Result<Unit>
    suspend fun clearMessages(userId: String): Result<Unit>
}

private class RepositoryStudentAiHistoryStore(
    private val repo: CurriculumAndAiRepository,
) : StudentAiHistoryStore {
    override fun observeMessages(userId: String) = repo.observeStudentAiMessages(userId)

    override suspend fun appendMessage(
        userId: String,
        role: String,
        content: String,
        track: StudyTrack,
        subjectName: String,
    ): Result<Unit> = repo.appendStudentAiMessage(userId, role, content, track, subjectName)

    override suspend fun clearMessages(userId: String): Result<Unit> =
        repo.clearStudentAiMessages(userId)
}

/**
 * Strictly student-only AI Tutor ViewModel.
 * Technically independent from Firebase Authentication and Firestore:
 * - Works fully in STANDALONE mode when userId or repository is absent.
 * - Cloud history persistence is strictly non-blocking and best-effort, so Auth or
 *   Firestore failures can NEVER stall, block, or cancel an AI tutor response.
 * - Has zero access to PDF uploads, drafts, publishing, or admin collections.
 */
class StudentAiTutorViewModel(
    private val historyStore: StudentAiHistoryStore?,
    private val userId: String?,
    initialTrack: StudyTrack = StudyTrack.BAC_SCI,
    initialSubjectName: String? = null,
    private val aiBackend: StudentAiBackend = defaultAiBackend,
) : ViewModel() {

    constructor(
        aiRepo: CurriculumAndAiRepository?,
        userId: String?,
        initialTrack: StudyTrack = StudyTrack.BAC_SCI,
        initialSubjectName: String? = null,
    ) : this(
        historyStore = aiRepo?.let(::RepositoryStudentAiHistoryStore),
        userId = userId,
        initialTrack = initialTrack,
        initialSubjectName = initialSubjectName,
        aiBackend = defaultAiBackend,
    )

    val sessionMode: StudentAiSessionMode =
        if (historyStore != null && !userId.isNullOrBlank()) {
            StudentAiSessionMode.AUTHENTICATED_SYNCED
        } else {
            StudentAiSessionMode.STANDALONE
        }

    private val _selectedTrack = MutableStateFlow(initialTrack)
    val selectedTrack: StateFlow<StudyTrack> = _selectedTrack.asStateFlow()

    private val _selectedSubjectName = MutableStateFlow<String?>(initialSubjectName?.takeIf { it.isNotBlank() })
    val selectedSubjectName: StateFlow<String?> = _selectedSubjectName.asStateFlow()

    private val _messages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val messages: StateFlow<List<AiChatMessage>> = _messages.asStateFlow()

    private val _streamState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val streamState: StateFlow<AiStreamState> = _streamState.asStateFlow()

    private val _lastFailedPrompt = MutableStateFlow<String?>(null)
    val lastFailedPrompt: StateFlow<String?> = _lastFailedPrompt.asStateFlow()

    private var lastSyncedContextTrack: StudyTrack? = null
    private var lastSyncedContextSubject: String? = null

    init {
        if (historyStore != null && !userId.isNullOrBlank()) {
            viewModelScope.launch {
                try {
                    historyStore.observeMessages(userId).collect { remote ->
                        if (remote.isNotEmpty() || _messages.value.isEmpty()) {
                            _messages.value = remote
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Student AI history listener unavailable; continuing standalone", e)
                }
            }
        }
    }

    fun syncExternalContext(track: StudyTrack, subjectName: String?) {
        if (lastSyncedContextTrack == null || lastSyncedContextTrack != track) {
            _selectedTrack.value = track
            lastSyncedContextTrack = track
        }
        val normalizedSubject = subjectName?.takeIf { it.isNotBlank() }
        if (normalizedSubject != null && normalizedSubject != lastSyncedContextSubject) {
            _selectedSubjectName.value = normalizedSubject
            lastSyncedContextSubject = normalizedSubject
        }
    }

    fun selectTrack(track: StudyTrack) {
        if (_selectedTrack.value == track) return
        _selectedTrack.value = track
        val currentSubj = _selectedSubjectName.value
        if (currentSubj != null) {
            val validInNewTrack = SyrianCurriculumCatalog.subjectsForTrack(track)
                .any { it.nameAr == currentSubj }
            if (!validInNewTrack) {
                _selectedSubjectName.value = null
            }
        }
    }

    fun selectSubject(subjectName: String?) {
        _selectedSubjectName.value = subjectName?.trim()?.takeIf { it.isNotEmpty() }
    }

    fun sendMessage(
        prompt: String,
        track: StudyTrack = _selectedTrack.value,
        subjectName: String? = _selectedSubjectName.value,
    ) {
        val clean = prompt.trim()
        if (clean.isEmpty() || _streamState.value is AiStreamState.Streaming || _streamState.value is AiStreamState.Loading) {
            return
        }
        _selectedTrack.value = track
        _selectedSubjectName.value = subjectName?.trim()?.takeIf { it.isNotEmpty() }
        _lastFailedPrompt.value = null

        val historySnapshot = _messages.value
        val activeSubject = _selectedSubjectName.value
        val localUser = AiChatMessage(
            id = "u_${System.nanoTime()}",
            role = "user",
            content = clean,
            track = track.code,
            subjectName = activeSubject.orEmpty(),
            assistantMode = AiService.ROLE_STUDENT_TUTOR,
        )
        _messages.update { it + localUser }
        _streamState.value = AiStreamState.Loading

        persistBestEffort(role = "user", content = clean, track = track, subjectName = activeSubject.orEmpty())

        viewModelScope.launch {
            aiBackend.streamReply(
                track = track,
                subjectName = activeSubject,
                history = historySnapshot,
                userMessage = clean,
                onChunk = { partial ->
                    _streamState.value = AiStreamState.Streaming(partial)
                },
            ).onSuccess { reply ->
                val localModel = AiChatMessage(
                    id = "m_${System.nanoTime()}",
                    role = "model",
                    content = reply,
                    track = track.code,
                    subjectName = activeSubject.orEmpty(),
                    assistantMode = AiService.ROLE_STUDENT_TUTOR,
                )
                _messages.update { it + localModel }
                _streamState.value = AiStreamState.Idle
                _lastFailedPrompt.value = null
                persistBestEffort(role = "model", content = reply, track = track, subjectName = activeSubject.orEmpty())
            }.onFailure { err ->
                _lastFailedPrompt.value = clean
                _streamState.value = AiStreamState.Error(
                    err.message?.takeIf { it.isNotBlank() } ?: "تعذر الاتصال بالمساعد الذكي."
                )
            }
        }
    }

    fun retryLastMessage() {
        val last = _lastFailedPrompt.value ?: return
        val historyWithoutDuplicateTail = if (_messages.value.lastOrNull()?.let { it.role == "user" && it.content == last } == true) {
            _messages.value.dropLast(1)
        } else {
            _messages.value
        }
        _messages.value = historyWithoutDuplicateTail
        sendMessage(prompt = last, track = _selectedTrack.value, subjectName = _selectedSubjectName.value)
    }

    fun clearConversation() {
        _messages.value = emptyList()
        _streamState.value = AiStreamState.Idle
        _lastFailedPrompt.value = null
        if (historyStore != null && !userId.isNullOrBlank()) {
            viewModelScope.launch {
                try {
                    historyStore.clearMessages(userId)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to clear remote student AI history", e)
                }
            }
        }
    }

    private fun persistBestEffort(
        role: String,
        content: String,
        track: StudyTrack,
        subjectName: String,
    ) {
        val store = historyStore ?: return
        val uid = userId?.takeIf { it.isNotBlank() } ?: return
        viewModelScope.launch {
            try {
                store.appendMessage(uid, role, content, track, subjectName)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Remote student AI history write skipped; tutor unaffected", e)
            }
        }
    }

    private companion object {
        const val TAG = "StudentAiVM"
        val defaultAiBackend = StudentAiBackend { track, subjectName, history, userMessage, onChunk ->
            AiService.streamStudentTutorReply(
                track = track,
                subjectName = subjectName,
                history = history,
                userMessage = userMessage,
                onChunk = onChunk,
            )
        }
    }
}
