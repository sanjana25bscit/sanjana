package com.needora.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.needora.app.data.model.RequestStatus
import com.needora.app.data.model.RequestStatusFlow
import com.needora.app.data.model.StatusHistoryEntry

@Composable
fun statusBadgeColors(status: RequestStatus): Pair<Color, Color> = when (status) {
    RequestStatus.PENDING ->
        MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    RequestStatus.UNDER_REVIEW ->
        MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
    RequestStatus.APPROVED ->
        MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    RequestStatus.COMPLETED ->
        MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
}

@Composable
fun statusAccentColor(status: RequestStatus): Color = when (status) {
    RequestStatus.PENDING -> MaterialTheme.colorScheme.onSurfaceVariant
    RequestStatus.UNDER_REVIEW -> MaterialTheme.colorScheme.tertiary
    RequestStatus.APPROVED -> MaterialTheme.colorScheme.secondary
    RequestStatus.COMPLETED -> MaterialTheme.colorScheme.primary
}

@Composable
fun statusIcon(status: RequestStatus): ImageVector = when (status) {
    RequestStatus.PENDING -> Icons.Rounded.PendingActions
    RequestStatus.UNDER_REVIEW -> Icons.AutoMirrored.Rounded.FactCheck
    RequestStatus.APPROVED -> Icons.Rounded.Verified
    RequestStatus.COMPLETED -> Icons.Rounded.CheckCircle
}

@Composable
fun StatusBadge(
    status: RequestStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = statusBadgeColors(status)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = statusIcon(status),
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = fg
            )
        }
    }
}

@Composable
fun StatusHistoryTimeline(
    history: List<StatusHistoryEntry>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Status History (${history.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (history.isEmpty()) {
            Text(
                text = "No status updates recorded yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Column {
                history.forEachIndexed { index, entry ->
                    StatusHistoryRow(
                        entry = entry,
                        isFirst = index == 0,
                        isLast = index == history.lastIndex
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusHistoryRow(
    entry: StatusHistoryEntry,
    isFirst: Boolean,
    isLast: Boolean
) {
    val accentColor = statusAccentColor(entry.status)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxHeight()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(24.dp)
                    .background(
                        color = if (isFirst) accentColor.copy(alpha = 0.18f) else Color.Transparent,
                        shape = CircleShape
                    )
            ) {
                Icon(
                    imageVector = statusIcon(entry.status),
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.status.label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isFirst) accentColor else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = entry.timestampLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = entry.note,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Updated by ${entry.changedBy.ifBlank { "Coordinator" }}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun StatusConfirmationDialog(
    requestTitle: String,
    currentStatus: RequestStatus,
    targetStatus: RequestStatus,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var note by remember(requestTitle, targetStatus) { mutableStateOf("") }
    val accentColor = statusAccentColor(targetStatus)
    val caution = when (targetStatus) {
        RequestStatus.PENDING ->
            "Reopening this request will reset it to Pending and append a new history entry."
        RequestStatus.COMPLETED ->
            "This closes the request. It can be reopened later from the status history."
        else -> "${targetStatus.guidance} A dated entry will be added to the status history."
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = statusIcon(targetStatus),
                contentDescription = null,
                tint = accentColor
            )
        },
        title = { Text(text = "Confirm Status Change") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Move \"$requestTitle\" from ${currentStatus.label} to ${targetStatus.label}?",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = caution,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Status note (optional)") },
                    placeholder = { Text(RequestStatusFlow.actionLabel(targetStatus)) },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(note.trim()) }) {
                Text(
                    text = "Confirm ${targetStatus.label}",
                    color = accentColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
