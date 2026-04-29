package com.plh.englishspeakingpractice.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plh.englishspeakingpractice.data.export.PracticeHistoryPdfExporter
import com.plh.englishspeakingpractice.data.model.PracticeSession
import com.plh.englishspeakingpractice.data.repository.HistoryRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistoryUiState(
    val sessions: List<PracticeSession> = emptyList(),
    val selectedSessionIds: Set<String> = emptySet(),
    val isExporting: Boolean = false,
    val message: String? = null
)

class HistoryViewModel(
    private val historyRepository: HistoryRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()
    private var historyJob: Job? = null

    fun loadForCurrentUser() {
        historyJob?.cancel()
        _uiState.update { it.copy(sessions = emptyList(), selectedSessionIds = emptySet()) }
        historyJob = viewModelScope.launch {
            historyRepository.observeHistoryForCurrentUser().collect { sessions ->
                _uiState.update { it.copy(sessions = sessions) }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            historyRepository.refreshHistory()
                .onFailure { error ->
                    _uiState.update { it.copy(message = error.message ?: "Unable to refresh history.") }
                }
        }
    }

    fun toggleSelection(sessionId: String) {
        _uiState.update { state ->
            val next = state.selectedSessionIds.toMutableSet()
            if (!next.add(sessionId)) next.remove(sessionId)
            state.copy(selectedSessionIds = next)
        }
    }

    fun exportPdf(context: Context) {
        val state = _uiState.value
        val sessions = if (state.selectedSessionIds.isEmpty()) {
            state.sessions
        } else {
            state.sessions.filter { it.sessionId in state.selectedSessionIds }
        }
        if (sessions.isEmpty()) {
            _uiState.update { it.copy(message = "No history available to export.") }
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isExporting = true) }
            PracticeHistoryPdfExporter.export(context.applicationContext, sessions)
                .onSuccess { location ->
                    _uiState.update { it.copy(isExporting = false, selectedSessionIds = emptySet(), message = location) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isExporting = false, message = error.message ?: "Unable to export PDF.") }
                }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
}
