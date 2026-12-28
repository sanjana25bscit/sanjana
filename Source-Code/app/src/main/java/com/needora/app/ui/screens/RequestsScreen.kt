package com.needora.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.needora.app.data.model.NeedCategory
import com.needora.app.data.model.NeedItem
import com.needora.app.data.model.NeedUrgency
import com.needora.app.ui.components.NeedCard
import com.needora.app.ui.components.NeedoraEmptyState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestsScreen(
    activeNeeds: List<NeedItem>,
    completedNeeds: List<NeedItem>,
    onToggleComplete: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onAddNeed: (String, String, NeedCategory, String, String, NeedUrgency) -> Unit,
    openCreateSheetInitially: Boolean = false,
    onCreateSheetConsumed: () -> Unit = {},
    onOpenSubmitScreen: (() -> Unit)? = null,
    onOpenRequestDetails: (String) -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateSheet by remember { mutableStateOf(false) }

    LaunchedEffect(openCreateSheetInitially) {
        if (openCreateSheetInitially) {
            showCreateSheet = true
            onCreateSheetConsumed()
        }
    }

    val openPostAction: () -> Unit = {
        if (onOpenSubmitScreen != null) {
            onOpenSubmitScreen()
        } else {
            showCreateSheet = true
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 920.dp)
        ) {
            Column(
                modifier = Modifier.padding(start = 16.dp, top = 20.dp, end = 16.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "My Requests",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Track your submitted relief requests and mark completed items.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Active (${activeNeeds.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Completed (${completedNeeds.size})") }
                )
            }

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = { fadeIn(tween(220)).togetherWith(fadeOut(tween(160))) },
                label = "requestsTabSwitch"
            ) { tab ->
                val visibleItems = if (tab == 0) activeNeeds else completedNeeds
                if (visibleItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (tab == 0) {
                            NeedoraEmptyState(
                                icon = Icons.Outlined.Inbox,
                                title = "No active requests yet",
                                message = "Post a new relief request to share details, urgency, and location with nearby helpers.",
                                actionLabel = "Post a Request",
                                onAction = openPostAction
                            )
                        } else {
                            NeedoraEmptyState(
                                icon = Icons.Outlined.TaskAlt,
                                title = "No completed requests yet",
                                message = "Completed relief requests and their status history will appear here."
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 16.dp,
                            bottom = 88.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(visibleItems, key = { it.id }) { item ->
                            NeedCard(
                                item = item,
                                onToggleBookmark = onToggleBookmark,
                                showCompleteAction = true,
                                onToggleComplete = onToggleComplete,
                                onClick = { onOpenRequestDetails(item.id) }
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = openPostAction,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(imageVector = Icons.Rounded.Add, contentDescription = "Post a need")
        }
    }

    if (showCreateSheet) {
        var title by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var neighborhood by remember { mutableStateOf("") }
        var budget by remember { mutableStateOf("") }
        var category by remember { mutableStateOf(NeedCategory.HOME) }
        var urgency by remember { mutableStateOf(NeedUrgency.FLEXIBLE) }

        ModalBottomSheet(onDismissRequest = { showCreateSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Post a new need",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Short description") },
                    minLines = 2,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = neighborhood,
                        onValueChange = { neighborhood = it },
                        label = { Text("Area") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = budget,
                        onValueChange = { budget = it },
                        label = { Text("Budget") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.weight(1f)
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(NeedCategory.entries.filter { it != NeedCategory.ALL }) { option ->
                        FilterChip(
                            selected = category == option,
                            onClick = { category = option },
                            label = { Text(option.label) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeedUrgency.entries.forEach { option ->
                        FilterChip(
                            selected = urgency == option,
                            onClick = { urgency = option },
                            label = { Text(option.label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddNeed(title, description, category, neighborhood, budget, urgency)
                            showCreateSheet = false
                            selectedTab = 0
                        }
                    },
                    enabled = title.isNotBlank(),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Publish Request")
                }
            }
        }
    }
}
