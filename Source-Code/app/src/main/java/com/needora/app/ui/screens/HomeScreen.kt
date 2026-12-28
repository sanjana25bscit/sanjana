package com.needora.app.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.ListAlt
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.needora.app.data.model.ActivityItem
import com.needora.app.data.model.ActivityType
import com.needora.app.data.model.NeedCategory
import com.needora.app.data.repository.AuthMode
import com.needora.app.ui.components.NeedCard
import com.needora.app.ui.theme.SplashGradientBottom
import com.needora.app.ui.theme.SplashGradientTop
import com.needora.app.ui.theme.SplashWarmAccent
import com.needora.app.viewmodel.NeedoraUiState
import java.time.LocalTime

@Composable
fun HomeScreen(
    uiState: NeedoraUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (NeedCategory) -> Unit,
    onToggleUrgentOnly: (Boolean) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onQuickPostNeed: () -> Unit,
    onQuickExplore: () -> Unit,
    onQuickRequests: () -> Unit,
    onQuickSaved: () -> Unit = {},
    onQuickUrgentBoard: () -> Unit = {},
    onQuickManage: () -> Unit = {},
    onQuickLearn: () -> Unit = {},
    onQuickActivity: () -> Unit = {},
    quizCompleted: Boolean = false,
    onOpenRequestDetails: (String) -> Unit = {}
) {
    val greeting = remember(uiState.sessionInfo, uiState.userProfile) {
        val hour = LocalTime.now().hour
        val prefix = when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
        val name = if (uiState.sessionInfo.mode == AuthMode.LOCAL_MEMBER) {
            uiState.userProfile.displayName.ifBlank { uiState.sessionInfo.displayName }
        } else {
            "Guest"
        }
        "$prefix, $name"
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Welcome hero banner
            item {
                WelcomeBanner(
                    greeting = greeting,
                    urgentCount = uiState.urgentRequestsCount,
                    openCount = uiState.openRequestsCount
                )
            }

            // Responsive relief request summary cards (2x2 on phones, 4-col on wide screens)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Relief Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    SummaryCardsGrid(
                        uiState = uiState,
                        onOpenBoard = onQuickExplore,
                        onOpenUrgentBoard = onQuickUrgentBoard,
                        onOpenRequests = onQuickRequests,
                        onOpenSaved = onQuickSaved
                    )
                }
            }

            // Quick actions
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Quick Actions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    QuickActionsRow(
                        urgentActive = uiState.urgentOnlyFilter,
                        onPostNeed = onQuickPostNeed,
                        onToggleUrgent = { onToggleUrgentOnly(!uiState.urgentOnlyFilter) },
                        onExplore = onQuickExplore,
                        onMyRequests = onQuickRequests,
                        onManage = onQuickManage,
                        onLearn = onQuickLearn,
                        onActivity = onQuickActivity,
                        quizCompleted = quizCompleted
                    )
                }
            }

            // Recent activities
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Activities",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${uiState.recentActivities.size} updates",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    RecentActivitiesCard(activities = uiState.recentActivities.take(4))
                }
            }

            // Search & category filter for Nearby Requests
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Nearby Requests (${uiState.filteredNeeds.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        placeholder = { Text("Search needs, skills, or neighborhoods") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Outlined.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Clear,
                                        contentDescription = "Clear search"
                                    )
                                }
                            }
                        }
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = uiState.urgentOnlyFilter,
                                onClick = { onToggleUrgentOnly(!uiState.urgentOnlyFilter) },
                                label = { Text("Urgent only") }
                            )
                        }
                        items(NeedCategory.entries) { category ->
                            FilterChip(
                                selected = uiState.selectedCategory == category,
                                onClick = { onSelectCategory(category) },
                                label = { Text(category.label) }
                            )
                        }
                    }
                }
            }

            if (uiState.filteredNeeds.isEmpty()) {
                item {
                    Text(
                        text = "No matching requests found. Try clearing your filter or search query.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )
                }
            } else {
                items(uiState.filteredNeeds, key = { it.id }) { item ->
                    NeedCard(
                        item = item,
                        onToggleBookmark = onToggleBookmark,
                        onClick = { onOpenRequestDetails(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeBanner(
    greeting: String,
    urgentCount: Int,
    openCount: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(SplashGradientTop, SplashGradientBottom)
                ),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = if (urgentCount > 0) {
                            "$urgentCount urgent nearby"
                        } else {
                            "$openCount open nearby"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (urgentCount > 0) SplashWarmAccent else Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.VolunteerActivism,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(26.dp)
                )
            }

            Text(
                text = greeting,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Support when it matters most. Check urgent relief requests or share how you can help today.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.88f)
            )
        }
    }
}

private data class SummaryMetric(
    val label: String,
    val value: String,
    val icon: ImageVector,
    val isUrgent: Boolean = false,
    val onClick: () -> Unit = {}
)

@Composable
private fun SummaryCardsGrid(
    uiState: NeedoraUiState,
    onOpenBoard: () -> Unit,
    onOpenUrgentBoard: () -> Unit,
    onOpenRequests: () -> Unit,
    onOpenSaved: () -> Unit
) {
    val metrics = listOf(
        SummaryMetric(
            label = "Open Needs",
            value = uiState.openRequestsCount.toString(),
            icon = Icons.Rounded.VolunteerActivism,
            onClick = onOpenBoard
        ),
        SummaryMetric(
            label = "Urgent",
            value = uiState.urgentRequestsCount.toString(),
            icon = Icons.Rounded.PriorityHigh,
            isUrgent = true,
            onClick = onOpenUrgentBoard
        ),
        SummaryMetric(
            label = "My Active",
            value = uiState.activeMyNeeds.size.toString(),
            icon = Icons.Rounded.CheckCircle,
            onClick = onOpenRequests
        ),
        SummaryMetric(
            label = "Saved",
            value = uiState.bookmarkedCount.toString(),
            icon = Icons.Rounded.Bookmark,
            onClick = onOpenSaved
        )
    )

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isWide = maxWidth >= 600.dp
        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                metrics.forEach { metric ->
                    SummaryMetricCard(metric = metric, modifier = Modifier.weight(1f))
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryMetricCard(metric = metrics[0], modifier = Modifier.weight(1f))
                    SummaryMetricCard(metric = metrics[1], modifier = Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryMetricCard(metric = metrics[2], modifier = Modifier.weight(1f))
                    SummaryMetricCard(metric = metrics[3], modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SummaryMetricCard(
    metric: SummaryMetric,
    modifier: Modifier = Modifier
) {
    val containerColor = if (metric.isUrgent) {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
    } else {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    }
    val accentColor = if (metric.isUrgent) {
        MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = modifier.clickable(onClick = metric.onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .background(accentColor.copy(alpha = 0.14f), CircleShape)
            ) {
                Icon(
                    imageVector = metric.icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = metric.value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = metric.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun QuickActionsRow(
    urgentActive: Boolean,
    onPostNeed: () -> Unit,
    onToggleUrgent: () -> Unit,
    onExplore: () -> Unit,
    onMyRequests: () -> Unit,
    onManage: () -> Unit,
    onLearn: () -> Unit,
    onActivity: () -> Unit,
    quizCompleted: Boolean
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            QuickActionButton(
                label = "Post Need",
                icon = Icons.Rounded.AddCircleOutline,
                highlighted = true,
                onClick = onPostNeed
            )
        }
        item {
            QuickActionButton(
                label = if (urgentActive) "Showing Urgent" else "Browse Urgent",
                icon = Icons.Rounded.PriorityHigh,
                highlighted = urgentActive,
                onClick = onToggleUrgent
            )
        }
        item {
            QuickActionButton(
                label = "Priority Board",
                icon = Icons.Outlined.Dashboard,
                highlighted = false,
                onClick = onExplore
            )
        }
        item {
            QuickActionButton(
                label = "My Requests",
                icon = Icons.AutoMirrored.Rounded.ListAlt,
                highlighted = false,
                onClick = onMyRequests
            )
        }
        item {
            QuickActionButton(
                label = "Manage Status",
                icon = Icons.AutoMirrored.Outlined.FactCheck,
                highlighted = false,
                onClick = onManage
            )
        }
        item {
            QuickActionButton(
                label = "Learn & Safety",
                icon = Icons.AutoMirrored.Outlined.MenuBook,
                highlighted = false,
                onClick = onLearn
            )
        }
        item {
            QuickActionButton(
                label = if (quizCompleted) "Quiz Completed" else "Activity Quiz",
                icon = Icons.Rounded.CheckCircle,
                highlighted = quizCompleted,
                onClick = onActivity
            )
        }
    }
}

@Composable
private fun QuickActionButton(
    label: String,
    icon: ImageVector,
    highlighted: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (highlighted) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
    }
    val contentColor = if (highlighted) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor
            )
        }
    }
}

@Composable
private fun RecentActivitiesCard(activities: List<ActivityItem>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            activities.forEach { activity ->
                ActivityRow(activity = activity)
            }
        }
    }
}

@Composable
private fun ActivityRow(activity: ActivityItem) {
    val (icon, tint) = when (activity.type) {
        ActivityType.URGENT -> Icons.Rounded.PriorityHigh to MaterialTheme.colorScheme.secondary
        ActivityType.SAVED -> Icons.Outlined.BookmarkBorder to MaterialTheme.colorScheme.primary
        ActivityType.COMPLETED -> Icons.Rounded.CheckCircle to MaterialTheme.colorScheme.primary
        ActivityType.POSTED -> Icons.Rounded.AddCircleOutline to MaterialTheme.colorScheme.primary
        ActivityType.UPDATE -> Icons.Rounded.Notifications to MaterialTheme.colorScheme.tertiary
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .background(tint.copy(alpha = 0.14f), CircleShape)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = activity.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = activity.subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = activity.timeLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
