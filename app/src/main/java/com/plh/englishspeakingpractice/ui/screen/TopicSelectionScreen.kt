package com.plh.englishspeakingpractice.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.plh.englishspeakingpractice.ui.viewmodel.PracticeUiState

@Composable
fun TopicSelectionScreen(
    state: PracticeUiState,
    onSelectTopic: (String) -> Unit,
    onRegenerate: () -> Unit,
    onBack: () -> Unit
) {
    TalksyScreen {
        StepHeader(
            step = "Step 3 of 4",
            title = "Choose a topic",
            subtitle = "Level: ${state.level} | Participants: ${state.participantCount}"
        )

        if (state.isLoading && state.topics.isEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator()
                Text("Generating fresh topics for this session...")
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                items(state.topics) { topic ->
                    SelectablePanel(
                        title = topic.title,
                        subtitle = "Tap to continue with this topic",
                        selected = state.selectedTopic == topic.title,
                        modifier = Modifier.clickable { onSelectTopic(topic.title) }
                    )
                }
            }
        }

        SecondaryActionButton(text = "Regenerate topics", onClick = onRegenerate, enabled = !state.isLoading)
        SecondaryActionButton(text = "Back", onClick = onBack)
    }
}
