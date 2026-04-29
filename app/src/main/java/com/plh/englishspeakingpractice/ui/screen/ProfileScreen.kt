package com.plh.englishspeakingpractice.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.plh.englishspeakingpractice.data.model.CefrLevel
import com.plh.englishspeakingpractice.ui.viewmodel.ProfileUiState

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onNameChange: (String) -> Unit,
    onLevelChange: (CefrLevel?) -> Unit,
    onSave: () -> Unit,
    onSignOut: () -> Unit
) {
    val displayName = state.draftName.ifBlank { "Your speaking profile" }
    var isEditing by remember { mutableStateOf(false) }

    TalksyScreen {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                TalksyPanel {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFF17324C), Color(0xFF2B6B73), Color(0xFFE0B27C))
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.14f))
                                        .padding(14.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Person,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = displayName,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Keep your preferred level ready before each practice.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.86f)
                                    )
                                }
                            }

                            DashboardPill(
                                text = state.draftPreferredLevel?.name ?: "Ask level every time"
                            )
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = { isEditing = !isEditing },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Icon(Icons.Outlined.Edit, contentDescription = null)
                    Text(
                        text = if (isEditing) "Cancel edit" else "Edit",
                        modifier = Modifier.padding(start = 6.dp),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (isEditing) {
                item {
                    TalksyPanel {
                    OutlinedTextField(
                        value = state.draftName,
                        onValueChange = onNameChange,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        label = { Text("Display name") },
                        singleLine = true,
                        enabled = true
                    )

                    Text("Preferred level", style = MaterialTheme.typography.titleMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = state.draftPreferredLevel == null,
                                onClick = { onLevelChange(null) },
                                enabled = true,
                                label = { Text("Ask every time") }
                            )
                        }
                        items(CefrLevel.entries) { level ->
                            FilterChip(
                                selected = state.draftPreferredLevel == level,
                                onClick = { onLevelChange(level) },
                                enabled = true,
                                label = { Text(level.name) }
                            )
                        }
                    }

                        Button(
                            onClick = {
                                onSave()
                                isEditing = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !state.isSaving && state.draftName.isNotBlank(),
                            shape = RoundedCornerShape(22.dp)
                        ) {
                            Text(
                                text = if (state.isSaving) "Saving..." else "Save changes",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            item {
                TalksyPanel {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("About app", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "App details, purpose, privacy, and developer contact.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)
                            )
                        }
                    }

                    ProfileInfoRow(
                        label = "App name",
                        value = "Talksy"
                    )
                    ProfileInfoRow(
                        label = "Version",
                        value = "1.0"
                    )
                    ProfileInfoRow(
                        label = "Purpose",
                        value = "Guided English speaking practice with level-based paragraphs, conversations, history, and PDF export."
                    )
                    ProfileInfoRow(
                        label = "Privacy",
                        value = "Your saved practice history stays inside your account and local app history."
                    )
                    ProfileInfoRow(
                        label = "Developer",
                        value = "Paing Lin Htike"
                    )
                    ProfileInfoRow(
                        label = "Contact",
                        value = "plhcumaubin1010@gmila.com"
                    )
                }
            }

            item {
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Text("Sign out", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f))
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondary)
        )
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
            )
        }
    }
}
