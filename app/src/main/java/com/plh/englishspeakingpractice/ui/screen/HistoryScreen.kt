package com.plh.englishspeakingpractice.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.plh.englishspeakingpractice.ui.viewmodel.HistoryUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onRefresh: () -> Unit,
    onExportPdf: () -> Unit,
    onToggleSelection: (String) -> Unit
) {
    val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    val selectedCount = state.selectedSessionIds.size
    val exportLabel = when {
        state.isExporting -> "Exporting..."
        selectedCount > 0 -> "Download PDF ($selectedCount)"
        else -> "Download PDF"
    }

    TalksyScreen {
        StepHeader(
            title = "Practice History",
            subtitle = "Overview only. Select one or more saved sessions when you want to download them as PDF."
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SecondaryActionButton(
                text = "Refresh",
                onClick = onRefresh,
                modifier = Modifier.weight(1f)
            )
            PrimaryActionButton(
                text = exportLabel,
                onClick = onExportPdf,
                enabled = !state.isExporting && state.sessions.isNotEmpty(),
                modifier = Modifier.weight(1f)
            )
        }

        if (state.sessions.isEmpty()) {
            TalksyPanel {
                Text("No practice saved yet. Finish one session and it will appear here.")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.sessions) { session ->
                    val checked = session.sessionId in state.selectedSessionIds
                    TalksyPanel(
                        modifier = Modifier.clickable { onToggleSelection(session.sessionId) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = session.topic,
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.weight(1f)
                            )
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { onToggleSelection(session.sessionId) }
                            )
                        }
                        Text(
                            "${session.level.name} | ${session.format.name.lowercase().replaceFirstChar(Char::uppercaseChar)} | ${session.participantCount} participant(s)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)
                        )
                        Text(
                            formatter.format(Date(session.createdAt)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
