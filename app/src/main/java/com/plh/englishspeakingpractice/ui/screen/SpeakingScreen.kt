package com.plh.englishspeakingpractice.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.plh.englishspeakingpractice.data.model.PracticeFormat
import com.plh.englishspeakingpractice.ui.viewmodel.PracticeUiState

@Composable
fun SpeakingScreen(
    state: PracticeUiState,
    onSave: () -> Unit,
    onStartOver: () -> Unit,
    onBack: () -> Unit
) {
    val label = if (state.selectedFormat == PracticeFormat.PARAGRAPH) {
        "Selected paragraph"
    } else {
        "Selected conversation"
    }

    TalksyScreen {
        StepHeader(
            title = "Practice screen",
            subtitle = "${state.level} | ${state.mode} | ${state.selectedFormat}"
        )

        TalksyPanel(modifier = Modifier.weight(1f, fill = false)) {
            HighlightTag(label)
            Text(state.selectedTopic ?: "", style = MaterialTheme.typography.titleLarge)
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.selectedFormat == PracticeFormat.CONVERSATION) {
                    ConversationPracticeText(state.promptText.orEmpty())
                } else {
                    Text(state.promptText.orEmpty(), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        PrimaryActionButton(
            text = "Save this practice",
            onClick = onSave,
            enabled = state.promptText != null && !state.isLoading
        )
        SecondaryActionButton(text = "Start another session", onClick = onStartOver)
        SecondaryActionButton(text = "Back", onClick = onBack)
    }
}

@Composable
private fun ConversationPracticeText(promptText: String) {
    val lines = promptText.lines()
    val sampleStartIndex = lines.indexOfFirst { it.trim() == "Sample 3-minute conversation:" }
    val introLines = if (sampleStartIndex >= 0) lines.take(sampleStartIndex + 1) else lines
    val conversationLines = if (sampleStartIndex >= 0) lines.drop(sampleStartIndex + 1) else emptyList()

    PdfStyleTextBlock(introLines.filter { it.isNotBlank() })

    conversationLines
        .filter { it.isNotBlank() }
        .forEach { line ->
            val separatorIndex = line.indexOf(":")
            if (line.startsWith("Person ") && separatorIndex > 0) {
                SpeakerTurn(
                    speaker = line.take(separatorIndex),
                    speech = line.drop(separatorIndex + 1).trim()
                )
            } else {
                Text(line, style = MaterialTheme.typography.bodyLarge)
            }
        }
}

@Composable
private fun PdfStyleTextBlock(lines: List<String>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        lines.forEach { line ->
            val isHeading = line.endsWith(":") || line == "Conversation Practice"
            Text(
                text = line,
                style = if (isHeading) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
                color = if (isHeading) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                },
                fontWeight = if (isHeading) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun SpeakerTurn(
    speaker: String,
    speech: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = speaker,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = speech,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
