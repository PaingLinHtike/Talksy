package com.plh.englishspeakingpractice.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plh.englishspeakingpractice.data.model.UserProfile
import com.plh.englishspeakingpractice.data.repository.AuthRepository
import com.plh.englishspeakingpractice.data.repository.ProfileRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val profile: UserProfile? = null,
    val message: String? = null
)

class HomeViewModel(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    private var profileJob: Job? = null

    fun loadProfile() {
        if (authRepository.currentUserId() == null) return
        profileJob?.cancel()
        profileJob = viewModelScope.launch {
            profileRepository.observeProfile().collect { profile ->
                _uiState.update { it.copy(profile = profile) }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
}
