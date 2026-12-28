package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiChatMessage
import com.example.data.AiService
import com.example.data.AiStreamState
import com.example.data.CurriculumAndAiRepository
import com.example.data.StudyTrack
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Strictly student-only AI Tutor ViewModel.
 * Has zero access to PDF uploads, drafts, publishing, or admin collections.
 */
class StudentAiTutorViewModel(
    private val aiRepo: CurriculumAndAiRepository?,
    private val userId: String?,
) : ViewModel() {

    private val _messages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val messages: StateFlow<List<AiChatMessage>> = _messages.asStateFlow()

    private val _streamState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val streamState: StateFlow<AiStreamState> = _streamState.asStateFlow()

    init {
        if (aiRepo != null && !userId.isNullOrBlank()) {
            viewModelScope.launch {
                try {
                    aiRepo.observeStudentAiMessages(userId).collect { remote ->
                        if (remote.isNotEmpty() || _messages.value.isEmpty()) {
                            _messages.value = remote
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Student AI history listener unavailable", e)
                }
            }
        }
    }

    fun sendMessage(
        prompt: String,
        track: StudyTrack,
        subjectName: String?,
    ) {
        val clean = prompt.trim()
        if (clean.isEmpty() || _streamState.value is AiStreamState.Streaming) return

        val historySnapshot = _messages.value
        val localUser = AiChatMessage(
            id = "u_${System.currentTimeMillis()}",
            role = "user",
            content = clean,
            track = track.code,
            subjectName = subjectName.orEmpty(),
            assistantMode = "student_tutor",
        )
        _messages.update { it + localUser }
        _streamState.value = AiStreamState.Loading

        viewModelScope.launch {
            if (aiRepo != null && !userId.isNullOrBlank()) {
                aiRepo.appendStudentAiMessage(userId, "user", clean, track, subjectName.orEmpty())
            }
            AiService.streamStudentTutorReply(
                track = track,
                subjectName = subjectName,
                history = historySnapshot,
                userMessage = clean,
                onChunk = { partial ->
                    _streamState.value = AiStreamState.Streaming(partial)
                },
            ).onSuccess { reply ->
                val localModel = AiChatMessage(
                    id = "m_${System.currentTimeMillis()}",
                    role = "model",
                    content = reply,
                    track = track.code,
                    subjectName = subjectName.orEmpty(),
                    assistantMode = "student_tutor",
                )
                _messages.update { it + localModel }
                _streamState.value = AiStreamState.Idle
                if (aiRepo != null && !userId.isNullOrBlank()) {
                    aiRepo.appendStudentAiMessage(userId, "model", reply, track, subjectName.orEmpty())
                }
            }.onFailure { err ->
                _streamState.value = AiStreamState.Error(err.message ?: "تعذر الاتصال بالمساعد الذكي.")
            }
        }
    }

    fun clearConversation() {
        _messages.value = emptyList()
        _streamState.value = AiStreamState.Idle
        if (aiRepo != null && !userId.isNullOrBlank()) {
            viewModelScope.launch { aiRepo.clearStudentAiMessages(userId) }
        }
    }

    private companion object {
        const val TAG = "StudentAiVM"
    }
}
