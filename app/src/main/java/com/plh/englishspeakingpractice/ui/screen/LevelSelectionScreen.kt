package com.plh.englishspeakingpractice.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.plh.englishspeakingpractice.data.model.CefrLevel
import com.plh.englishspeakingpractice.ui.viewmodel.PracticeUiState

@Composable
fun LevelSelectionScreen(
    state: PracticeUiState,
    onLevelChange: (CefrLevel) -> Unit,
    onDontKnowLevel: () -> Unit,
    onContinue: () -> Unit
) {
    val labels = mapOf(
        CefrLevel.A1 to "Beginner",
        CefrLevel.A2 to "Elementary",
        CefrLevel.B1 to "Intermediate",
        CefrLevel.B2 to "Upper intermediate",
        CefrLevel.C1 to "Advanced",
        CefrLevel.C2 to "Proficient"
    )

    TalksyScreen {
        StepHeader(
            step = "Step 2 of 4",
            title = "Choose your English level",
            subtitle = "This helps us personalize your session."
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f, fill = false)
        ) {
            items(CefrLevel.entries) { level ->
                SelectablePanel(
                    title = level.name,
                    subtitle = labels.getValue(level),
                    selected = state.level == level,
                    modifier = Modifier.clickable { onLevelChange(level) }
                )
            }
        }

        Text(
            "Don't know your level yet? Open the British Council online English level test.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
        )

        SecondaryActionButton(text = "Open level test", onClick = onDontKnowLevel)
        PrimaryActionButton(text = "Continue", onClick = onContinue, enabled = state.level != null)
    }
}
