package com.plh.englishspeakingpractice

import android.app.Application
import com.plh.englishspeakingpractice.data.AppContainer

class EnglishSpeakingPracticeApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
