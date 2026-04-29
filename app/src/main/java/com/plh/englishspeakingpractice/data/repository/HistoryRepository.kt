package com.plh.englishspeakingpractice.data.repository

import com.google.firebase.firestore.Query
import com.plh.englishspeakingpractice.data.local.PracticeSessionDao
import com.plh.englishspeakingpractice.data.local.asEntity
import com.plh.englishspeakingpractice.data.local.asExternalModel
import com.plh.englishspeakingpractice.data.model.CefrLevel
import com.plh.englishspeakingpractice.data.model.PracticeFormat
import com.plh.englishspeakingpractice.data.model.PracticeMode
import com.plh.englishspeakingpractice.data.model.PracticeSession
import com.plh.englishspeakingpractice.data.remote.FirebaseServiceLocator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class HistoryRepository(
    private val practiceSessionDao: PracticeSessionDao,
    private val firebaseServices: FirebaseServiceLocator,
    private val authRepository: AuthRepository
) {
    fun observeHistoryForCurrentUser(): Flow<List<PracticeSession>> {
        val userId = authRepository.currentUserId() ?: return flowOf(emptyList())
        return practiceSessionDao.observeByUser(userId).map { list -> list.map { it.asExternalModel() } }
    }

    suspend fun saveSession(session: PracticeSession): Result<Unit> = runCatching {
        practiceSessionDao.upsert(session.asEntity())
        val userId = authRepository.currentUserId() ?: return@runCatching
        firebaseServices.firestore
            ?.collection(AuthRepository.USERS_COLLECTION)
            ?.document(userId)
            ?.collection(SESSIONS_COLLECTION)
            ?.document(session.sessionId)
            ?.set(session.toMap())
            ?.await()
    }

    suspend fun refreshHistory(): Result<Unit> = runCatching {
        val userId = authRepository.currentUserId() ?: return@runCatching
        val remote = firebaseServices.firestore
            ?.collection(AuthRepository.USERS_COLLECTION)
            ?.document(userId)
            ?.collection(SESSIONS_COLLECTION)
            ?.orderBy("createdAt", Query.Direction.DESCENDING)
            ?.get()
            ?.await()
            ?.documents
            ?.mapNotNull { document ->
                val level = document.getString("level")?.let(CefrLevel::valueOf) ?: return@mapNotNull null
                val mode = document.getString("mode")?.let(PracticeMode::valueOf) ?: return@mapNotNull null
                val format = document.getString("format")?.let(PracticeFormat::valueOf) ?: return@mapNotNull null
                PracticeSession(
                    sessionId = document.getString("sessionId").orEmpty(),
                    userId = document.getString("userId").orEmpty(),
                    topic = document.getString("topic").orEmpty(),
                    level = level,
                    mode = mode,
                    format = format,
                    participantCount = document.getLong("participantCount")?.toInt() ?: 1,
                    promptText = document.getString("promptText").orEmpty(),
                    createdAt = document.getLong("createdAt") ?: System.currentTimeMillis()
                )
            }.orEmpty()

        if (remote.isNotEmpty()) {
            practiceSessionDao.upsertAll(remote.map { it.asEntity() })
        }
    }

    private fun PracticeSession.toMap(): Map<String, Any> = mapOf(
        "sessionId" to sessionId,
        "userId" to userId,
        "topic" to topic,
        "level" to level.name,
        "mode" to mode.name,
        "format" to format.name,
        "participantCount" to participantCount,
        "promptText" to promptText,
        "createdAt" to createdAt
    )

    companion object {
        private const val SESSIONS_COLLECTION = "sessions"
    }
}
