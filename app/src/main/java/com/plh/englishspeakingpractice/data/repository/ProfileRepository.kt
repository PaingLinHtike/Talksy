package com.plh.englishspeakingpractice.data.repository

import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.snapshots
import com.plh.englishspeakingpractice.data.model.CefrLevel
import com.plh.englishspeakingpractice.data.model.UserProfile
import com.plh.englishspeakingpractice.data.remote.FirebaseServiceLocator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ProfileRepository(
    private val firebaseServices: FirebaseServiceLocator,
    private val authRepository: AuthRepository
) {
    fun observeProfile(): Flow<UserProfile?> {
        val userId = authRepository.currentUserId() ?: return flowOf(null)
        val firestore = firebaseServices.firestore ?: return flowOf(null)
        return firestore.collection(AuthRepository.USERS_COLLECTION)
            .document(userId)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null else {
                    UserProfile(
                        userId = snapshot.getString("userId").orEmpty(),
                        displayName = snapshot.getString("displayName").orEmpty(),
                        preferredLevel = snapshot.getString("preferredLevel")?.let(CefrLevel::valueOf),
                        createdAt = snapshot.getLong("createdAt") ?: System.currentTimeMillis(),
                        lastActiveAt = snapshot.getLong("lastActiveAt") ?: System.currentTimeMillis()
                    )
                }
            }
    }

    suspend fun updateProfile(displayName: String, preferredLevel: CefrLevel?): Result<Unit> = runCatching {
        val userId = requireNotNull(authRepository.currentUserId()) { "No signed-in user." }
        val firestore = requireNotNull(firebaseServices.firestore) { "Firebase is not configured." }
        val payload = mapOf(
            "userId" to userId,
            "displayName" to displayName,
            "preferredLevel" to preferredLevel?.name,
            "lastActiveAt" to System.currentTimeMillis()
        )
        firestore.collection(AuthRepository.USERS_COLLECTION)
            .document(userId)
            .set(payload, SetOptions.merge())
            .await()
    }
}
