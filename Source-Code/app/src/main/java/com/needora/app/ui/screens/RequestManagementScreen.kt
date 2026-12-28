package com.needora.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.needora.app.data.model.NeedItem
import com.needora.app.data.model.RequestStatus
import com.needora.app.data.model.RequestStatusFlow
import com.needora.app.ui.components.StatusBadge
import com.needora.app.ui.components.StatusConfirmationDialog
import com.needora.app.ui.components.StatusHistoryTimeline
import com.needora.app.ui.components.priorityColors
import com.needora.app.ui.components.statusAccentColor

@Composable
fun RequestManagementScreen(
    allNeeds: List<NeedItem>,
    onUpdateStatus: (String, RequestStatus, String, String) -> Unit,
    onOpenRequestDetails: (String) -> Unit,
    reviewerName: String = "Coordinator",
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf<RequestStatus?>(null) }
    var expandedHistoryId by remember { mutableStateOf<String?>(null) }
    var pendingChange by remember {
        mutableStateOf<Pair<NeedItem, RequestStatus>?>(null)
    }

    val counts = RequestStatusFlow.counts(allNeeds)
    val visibleNeeds = if (selectedFilter == null) {
        allNeeds
    } else {
        allNeeds.filter { it.status == selectedFilter }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Request Management",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Move requests through Pending → Under Review → Approved → Completed. Every confirmed change is recorded in the status history.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(RequestStatus.entries, key = { it.name }) { status ->
                        StatusSummaryTile(
                            status = status,
                            count = counts[status] ?: 0,
                            selected = selectedFilter == status,
                            onClick = {
                                selectedFilter = if (selectedFilter == status) null else status
                            }
                        )
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedFilter == null,
                            onClick = { selectedFilter = null },
                            label = { Text("All (${allNeeds.size})") }
                        )
                    }
                    items(RequestStatus.entries, key = { it.name }) { status ->
                        FilterChip(
                            selected = selectedFilter == status,
                            onClick = { selectedFilter = status },
                            label = { Text("${status.label} (${counts[status] ?: 0})") }
                        )
                    }
                }
            }

            if (visibleNeeds.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No requests in this status.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(visibleNeeds, key = { it.id }) { item ->
                    RequestManagementCard(
                        item = item,
                        historyExpanded = expandedHistoryId == item.id,
                        onToggleHistory = {
                            expandedHistoryId = if (expandedHistoryId == item.id) null else item.id
                        },
                        onRequestStatusChange = { target -> pendingChange = item to target },
                        onOpenDetails = { onOpenRequestDetails(item.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    pendingChange?.let { (item, target) ->
        StatusConfirmationDialog(
            requestTitle = item.title,
            currentStatus = item.status,
            targetStatus = target,
            onDismiss = { pendingChange = null },
            onConfirm = { note ->
                onUpdateStatus(item.id, target, note, reviewerName)
                pendingChange = null
            }
        )
    }
}

@Composable
private fun StatusSummaryTile(
    status: RequestStatus,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val accent = statusAccentColor(status)
    Surface(
        modifier = Modifier
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.18f) else accent.copy(alpha = 0.08f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun RequestManagementCard(
    item: NeedItem,
    historyExpanded: Boolean,
    onToggleHistory: () -> Unit,
    onRequestStatusChange: (RequestStatus) -> Unit,
    onOpenDetails: () -> Unit
) {
    val (priorityBg, priorityFg) = priorityColors(item.urgency)
    val nextStatus = RequestStatusFlow.nextStatus(item.status)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(status = item.status)
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = priorityBg
                    ) {
                        Text(
                            text = "${item.urgency.priorityLabel} Priority",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = priorityFg
                        )
                    }
                }
                Text(
                    text = "Step ${item.status.step} / 4",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.category.label} • ${item.neighborhood} • ${item.postedBy}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = item.status.guidance,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                RequestStatus.entries.forEach { status ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .background(
                                color = if (status.step <= item.status.step) {
                                    statusAccentColor(item.status)
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                },
                                shape = RoundedCornerShape(999.dp)
                            )
                    )
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (nextStatus != null) {
                    Button(
                        onClick = { onRequestStatusChange(nextStatus) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = RequestStatusFlow.actionLabel(nextStatus),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (item.status != RequestStatus.PENDING) {
                    OutlinedButton(
                        onClick = { onRequestStatusChange(RequestStatus.PENDING) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Reopen")
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TextButton(onClick = onToggleHistory) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(if (historyExpanded) "Hide History" else "History (${item.statusHistory.size})")
                }
                TextButton(onClick = onOpenDetails) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Full Details")
                }
            }

            if (historyExpanded) {
                HorizontalDivider()
                StatusHistoryTimeline(history = item.statusHistory)
            }
        }
    }
}
