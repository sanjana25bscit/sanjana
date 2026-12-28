package com.needora.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FilterAltOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.needora.app.data.model.NeedCategory
import com.needora.app.data.model.NeedItem
import com.needora.app.data.model.NeedPriorityFilter
import com.needora.app.data.model.NeedSortOption
import com.needora.app.data.model.NeedUrgency
import com.needora.app.ui.components.NeedCard
import com.needora.app.ui.components.priorityAccentColor
import com.needora.app.viewmodel.NeedoraUiState

@Composable
fun PriorityBoardScreen(
    uiState: NeedoraUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (NeedCategory) -> Unit,
    onSelectPriority: (NeedPriorityFilter) -> Unit,
    onSelectSort: (NeedSortOption) -> Unit,
    onSetIncludeCompleted: (Boolean) -> Unit,
    onClearFilters: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleComplete: (String) -> Unit,
    onOpenSubmitScreen: () -> Unit,
    onOpenRequestDetails: (String) -> Unit = {},
    onOpenCriteriaSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }
    val items = uiState.boardNeeds
    val hasActiveFilters = uiState.boardSearchQuery.isNotBlank() ||
        uiState.boardSelectedCategory != NeedCategory.ALL ||
        uiState.boardPriorityFilter != NeedPriorityFilter.ALL ||
        uiState.boardIncludeCompleted

    val isPrioritySort = uiState.boardSortOption == NeedSortOption.PRIORITY_HIGH_LOW ||
        uiState.boardSortOption == NeedSortOption.PRIORITY_LOW_HIGH
    val orderedUrgencies = if (uiState.boardSortOption == NeedSortOption.PRIORITY_LOW_HIGH) {
        listOf(NeedUrgency.FLEXIBLE, NeedUrgency.TODAY, NeedUrgency.URGENT)
    } else {
        listOf(NeedUrgency.URGENT, NeedUrgency.TODAY, NeedUrgency.FLEXIBLE)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useKanbanColumns = maxWidth >= 720.dp && isPrioritySort

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1200.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 88.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Prioritization Board",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Triage relief requests by High, Medium, and Low priority.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Human-review advisory banner
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.62f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.VerifiedUser,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Scores are advisory only — final priority requires authorized human review and never auto-denies or guarantees help.",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                // Interactive High / Medium / Low summary pills
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PrioritySummaryTile(
                            label = "High",
                            count = uiState.highPriorityCount,
                            urgency = NeedUrgency.URGENT,
                            selected = uiState.boardPriorityFilter == NeedPriorityFilter.HIGH,
                            onClick = {
                                val next = if (uiState.boardPriorityFilter == NeedPriorityFilter.HIGH) {
                                    NeedPriorityFilter.ALL
                                } else {
                                    NeedPriorityFilter.HIGH
                                }
                                onSelectPriority(next)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        PrioritySummaryTile(
                            label = "Medium",
                            count = uiState.mediumPriorityCount,
                            urgency = NeedUrgency.TODAY,
                            selected = uiState.boardPriorityFilter == NeedPriorityFilter.MEDIUM,
                            onClick = {
                                val next = if (uiState.boardPriorityFilter == NeedPriorityFilter.MEDIUM) {
                                    NeedPriorityFilter.ALL
                                } else {
                                    NeedPriorityFilter.MEDIUM
                                }
                                onSelectPriority(next)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        PrioritySummaryTile(
                            label = "Low",
                            count = uiState.lowPriorityCount,
                            urgency = NeedUrgency.FLEXIBLE,
                            selected = uiState.boardPriorityFilter == NeedPriorityFilter.LOW,
                            onClick = {
                                val next = if (uiState.boardPriorityFilter == NeedPriorityFilter.LOW) {
                                    NeedPriorityFilter.ALL
                                } else {
                                    NeedPriorityFilter.LOW
                                }
                                onSelectPriority(next)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Search bar
                item {
                    OutlinedTextField(
                        value = uiState.boardSearchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        placeholder = { Text("Search by title, area, requester, or priority") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Outlined.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (uiState.boardSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Clear,
                                        contentDescription = "Clear search"
                                    )
                                }
                            }
                        }
                    )
                }

                // Category filters
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(NeedCategory.entries) { category ->
                            FilterChip(
                                selected = uiState.boardSelectedCategory == category,
                                onClick = { onSelectCategory(category) },
                                label = { Text(category.label) }
                            )
                        }
                    }
                }

                // Sort + Completed + Clear toolbar
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            AssistChip(
                                onClick = { sortMenuExpanded = true },
                                label = {
                                    Text(
                                        text = uiState.boardSortOption.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Sort,
                                        contentDescription = "Sort requests",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            )
                            DropdownMenu(
                                expanded = sortMenuExpanded,
                                onDismissRequest = { sortMenuExpanded = false }
                            ) {
                                NeedSortOption.entries.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option.label) },
                                        trailingIcon = if (uiState.boardSortOption == option) {
                                            { Icon(Icons.Rounded.Check, contentDescription = null) }
                                        } else {
                                            null
                                        },
                                        onClick = {
                                            onSelectSort(option)
                                            sortMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AssistChip(
                                onClick = onOpenCriteriaSettings,
                                label = { Text("Criteria") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Balance,
                                        contentDescription = "Configure priority criteria",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            )
                            FilterChip(
                                selected = uiState.boardIncludeCompleted,
                                onClick = { onSetIncludeCompleted(!uiState.boardIncludeCompleted) },
                                label = { Text("Done") }
                            )
                            if (hasActiveFilters) {
                                IconButton(onClick = onClearFilters) {
                                    Icon(
                                        imageVector = Icons.Rounded.FilterAltOff,
                                        contentDescription = "Clear board filters"
                                    )
                                }
                            }
                        }
                    }
                }

                // Board content
                if (items.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "No matching requests on the board",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Adjust your search, category, or priority filters to see more relief requests.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedButton(onClick = onClearFilters) {
                                    Text("Reset Filters")
                                }
                            }
                        }
                    }
                } else if (useKanbanColumns) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            orderedUrgencies.forEach { urgency ->
                                val laneItems = items.filter { it.urgency == urgency }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    PriorityLaneHeader(
                                        urgency = urgency,
                                        count = laneItems.size
                                    )
                                    if (laneItems.isEmpty()) {
                                        Text(
                                            text = "No ${urgency.priorityLabel.lowercase()} requests",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                                        )
                                    } else {
                                        laneItems.forEach { request ->
                                            NeedCard(
                                                item = request,
                                                onToggleBookmark = onToggleBookmark,
                                                showCompleteAction = true,
                                                onToggleComplete = onToggleComplete,
                                                onClick = { onOpenRequestDetails(request.id) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (isPrioritySort) {
                    orderedUrgencies.forEach { urgency ->
                        val groupItems = items.filter { it.urgency == urgency }
                        if (groupItems.isNotEmpty()) {
                            item(key = "header-${urgency.name}") {
                                PriorityLaneHeader(
                                    urgency = urgency,
                                    count = groupItems.size,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            items(groupItems, key = { "board-${it.id}" }) { request ->
                                NeedCard(
                                    item = request,
                                    onToggleBookmark = onToggleBookmark,
                                    showCompleteAction = true,
                                    onToggleComplete = onToggleComplete,
                                    onClick = { onOpenRequestDetails(request.id) }
                                )
                            }
                        }
                    }
                } else {
                    item {
                        Text(
                            text = "${items.size} requests sorted by ${uiState.boardSortOption.label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(items, key = { "flat-${it.id}" }) { request ->
                        NeedCard(
                            item = request,
                            onToggleBookmark = onToggleBookmark,
                            showCompleteAction = true,
                            onToggleComplete = onToggleComplete,
                            onClick = { onOpenRequestDetails(request.id) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onOpenSubmitScreen,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(imageVector = Icons.Rounded.Add, contentDescription = "Submit relief request")
        }
    }
}

@Composable
private fun PrioritySummaryTile(
    label: String,
    count: Int,
    urgency: NeedUrgency,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = priorityAccentColor(urgency)
    val bgColor = if (selected) {
        accent.copy(alpha = 0.16f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f)
    }
    val border = if (selected) {
        BorderStroke(1.5.dp, accent)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    }

    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = border
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(accent, CircleShape)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun PriorityLaneHeader(
    urgency: NeedUrgency,
    count: Int,
    modifier: Modifier = Modifier
) {
    val accent = priorityAccentColor(urgency)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.12f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(accent, CircleShape)
                )
                Text(
                    text = "${urgency.priorityLabel} Priority",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = accent
                )
            }
            Spacer(modifier = Modifier.size(6.dp))
            Surface(
                color = accent.copy(alpha = 0.18f),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}
