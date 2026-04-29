package com.plh.englishspeakingpractice.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.plh.englishspeakingpractice.data.model.CefrLevel
import com.plh.englishspeakingpractice.data.model.PracticeFormat
import com.plh.englishspeakingpractice.data.model.PracticeMode
import com.plh.englishspeakingpractice.data.model.PracticeSession

@Entity(tableName = "practice_sessions")
data class PracticeSessionEntity(
    @PrimaryKey val sessionId: String,
    val userId: String,
    val topic: String,
    val level: CefrLevel,
    val mode: PracticeMode,
    val format: PracticeFormat,
    val participantCount: Int,
    val promptText: String,
    val createdAt: Long
)

fun PracticeSessionEntity.asExternalModel(): PracticeSession = PracticeSession(
    sessionId = sessionId,
    userId = userId,
    topic = topic,
    level = level,
    mode = mode,
    format = format,
    participantCount = participantCount,
    promptText = promptText,
    createdAt = createdAt
)

fun PracticeSession.asEntity(): PracticeSessionEntity = PracticeSessionEntity(
    sessionId = sessionId,
    userId = userId,
    topic = topic,
    level = level,
    mode = mode,
    format = format,
    participantCount = participantCount,
    promptText = promptText,
    createdAt = createdAt
)
