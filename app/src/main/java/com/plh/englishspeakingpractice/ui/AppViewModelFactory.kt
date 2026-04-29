package com.plh.englishspeakingpractice.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.plh.englishspeakingpractice.data.AppContainer
import com.plh.englishspeakingpractice.ui.viewmodel.AuthViewModel
import com.plh.englishspeakingpractice.ui.viewmodel.HistoryViewModel
import com.plh.englishspeakingpractice.ui.viewmodel.HomeViewModel
import com.plh.englishspeakingpractice.ui.viewmodel.PracticeViewModel
import com.plh.englishspeakingpractice.ui.viewmodel.ProfileViewModel

class AppViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(container.authRepository) as T
            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(container.authRepository, container.profileRepository) as T
            modelClass.isAssignableFrom(PracticeViewModel::class.java) ->
                PracticeViewModel(
                    authRepository = container.authRepository,
                    practiceRepository = container.practiceRepository,
                    historyRepository = container.historyRepository
                ) as T
            modelClass.isAssignableFrom(HistoryViewModel::class.java) ->
                HistoryViewModel(container.historyRepository) as T
            modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
                ProfileViewModel(container.profileRepository) as T
            else -> error("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
