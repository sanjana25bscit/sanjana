package com.needora.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.needora.app.data.model.QuizAttempt
import com.needora.app.data.repository.SavedProgressRepository
import com.needora.app.ui.components.NeedCard
import com.needora.app.ui.components.NeedoraEmptyState
import com.needora.app.ui.components.NeedoraSectionHeader
import com.needora.app.ui.components.OfflineCapabilityCard
import com.needora.app.viewmodel.NeedoraUiState

private enum class SavedTabFilter(val label: String) {
    ALL("All"),
    REQUESTS("Requests"),
    QUIZZES("Quizzes"),
    CHECKLISTS("Checklists")
}

@Composable
fun SavedScreen(
    uiState: NeedoraUiState,
    onToggleBookmark: (String) -> Unit,
    onOpenRequestDetails: (String) -> Unit,
    onOpenBoard: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenQuizResult: () -> Unit,
    onOpenSavedQuiz: ((QuizAttempt) -> Unit)? = null,
    onOpenLearning: () -> Unit,
    onCheckConnectivity: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var activeFilter by rememberSaveable { mutableStateOf(SavedTabFilter.ALL) }
    val savedRequests = uiState.bookmarkedNeeds
    val savedQuizzes = uiState.recentQuizResults
    val checklistEntries = uiState.checklistProgress.entries
        .map { (key, raw) ->
            key.removePrefix(SavedProgressRepository.CHECKLIST_PREFIX) to
                SavedProgressRepository.decodeChecklist(raw)
        }
        .filter { (_, items) -> items.isNotEmpty() }
        .sortedBy { (topic, _) -> topic }

    val showRequests = activeFilter == SavedTabFilter.ALL || activeFilter == SavedTabFilter.REQUESTS
    val showQuizzes = activeFilter == SavedTabFilter.ALL || activeFilter == SavedTabFilter.QUIZZES
    val showChecklists = activeFilter == SavedTabFilter.ALL || activeFilter == SavedTabFilter.CHECKLISTS

    val totalSavedItems = savedRequests.size + savedQuizzes.size + checklistEntries.size

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 920.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Summary Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.58f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Your Saved Library",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Bookmarked relief requests, saved quiz scores, and learning progress stored on this device.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            SavedCountStat("Requests", savedRequests.size)
                            SavedCountStat("Quizzes", savedQuizzes.size)
                            SavedCountStat("Checklists", checklistEntries.size)
                        }
                    }
                }
            }

            // Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SavedTabFilter.entries) { filter ->
                        val count = when (filter) {
                            SavedTabFilter.ALL -> totalSavedItems
                            SavedTabFilter.REQUESTS -> savedRequests.size
                            SavedTabFilter.QUIZZES -> savedQuizzes.size
                            SavedTabFilter.CHECKLISTS -> checklistEntries.size
                        }
                        FilterChip(
                            selected = activeFilter == filter,
                            onClick = { activeFilter = filter },
                            label = { Text("${filter.label} ($count)") }
                        )
                    }
                }
            }

            // Empty overall state
            if (totalSavedItems == 0) {
                item {
                    NeedoraEmptyState(
                        icon = Icons.Outlined.BookmarkBorder,
                        title = "Nothing saved yet",
                        message = "Bookmark relief requests, finish an activity quiz, or check off a safety guide to keep them here.",
                        actionLabel = "Browse Requests",
                        onAction = onOpenBoard
                    )
                }
            } else {
                // Saved Requests section
                if (showRequests) {
                    item {
                        NeedoraSectionHeader(
                            icon = Icons.Outlined.BookmarkBorder,
                            title = "Saved Requests (${savedRequests.size})",
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    if (savedRequests.isEmpty()) {
                        item {
                            NeedoraEmptyState(
                                icon = Icons.Outlined.BookmarkBorder,
                                title = "No bookmarked requests",
                                message = "Tap the bookmark icon on any request card to pin it here for quick access.",
                                actionLabel = "Open Priority Board",
                                onAction = onOpenBoard
                            )
                        }
                    } else {
                        items(savedRequests, key = { "saved-${it.id}" }) { item ->
                            NeedCard(
                                item = item,
                                onToggleBookmark = onToggleBookmark,
                                onClick = { onOpenRequestDetails(item.id) }
                            )
                        }
                    }
                }

                // Saved Quiz Results section
                if (showQuizzes) {
                    item {
                        NeedoraSectionHeader(
                            icon = Icons.Outlined.Quiz,
                            title = "Saved Quiz Results (${savedQuizzes.size})",
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    if (savedQuizzes.isEmpty()) {
                        item {
                            NeedoraEmptyState(
                                icon = Icons.Outlined.Quiz,
                                title = "No saved quiz attempts",
                                message = "Complete an interactive relief activity to save your score and answer review.",
                                actionLabel = "Start Activities",
                                onAction = onOpenActivity
                            )
                        }
                    } else {
                        items(savedQuizzes) { attempt ->
                            SavedQuizCard(
                                attempt = attempt,
                                onClick = {
                                    when {
                                        onOpenSavedQuiz != null -> onOpenSavedQuiz(attempt)
                                        uiState.lastQuizAttempt?.isFinalized == true -> onOpenQuizResult()
                                        else -> onOpenActivity()
                                    }
                                }
                            )
                        }
                    }
                }

                // Saved Learning Checklists section
                if (showChecklists) {
                    item {
                        NeedoraSectionHeader(
                            icon = Icons.Outlined.Checklist,
                            title = "Saved Learning Checklists (${checklistEntries.size})",
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    if (checklistEntries.isEmpty()) {
                        item {
                            NeedoraEmptyState(
                                icon = Icons.Outlined.Checklist,
                                title = "No checklist progress yet",
                                message = "Check off preparedness steps inside Learning & Safety to track them here.",
                                actionLabel = "Open Study Guides",
                                onAction = onOpenLearning
                            )
                        }
                    } else {
                        items(checklistEntries, key = { "checklist-${it.first}" }) { (topic, items) ->
                            SavedChecklistCard(
                                topic = topic,
                                completedCount = items.size,
                                totalCount = 5,
                                onClick = onOpenLearning
                            )
                        }
                    }
                }
            }

            // Offline-first storage & online feature availability
            item {
                OfflineCapabilityCard(
                    isOnline = uiState.isOnline,
                    cachedRequestsCount = uiState.cachedRequestsCount.coerceAtLeast(uiState.allNeeds.size),
                    onCheckConnection = onCheckConnectivity,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun SavedCountStat(label: String, count: Int) {
    Column {
        Text(
            text = count.toString(),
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

@Composable
private fun SectionHeading(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SavedQuizCard(
    attempt: QuizAttempt,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = attempt.category?.label ?: "Mixed Relief Quiz",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = attempt.completedAt.ifBlank { "Saved locally" },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                color = if (attempt.result.passed) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.secondaryContainer
                },
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = "${attempt.result.percentage}% (${attempt.result.correctCount}/${attempt.result.totalQuestions})",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (attempt.result.passed) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    },
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun SavedChecklistCard(
    topic: String,
    completedCount: Int,
    totalCount: Int,
    onClick: () -> Unit
) {
    val fraction = (completedCount.toFloat() / totalCount.coerceAtLeast(1)).coerceIn(0f, 1f)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = topic,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "$completedCount / $totalCount",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            )
        }
    }
}

@Composable
private fun SavedEmptyState(
    title: String,
    message: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = onAction,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(actionLabel)
            }
        }
    }
}
