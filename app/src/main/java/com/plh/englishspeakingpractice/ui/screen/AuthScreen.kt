package com.plh.englishspeakingpractice.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.plh.englishspeakingpractice.ui.viewmodel.AuthUiState

@Composable
fun AuthScreen(
    isLogin: Boolean,
    uiState: AuthUiState,
    onLogin: ((String, String) -> Unit)? = null,
    onSignup: ((String, String, String) -> Unit)? = null,
    onToggleMode: () -> Unit,
    onGoogleSignIn: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var displayName by rememberSaveable { mutableStateOf("") }
    var isPasswordVisible by rememberSaveable { mutableStateOf(false) }

    TalksyScreen {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF2D6BFF), Color(0xFF6D8DFF), Color(0xFFFFC38A))
                    ),
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    repeat(3) { index ->
                        Box(
                            modifier = Modifier
                                .background(
                                    color = listOf(Color(0xFF4C7DFF), Color(0xFFFFD2A8), Color(0xFF17D5C5))[index],
                                    shape = CircleShape
                                )
                                .padding(18.dp)
                        )
                    }
                }
                Text("Talksy", style = MaterialTheme.typography.displaySmall, color = Color.White)
                Text("Practice English with confidence", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
        }

        TalksyPanel {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HighlightTag(if (isLogin) "Login" else "Register")
                Text(
                    if (isLogin) "Continue your speaking streak across devices." else "Create an account and keep every practice session.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                )
            }

            if (!isLogin) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    singleLine = true,
                    label = { Text("Name") },
                    leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) }
                )
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                singleLine = true,
                label = { Text("Email") },
                leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                singleLine = true,
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Visibility,
                        contentDescription = "Show password",
                        modifier = Modifier.pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    isPasswordVisible = true
                                    tryAwaitRelease()
                                    isPasswordVisible = false
                                }
                            )
                        }
                    )
                },
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation()
            )

            if (!uiState.isFirebaseConfigured) {
                Text(
                    "Firebase is still not available for this build. Check your google-services setup or fallback keys.",
                    color = MaterialTheme.colorScheme.tertiary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            PrimaryActionButton(
                text = if (uiState.isLoading) "Working..." else if (isLogin) "Login" else "Create account",
                onClick = {
                    if (isLogin) onLogin?.invoke(email.trim(), password)
                    else onSignup?.invoke(email.trim(), password, displayName.trim())
                },
                enabled = !uiState.isLoading &&
                    email.isNotBlank() &&
                    password.isNotBlank() &&
                    (isLogin || displayName.isNotBlank())
            )

            SecondaryActionButton(text = "Continue with Google", onClick = onGoogleSignIn, enabled = !uiState.isLoading)
            SecondaryActionButton(
                text = if (isLogin) "Need an account? Register" else "Already have an account? Login",
                onClick = onToggleMode
            )

            if (uiState.isLoading) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}
