package com.needora.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.needora.app.data.model.NeedCategory
import com.needora.app.data.model.NeedItem
import com.needora.app.data.model.NeedUrgency

@Composable
fun priorityColors(urgency: NeedUrgency): Pair<Color, Color> = when (urgency) {
    NeedUrgency.URGENT ->
        MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    NeedUrgency.TODAY ->
        MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    NeedUrgency.FLEXIBLE ->
        MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
}

@Composable
fun priorityAccentColor(urgency: NeedUrgency): Color = when (urgency) {
    NeedUrgency.URGENT -> MaterialTheme.colorScheme.secondary
    NeedUrgency.TODAY -> MaterialTheme.colorScheme.primary
    NeedUrgency.FLEXIBLE -> MaterialTheme.colorScheme.onSurfaceVariant
}

fun categoryIcon(category: NeedCategory): ImageVector = when (category) {
    NeedCategory.HOME -> Icons.Outlined.Build
    NeedCategory.TECH -> Icons.Outlined.Devices
    NeedCategory.TUTORING -> Icons.AutoMirrored.Outlined.MenuBook
    NeedCategory.ERRANDS -> Icons.Outlined.LocalShipping
    NeedCategory.WELLNESS -> Icons.Outlined.SelfImprovement
    NeedCategory.CREATIVE -> Icons.Outlined.Brush
    NeedCategory.ALL -> Icons.Outlined.Build
}

@Composable
fun NeedCard(
    item: NeedItem,
    onToggleBookmark: (String) -> Unit,
    modifier: Modifier = Modifier,
    showCompleteAction: Boolean = false,
    onToggleComplete: ((String) -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val (priorityBg, priorityFg) = priorityColors(item.urgency)
    val bookmarkTint by animateColorAsState(
        targetValue = if (item.isBookmarked) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(220),
        label = "bookmarkTint"
    )
    val bookmarkScale by animateFloatAsState(
        targetValue = if (item.isBookmarked) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bookmarkScale"
    )

    NeedoraCard(
        modifier = modifier.animateContentSize(),
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
            alpha = if (item.isCompleted) 0.3f else 0.54f
        ),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NeedoraBadgePill(
                        text = item.category.label,
                        icon = categoryIcon(item.category),
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    NeedoraBadgePill(
                        text = "${item.urgency.priorityLabel} Priority",
                        containerColor = priorityBg,
                        contentColor = priorityFg,
                        bold = item.urgency == NeedUrgency.URGENT
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (showCompleteAction && onToggleComplete != null) {
                        IconButton(onClick = { onToggleComplete(item.id) }) {
                            Icon(
                                imageVector = if (item.isCompleted) {
                                    Icons.Rounded.CheckCircle
                                } else {
                                    Icons.Outlined.CheckCircle
                                },
                                contentDescription = if (item.isCompleted) {
                                    "Mark active"
                                } else {
                                    "Mark completed"
                                },
                                tint = if (item.isCompleted) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                    IconButton(onClick = { onToggleBookmark(item.id) }) {
                        Icon(
                            imageVector = if (item.isBookmarked) {
                                Icons.Rounded.Bookmark
                            } else {
                                Icons.Outlined.BookmarkBorder
                            },
                            contentDescription = if (item.isBookmarked) {
                                "Remove bookmark"
                            } else {
                                "Bookmark need"
                            },
                            tint = bookmarkTint,
                            modifier = Modifier.scale(bookmarkScale)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                color = if (item.isCompleted) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${item.neighborhood} • ${item.postedBy}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = item.budgetLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
