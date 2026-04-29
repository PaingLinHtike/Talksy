package com.plh.englishspeakingpractice.data.remote

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import com.plh.englishspeakingpractice.BuildConfig

class FirebaseServiceLocator(context: Context) {
    private val app: FirebaseApp? = initializeFirebaseApp(context)

    val isConfigured: Boolean = app != null
    val auth: FirebaseAuth? = app?.let { FirebaseAuth.getInstance(it) }
    val firestore: FirebaseFirestore? = app?.let { FirebaseFirestore.getInstance(it) }
    val functions: FirebaseFunctions? = app?.let { FirebaseFunctions.getInstance(it, "us-central1") }

    private fun initializeFirebaseApp(context: Context): FirebaseApp? {
        FirebaseApp.getApps(context).firstOrNull()?.let { return it }
        FirebaseApp.initializeApp(context)?.let { return it }
        if (!hasManualConfiguration()) return null
        val options = FirebaseOptions.Builder()
            .setApiKey(BuildConfig.FIREBASE_API_KEY)
            .setApplicationId(BuildConfig.FIREBASE_APP_ID)
            .setProjectId(BuildConfig.FIREBASE_PROJECT_ID)
            .setStorageBucket(BuildConfig.FIREBASE_STORAGE_BUCKET)
            .setGcmSenderId(BuildConfig.FIREBASE_GCM_SENDER_ID)
            .build()
        return FirebaseApp.initializeApp(context, options)
    }

    private fun hasManualConfiguration(): Boolean = listOf(
        BuildConfig.FIREBASE_API_KEY,
        BuildConfig.FIREBASE_APP_ID,
        BuildConfig.FIREBASE_PROJECT_ID,
        BuildConfig.FIREBASE_GCM_SENDER_ID
    ).all { it.isNotBlank() }
}
