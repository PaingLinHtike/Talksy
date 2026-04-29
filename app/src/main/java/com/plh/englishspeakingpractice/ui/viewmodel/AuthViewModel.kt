package com.plh.englishspeakingpractice.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plh.englishspeakingpractice.data.model.SessionState
import com.plh.englishspeakingpractice.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val sessionState: SessionState = SessionState.Loading,
    val isLoading: Boolean = false,
    val isFirebaseConfigured: Boolean = false,
    val message: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        AuthUiState(
            isFirebaseConfigured = authRepository.isConfigured()
        )
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.sessionState.collect { sessionState ->
                _uiState.update { it.copy(sessionState = sessionState, isLoading = false) }
            }
        }
    }

    fun signUp(email: String, password: String, displayName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.signUp(email, password, displayName)
                .onFailure { error -> showMessage(error.message ?: "Unable to sign up.") }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.login(email, password)
                .onFailure { error -> showMessage(error.message ?: "Unable to login.") }
        }
    }

    fun loginWithGoogle(idToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.signInWithGoogle(idToken)
                .onFailure { error -> showMessage(error.message ?: "Google sign-in failed.") }
        }
    }

    fun signOut() {
        authRepository.signOut()
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(isLoading = false, message = message) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
}
