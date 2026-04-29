package com.plh.englishspeakingpractice.data.repository

import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.plh.englishspeakingpractice.data.model.SessionState
import com.plh.englishspeakingpractice.data.model.UserProfile
import com.plh.englishspeakingpractice.data.remote.FirebaseServiceLocator
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val firebaseServices: FirebaseServiceLocator
) {
    val sessionState: Flow<SessionState> = firebaseServices.auth?.let { auth ->
        callbackFlow {
            trySend(auth.currentUser?.let { user ->
                SessionState.SignedIn(
                    userId = user.uid,
                    email = user.email,
                    displayName = user.displayName
                )
            } ?: SessionState.SignedOut)

            val listener = com.google.firebase.auth.FirebaseAuth.AuthStateListener { currentAuth ->
                val user = currentAuth.currentUser
                trySend(
                    user?.let {
                        SessionState.SignedIn(
                            userId = it.uid,
                            email = it.email,
                            displayName = it.displayName
                        )
                    } ?: SessionState.SignedOut
                )
            }
            auth.addAuthStateListener(listener)
            awaitClose { auth.removeAuthStateListener(listener) }
        }
    } ?: flowOf(SessionState.SignedOut)

    fun isConfigured(): Boolean = firebaseServices.isConfigured

    fun currentUserId(): String? = firebaseServices.auth?.currentUser?.uid

    suspend fun signUp(
        email: String,
        password: String,
        displayName: String
    ): Result<Unit> = runCatching {
        val auth = requireNotNull(firebaseServices.auth) {
            "Firebase is not configured. Add your Firebase keys to local.properties."
        }
        val firestore = requireNotNull(firebaseServices.firestore)
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        result.user?.updateProfile(
            UserProfileChangeRequest.Builder()
                .setDisplayName(displayName)
                .build()
        )?.await()
        val user = requireNotNull(result.user)
        val profile = UserProfile(
            userId = user.uid,
            displayName = displayName
        )
        firestore.collection(USERS_COLLECTION).document(user.uid).set(profile.toMap()).await()
    }

    suspend fun login(email: String, password: String): Result<Unit> = runCatching {
        val auth = requireNotNull(firebaseServices.auth) {
            "Firebase is not configured. Add your Firebase keys to local.properties."
        }
        auth.signInWithEmailAndPassword(email, password).await()
    }

    suspend fun signInWithGoogle(idToken: String): Result<Unit> = runCatching {
        val auth = requireNotNull(firebaseServices.auth) {
            "Firebase is not configured. Add your Firebase keys to local.properties."
        }
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = auth.signInWithCredential(credential).await()
        val user = requireNotNull(result.user)
        firebaseServices.firestore
            ?.collection(USERS_COLLECTION)
            ?.document(user.uid)
            ?.set(
                UserProfile(
                    userId = user.uid,
                    displayName = user.displayName ?: user.email?.substringBefore("@").orEmpty()
                ).toMap(),
                com.google.firebase.firestore.SetOptions.merge()
            )
            ?.await()
    }

    fun signOut() {
        firebaseServices.auth?.signOut()
    }

    private fun UserProfile.toMap(): Map<String, Any?> = mapOf(
        "userId" to userId,
        "displayName" to displayName,
        "preferredLevel" to preferredLevel?.name,
        "createdAt" to createdAt,
        "lastActiveAt" to lastActiveAt
    )

    companion object {
        const val USERS_COLLECTION = "users"
    }
}
