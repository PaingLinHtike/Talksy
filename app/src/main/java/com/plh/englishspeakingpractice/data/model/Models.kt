package com.plh.englishspeakingpractice.data.model

enum class CefrLevel {
    A1, A2, B1, B2, C1, C2
}

enum class PracticeMode {
    SOLO, GROUP
}

enum class PracticeFormat {
    PARAGRAPH, CONVERSATION
}

data class UserProfile(
    val userId: String,
    val displayName: String,
    val preferredLevel: CefrLevel? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val lastActiveAt: Long = System.currentTimeMillis()
)

data class TopicSuggestion(
    val title: String,
    val level: CefrLevel,
    val mode: PracticeMode
)

data class PracticeSession(
    val sessionId: String,
    val userId: String,
    val topic: String,
    val level: CefrLevel,
    val mode: PracticeMode,
    val format: PracticeFormat,
    val participantCount: Int,
    val promptText: String,
    val createdAt: Long = System.currentTimeMillis()
)

sealed interface SessionState {
    data object Loading : SessionState
    data object SignedOut : SessionState
    data class SignedIn(
        val userId: String,
        val email: String?,
        val displayName: String?
    ) : SessionState
}
