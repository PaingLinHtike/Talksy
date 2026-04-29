package com.plh.englishspeakingpractice.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.plh.englishspeakingpractice.data.model.PracticeSession
import com.plh.englishspeakingpractice.ui.viewmodel.HomeUiState

@Composable
fun HomeScreen(
    state: HomeUiState,
    recentSessions: List<PracticeSession>,
    onStartPractice: () -> Unit
) {
    val displayName = state.profile?.displayName?.takeIf { it.isNotBlank() } ?: "Speaker"
    val preferredLevel = state.profile?.preferredLevel?.name ?: "Flexible level"

    TalksyScreen {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DashboardPill(text = "Daily speaking studio")
                Text(
                    text = "Hello, $displayName",
                    style = MaterialTheme.typography.headlineMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Shape a focused English session with richer prompts, smoother pacing, and a calm place to practice out loud.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)
                )
            }

            TalksyPanel {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 280.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF18324C), Color(0xFF21597A), Color(0xFFDCA56A))
                            )
                        )
                        .padding(22.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            DashboardPill(
                                text = preferredLevel,
                                shape = RoundedCornerShape(16.dp)
                            )
                            Text(
                                text = "Start Practice",
                                color = Color.White,
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                                .padding(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }

                    Text(
                        text = "Build a polished paragraph or a guided conversation for your selected level.",
                        color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.bodyLarge
                    )

                    PrimaryActionButton(
                        text = "Start Practice",
                        onClick = onStartPractice
                    )
                }
            }

            TalksyPanel {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Recent practice", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Your newest saved speaking sessions.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)
                        )
                    }
                }

                if (recentSessions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f))
                            .padding(18.dp)
                    ) {
                        Text("Nothing saved yet. Start one session and it will appear here.")
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        recentSessions.take(4).forEach { session ->
                            SoftActionCard(
                                title = session.topic,
                                subtitle = "${session.level.name} | ${session.format.name.lowercase().replaceFirstChar(Char::uppercaseChar)} | Saved practice"
                            )
                        }
                    }
                }
            }
        }
    }
}
