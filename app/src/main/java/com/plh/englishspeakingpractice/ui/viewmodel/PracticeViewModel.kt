package com.plh.englishspeakingpractice.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plh.englishspeakingpractice.data.model.CefrLevel
import com.plh.englishspeakingpractice.data.model.PracticeFormat
import com.plh.englishspeakingpractice.data.model.PracticeMode
import com.plh.englishspeakingpractice.data.model.PracticeSession
import com.plh.englishspeakingpractice.data.model.TopicSuggestion
import com.plh.englishspeakingpractice.data.repository.AuthRepository
import com.plh.englishspeakingpractice.data.repository.HistoryRepository
import com.plh.englishspeakingpractice.data.repository.PracticeRepository
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PracticeUiState(
    val participantCount: Int = 1,
    val level: CefrLevel? = null,
    val mode: PracticeMode = PracticeMode.SOLO,
    val topics: List<TopicSuggestion> = emptyList(),
    val selectedTopic: String? = null,
    val selectedFormat: PracticeFormat? = null,
    val promptText: String? = null,
    val isLoading: Boolean = false,
    val message: String? = null
)

class PracticeViewModel(
    private val authRepository: AuthRepository,
    private val practiceRepository: PracticeRepository,
    private val historyRepository: HistoryRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(PracticeUiState())
    val uiState: StateFlow<PracticeUiState> = _uiState.asStateFlow()

    fun updateParticipantCount(count: Int) {
        _uiState.update {
            it.copy(
                participantCount = count,
                mode = if (count == 1) PracticeMode.SOLO else PracticeMode.GROUP
            )
        }
    }

    fun updateLevel(level: CefrLevel) {
        _uiState.update { it.copy(level = level) }
    }

    fun generateTopics() {
        val current = _uiState.value
        val level = current.level ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, topics = emptyList(), selectedTopic = null, selectedFormat = null, promptText = null) }
            practiceRepository.generateTopics(level, current.mode, current.participantCount)
                .onSuccess { topics ->
                    _uiState.update { it.copy(isLoading = false, topics = topics) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, message = error.message ?: "Unable to generate topics.") }
                }
        }
    }

    fun selectTopic(topic: String) {
        _uiState.update { it.copy(selectedTopic = topic) }
    }

    fun selectFormat(format: PracticeFormat) {
        _uiState.update { it.copy(selectedFormat = format) }
    }

    fun generatePrompt() {
        val current = _uiState.value
        val topic = current.selectedTopic ?: return
        val level = current.level ?: return
        val format = current.selectedFormat ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, promptText = null) }
            practiceRepository.generatePrompt(topic, level, format, current.participantCount)
                .onSuccess { prompt ->
                    _uiState.update { it.copy(isLoading = false, promptText = prompt) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, message = error.message ?: "Unable to generate a prompt.") }
                }
        }
    }

    fun saveSession() {
        val current = _uiState.value
        val userId = authRepository.currentUserId() ?: return
        val level = current.level ?: return
        val topic = current.selectedTopic ?: return
        val format = current.selectedFormat ?: return
        val promptText = current.promptText ?: return

        viewModelScope.launch {
            historyRepository.saveSession(
                PracticeSession(
                    sessionId = UUID.randomUUID().toString(),
                    userId = userId,
                    topic = topic,
                    level = level,
                    mode = current.mode,
                    format = format,
                    participantCount = current.participantCount,
                    promptText = promptText
                )
            ).onSuccess {
                _uiState.update { it.copy(message = "Saved to history.") }
            }.onFailure { error ->
                _uiState.update { it.copy(message = error.message ?: "Unable to save the session.") }
            }
        }
    }

    fun reset() {
        _uiState.value = PracticeUiState()
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
}
