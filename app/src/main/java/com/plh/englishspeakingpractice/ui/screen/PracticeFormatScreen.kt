package com.plh.englishspeakingpractice.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.plh.englishspeakingpractice.data.model.PracticeFormat
import com.plh.englishspeakingpractice.data.model.PracticeMode
import com.plh.englishspeakingpractice.ui.viewmodel.PracticeUiState

@Composable
fun PracticeFormatScreen(
    state: PracticeUiState,
    onSelectFormat: (PracticeFormat) -> Unit,
    onBack: () -> Unit
) {
    val format = if (state.mode == PracticeMode.SOLO) PracticeFormat.PARAGRAPH else PracticeFormat.CONVERSATION

    TalksyScreen {
        StepHeader(
            step = "Step 4 of 4",
            title = "Choose practice mode",
            subtitle = state.selectedTopic ?: ""
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SelectablePanel(
                title = "Paragraph",
                subtitle = "Read a polished paragraph for solo speaking practice.",
                selected = format == PracticeFormat.PARAGRAPH,
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = state.mode == PracticeMode.SOLO) { onSelectFormat(PracticeFormat.PARAGRAPH) },
                content = {
                    if (state.mode == PracticeMode.SOLO) {
                        HighlightTag("Recommended")
                    } else {
                        Text("Solo only", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            )
            SelectablePanel(
                title = "Conversation",
                subtitle = "Read a short dialogue shaped for your group size.",
                selected = format == PracticeFormat.CONVERSATION,
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = state.mode == PracticeMode.GROUP) { onSelectFormat(PracticeFormat.CONVERSATION) },
                content = {
                    if (state.mode == PracticeMode.GROUP) {
                        HighlightTag("Recommended")
                    } else {
                        Text("Group only", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            )
        }

        PrimaryActionButton(
            text = "Start practice",
            onClick = { onSelectFormat(format) }
        )
        SecondaryActionButton(text = "Back", onClick = onBack)
    }
}
