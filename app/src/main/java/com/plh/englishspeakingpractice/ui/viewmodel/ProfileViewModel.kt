package com.plh.englishspeakingpractice.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plh.englishspeakingpractice.data.model.CefrLevel
import com.plh.englishspeakingpractice.data.repository.ProfileRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val draftName: String = "",
    val draftPreferredLevel: CefrLevel? = null,
    val isSaving: Boolean = false,
    val message: String? = null
)

class ProfileViewModel(
    private val profileRepository: ProfileRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
    private var profileJob: Job? = null

    fun loadProfile() {
        profileJob?.cancel()
        profileJob = viewModelScope.launch {
            profileRepository.observeProfile().collect { profile ->
                if (profile != null) {
                    _uiState.update {
                        it.copy(
                            draftName = profile.displayName,
                            draftPreferredLevel = profile.preferredLevel
                        )
                    }
                }
            }
        }
    }

    fun updateDraftName(name: String) {
        _uiState.update { it.copy(draftName = name) }
    }

    fun updateDraftLevel(level: CefrLevel?) {
        _uiState.update { it.copy(draftPreferredLevel = level) }
    }

    fun saveProfile() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            profileRepository.updateProfile(state.draftName.trim(), state.draftPreferredLevel)
                .onSuccess {
                    _uiState.update { it.copy(isSaving = false, message = "Profile updated.") }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isSaving = false, message = error.message ?: "Unable to update profile.") }
                }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
}
