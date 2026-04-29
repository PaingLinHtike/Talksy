package com.plh.englishspeakingpractice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.plh.englishspeakingpractice.ui.EnglishSpeakingPracticeApp
import com.plh.englishspeakingpractice.ui.theme.EnglishSpeakingPracticeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as EnglishSpeakingPracticeApplication).container
        setContent {
            EnglishSpeakingPracticeTheme(darkTheme = false) {
                EnglishSpeakingPracticeApp(container = container)
            }
        }
    }
}
