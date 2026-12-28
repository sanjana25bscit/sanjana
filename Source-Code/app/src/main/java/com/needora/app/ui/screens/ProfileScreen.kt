package com.needora.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.needora.app.BuildConfig
import com.needora.app.data.model.SavedProgressSummary
import com.needora.app.data.repository.AuthMode
import com.needora.app.viewmodel.NeedoraUiState

@Composable
fun ProfileScreen(
    uiState: NeedoraUiState,
    onSetDarkTheme: (Boolean?) -> Unit,
    onReplayOnboarding: () -> Unit = {},
    onSignOut: () -> Unit = {},
    savedProgress: SavedProgressSummary = SavedProgressSummary()
) {
    val session = uiState.sessionInfo
    val sessionSubtitle = when (session.mode) {
        AuthMode.GUEST -> "Browsing in Guest mode (demo preview — no account signed in)."
        AuthMode.DEMO_USER -> {
            val emailPart = session.email.ifBlank { "no backend auth connected" }
            "UI preview session ($emailPart). Not backed by a real auth server."
        }
        AuthMode.SIGNED_OUT -> "Signed out"
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Profile",
            style = MaterialTheme.typography.headlineSmall
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            )
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = if (session.mode == AuthMode.DEMO_USER) {
                        session.displayName
                    } else {
                        "Needora Guest"
                    },
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = sessionSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatBlock(label = "Saved", value = uiState.bookmarkedCount.toString())
                    StatBlock(label = "Active", value = uiState.activeMyNeeds.size.toString())
                    StatBlock(label = "Completed", value = uiState.completedMyNeeds.size.toString())
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Saved Progress (Local Room Database)",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Your activities, quiz results, bookmarks, and learning checklists stay on this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatBlock(label = "Activities", value = savedProgress.activityCount.toString())
                    StatBlock(label = "Quiz Results", value = savedProgress.quizResultCount.toString())
                    StatBlock(label = "Bookmarks", value = savedProgress.bookmarkedCount.toString())
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatBlock(
                        label = "Checklist Items",
                        value = savedProgress.checklistItemsDone.toString()
                    )
                    StatBlock(
                        label = "Best Quiz",
                        value = if (savedProgress.bestQuizPercent > 0) {
                            "${savedProgress.bestQuizPercent}%"
                        } else {
                            "—"
                        }
                    )
                    StatBlock(
                        label = "Last Quiz",
                        value = savedProgress.lastQuizPercent?.let { "$it%" } ?: "—"
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Appearance",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(10.dp))

                val options = listOf(
                    "System" to null,
                    "Light" to false,
                    "Dark" to true
                )

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    options.forEachIndexed { index, (label, value) ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = options.size
                            ),
                            selected = uiState.darkThemeOverride == value,
                            onClick = { onSetDarkTheme(value) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "About Needora",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Package: ${BuildConfig.APPLICATION_ID}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onReplayOnboarding,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Replay Onboarding Tour")
                }
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        if (session.mode == AuthMode.GUEST) {
                            "Sign In / Register"
                        } else {
                            "Sign Out (Demo)"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatBlock(label: String, value: String) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
