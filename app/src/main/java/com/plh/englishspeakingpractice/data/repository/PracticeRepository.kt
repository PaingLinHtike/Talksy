package com.plh.englishspeakingpractice.data.repository

import com.google.firebase.functions.FirebaseFunctionsException
import com.plh.englishspeakingpractice.data.model.CefrLevel
import com.plh.englishspeakingpractice.data.model.PracticeFormat
import com.plh.englishspeakingpractice.data.model.PracticeMode
import com.plh.englishspeakingpractice.data.model.TopicSuggestion
import com.plh.englishspeakingpractice.data.remote.FirebaseServiceLocator
import com.plh.englishspeakingpractice.data.remote.LocalPracticeContentGenerator
import kotlinx.coroutines.tasks.await

class PracticeRepository(
    private val firebaseServices: FirebaseServiceLocator,
    private val generator: LocalPracticeContentGenerator
) {
    suspend fun generateTopics(
        level: CefrLevel,
        mode: PracticeMode,
        participantCount: Int
    ): Result<List<TopicSuggestion>> = runCatching {
        val remote = firebaseServices.functions?.let { functions ->
            try {
                val response = functions
                    .getHttpsCallable("generateTopics")
                    .call(
                        mapOf(
                            "level" to level.name,
                            "mode" to mode.name,
                            "participantCount" to participantCount
                        )
                    )
                    .await()
                val payload = response.data as? Map<*, *>
                val remoteTopics = (payload?.get("topics") as? List<*>)?.mapNotNull { item ->
                    val map = item as? Map<*, *> ?: return@mapNotNull null
                    val title = map["title"] as? String ?: return@mapNotNull null
                    TopicSuggestion(title = title, level = level, mode = mode)
                }.orEmpty()
                remoteTopics.takeIf { it.size == 5 }
            } catch (_: FirebaseFunctionsException) {
                null
            }
        }

        remote ?: generator.generateTopics(level, mode, participantCount)
    }

    suspend fun generatePrompt(
        topic: String,
        level: CefrLevel,
        format: PracticeFormat,
        participantCount: Int
    ): Result<String> = runCatching {
        val remote = firebaseServices.functions?.let { functions ->
            try {
                val response = functions
                    .getHttpsCallable("generatePrompt")
                    .call(
                        mapOf(
                            "topic" to topic,
                            "level" to level.name,
                            "format" to format.name,
                            "participantCount" to participantCount
                        )
                    )
                    .await()
                val payload = response.data as? Map<*, *>
                payload?.get("prompt") as? String
            } catch (_: FirebaseFunctionsException) {
                null
            }
        }

        remote ?: generator.generatePrompt(topic, level, format, participantCount)
    }
}
