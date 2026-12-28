package com.needora.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import com.needora.app.data.model.DerivedReminder
import com.needora.app.data.model.NotificationCategory
import com.needora.app.data.model.NotificationItem

private enum class NotificationFilter(val label: String) {
    ALL("All"),
    UNREAD("Unread"),
    STATUS("Status Changes"),
    REMINDERS("Activity"),
    IMPORTANT("Important")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationCenterScreen(
    notifications: List<NotificationItem>,
    reminders: List<DerivedReminder>,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onDismiss: (String) -> Unit,
    onClearAll: () -> Unit,
    onOpenTarget: (String) -> Unit
) {
    var filter by remember { mutableStateOf(NotificationFilter.ALL) }
    val unreadCount = notifications.count { !it.isRead }
    val visibleNotifications = when (filter) {
        NotificationFilter.ALL -> notifications
        NotificationFilter.UNREAD -> notifications.filter { !it.isRead }
        NotificationFilter.STATUS -> notifications.filter { it.category == NotificationCategory.STATUS_CHANGE }
        NotificationFilter.REMINDERS -> notifications.filter { it.category == NotificationCategory.ACTIVITY_REMINDER }
        NotificationFilter.IMPORTANT -> notifications.filter { it.category == NotificationCategory.IMPORTANT_INFO }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Notification Center",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Only real updates from your requests and saved activity appear here. No sample or fake alerts.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$unreadCount unread • ${notifications.size} stored locally",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row {
                        if (unreadCount > 0) {
                            TextButton(onClick = onMarkAllRead) {
                                Text("Mark all read")
                            }
                        }
                        if (notifications.isNotEmpty()) {
                            TextButton(onClick = onClearAll) {
                                Text("Clear history")
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NotificationFilter.entries.forEach { option ->
                    FilterChip(
                        selected = filter == option,
                        onClick = { filter = option },
                        label = { Text(option.label) }
                    )
                }
            }
        }

        if (reminders.isNotEmpty()) {
            item {
                Text(
                    text = "Live Reminders (from current state)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            items(reminders, key = { it.id }) { reminder ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = reminder.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = reminder.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        TextButton(onClick = { onOpenTarget(reminder.targetRoute) }) {
                            Text("Open")
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(4.dp)) }
        }

        item {
            Text(
                text = "Notification History",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (visibleNotifications.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsNone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (filter == NotificationFilter.UNREAD) {
                                "No unread notifications."
                            } else {
                                "No notifications yet."
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Status changes, quiz results, checklist milestones, and criteria updates will appear here as they happen.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(visibleNotifications, key = { it.id }) { notification ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (notification.isRead) {
                            MaterialTheme.colorScheme.surfaceVariant
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AssistChip(
                                onClick = {
                                    filter = when (notification.category) {
                                        NotificationCategory.STATUS_CHANGE -> NotificationFilter.STATUS
                                        NotificationCategory.ACTIVITY_REMINDER -> NotificationFilter.REMINDERS
                                        NotificationCategory.IMPORTANT_INFO -> NotificationFilter.IMPORTANT
                                    }
                                },
                                label = { Text(notification.category.label) }
                            )
                            Text(
                                text = notification.createdAt,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = notification.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (notification.isRead) FontWeight.Medium else FontWeight.Bold
                        )
                        Text(
                            text = notification.body,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            if (!notification.isRead) {
                                TextButton(onClick = { onMarkRead(notification.id) }) {
                                    Text("Mark read")
                                }
                            }
                            if (notification.targetRoute != null) {
                                OutlinedButton(
                                    onClick = {
                                        if (!notification.isRead) onMarkRead(notification.id)
                                        onOpenTarget(notification.targetRoute)
                                    }
                                ) {
                                    Text("Open")
                                }
                            }
                            TextButton(onClick = { onDismiss(notification.id) }) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }
        }
    }
}
