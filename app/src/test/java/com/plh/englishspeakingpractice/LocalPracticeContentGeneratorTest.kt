package com.plh.englishspeakingpractice

import com.plh.englishspeakingpractice.data.model.CefrLevel
import com.plh.englishspeakingpractice.data.model.PracticeFormat
import com.plh.englishspeakingpractice.data.model.PracticeMode
import com.plh.englishspeakingpractice.data.remote.LocalPracticeContentGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalPracticeContentGeneratorTest {
    private val generator = LocalPracticeContentGenerator()

    @Test
    fun generateTopics_returnsFiveTopics() {
        val topics = generator.generateTopics(
            level = CefrLevel.B1,
            mode = PracticeMode.GROUP,
            participantCount = 3
        )

        assertEquals(5, topics.size)
        assertTrue(topics.all { it.mode == PracticeMode.GROUP })
    }

    @Test
    fun generatePrompt_usesSelectedFormat() {
        val paragraph = generator.generatePrompt(
            topic = "Technology in education",
            level = CefrLevel.B2,
            format = PracticeFormat.PARAGRAPH,
            participantCount = 1
        )
        val conversation = generator.generatePrompt(
            topic = "Technology in education",
            level = CefrLevel.B2,
            format = PracticeFormat.CONVERSATION,
            participantCount = 4
        )

        assertTrue(paragraph.contains("Paragraph"))
        assertTrue(conversation.contains("Conversation"))
        assertTrue(conversation.contains("Speaker 4"))
    }
}
