package com.plh.englishspeakingpractice.data

import android.content.Context
import com.plh.englishspeakingpractice.data.local.AppDatabase
import com.plh.englishspeakingpractice.data.remote.FirebaseServiceLocator
import com.plh.englishspeakingpractice.data.remote.LocalPracticeContentGenerator
import com.plh.englishspeakingpractice.data.repository.AuthRepository
import com.plh.englishspeakingpractice.data.repository.HistoryRepository
import com.plh.englishspeakingpractice.data.repository.PracticeRepository
import com.plh.englishspeakingpractice.data.repository.ProfileRepository

class AppContainer(context: Context) {
    private val applicationContext = context.applicationContext
    private val database = AppDatabase.create(applicationContext)
    private val firebaseServices = FirebaseServiceLocator(applicationContext)
    private val localGenerator = LocalPracticeContentGenerator()

    val authRepository = AuthRepository(firebaseServices)
    val profileRepository = ProfileRepository(firebaseServices, authRepository)
    val historyRepository = HistoryRepository(
        practiceSessionDao = database.practiceSessionDao(),
        firebaseServices = firebaseServices,
        authRepository = authRepository
    )
    val practiceRepository = PracticeRepository(
        firebaseServices = firebaseServices,
        generator = localGenerator
    )
}
