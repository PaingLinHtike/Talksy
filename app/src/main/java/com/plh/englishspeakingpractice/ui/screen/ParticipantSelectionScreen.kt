package com.plh.englishspeakingpractice.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.plh.englishspeakingpractice.ui.viewmodel.PracticeUiState

@Composable
fun ParticipantSelectionScreen(
    state: PracticeUiState,
    onParticipantCountChange: (Int) -> Unit,
    onContinue: () -> Unit
) {
    val options = listOf(
        ParticipantOption(1, "Solo practice", "One speaker, one longer guided response."),
        ParticipantOption(2, "Pair practice", "A balanced back-and-forth with shared ideas."),
        ParticipantOption(3, "Small group", "Three voices with turns, follow-ups, and reactions."),
        ParticipantOption(4, "Team circle", "A fuller group discussion with rotating speakers.")
    )

    TalksyScreen {
        StepHeader(
            step = "Step 1 of 4",
            title = "How many people are practicing?",
            subtitle = "Pick the group size first so the app can shape the right speaking flow."
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f, fill = false)
        ) {
            items(options) { option ->
                val selected = state.participantCount == option.count
                SelectablePanel(
                    title = option.title,
                    subtitle = option.description,
                    selected = selected,
                    modifier = Modifier
                        .height(220.dp)
                        .clickable { onParticipantCountChange(option.count) },
                    content = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) {
                                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f)
                                        } else {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                        }
                                    )
                                    .padding(16.dp)
                            ) {
                                Icon(
                                    imageVector = if (option.count == 1) Icons.Outlined.Person else Icons.Outlined.Group,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "${option.count} participant${if (option.count > 1) "s" else ""}",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                )
            }
        }

        PrimaryActionButton(text = "Continue", onClick = onContinue)
    }
}

private data class ParticipantOption(
    val count: Int,
    val title: String,
    val description: String
)
