package com.needora.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PriorityHigh
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.needora.app.data.model.CriterionBreakdown
import com.needora.app.data.model.NeedItem
import com.needora.app.data.model.NeedUrgency
import com.needora.app.data.model.PriorityAssessmentEngine
import com.needora.app.data.model.PriorityCriteriaConfig
import com.needora.app.data.model.RequestStatus
import com.needora.app.data.model.ReviewStatus
import com.needora.app.data.model.StatusHistoryEntry
import com.needora.app.data.repository.NeedRepository
import com.needora.app.ui.components.priorityAccentColor
import com.needora.app.ui.components.priorityColors

@Composable
fun RequestDetailsScreen(
    item: NeedItem?,
    criteriaConfig: PriorityCriteriaConfig = PriorityCriteriaConfig.DEFAULT,
    defaultReviewerName: String = "",
    onUpdateStatus: (String, RequestStatus) -> Unit,
    onRecordHumanReview: (
        id: String,
        finalUrgency: NeedUrgency,
        suggestedUrgency: NeedUrgency,
        reviewerName: String,
        note: String
    ) -> Unit = { _, _, _, _, _ -> },
    onOpenCriteriaSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (item == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Request not found. It may have been removed.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val assessment = remember(item, criteriaConfig) {
        PriorityAssessmentEngine.assess(item, criteriaConfig)
    }
    var selectedReviewUrgency by remember(item.id, item.urgency) { mutableStateOf(item.urgency) }
    var reviewerName by remember(item.id) {
        mutableStateOf(item.reviewedBy.ifBlank { defaultReviewerName })
    }
    var reviewNote by remember(item.id) { mutableStateOf(item.reviewNote) }

    val (priorityBg, priorityFg) = priorityColors(item.urgency)
    val priorityAccent = priorityAccentColor(item.urgency)
    val (suggestedBg, suggestedFg) = priorityColors(assessment.suggestedUrgency)
    val suggestedAccent = priorityAccentColor(assessment.suggestedUrgency)
    val statusColors = statusBadgeColors(item.status)
    val reasonText = item.priorityReason.ifBlank {
        NeedRepository.defaultPriorityReason(item.urgency)
    }
    val submittedText = item.submittedDateLabel.ifBlank { "Date unavailable" }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header card: badges, title, ID
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DetailPill(
                            text = item.category.label,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        DetailPill(
                            text = "${item.urgency.priorityLabel} Priority",
                            containerColor = priorityBg,
                            contentColor = priorityFg,
                            bold = true
                        )
                        DetailPill(
                            text = item.status.label,
                            containerColor = statusColors.first,
                            contentColor = statusColors.second,
                            bold = true
                        )
                    }

                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Request ID: ${item.id.take(8).uppercase()} • ${item.reviewStatus.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Priority Reason card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = priorityAccent.copy(alpha = 0.12f)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .background(priorityAccent.copy(alpha = 0.18f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PriorityHigh,
                            contentDescription = null,
                            tint = priorityAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Priority Reason (${item.urgency.priorityLabel} • ${item.urgency.label})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = priorityAccent
                        )
                        Text(
                            text = reasonText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Transparent Priority Assessment Breakdown card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Balance,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Priority Assessment",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        DetailPill(
                            text = "Suggested: ${assessment.suggestedUrgency.priorityLabel}",
                            containerColor = suggestedBg,
                            contentColor = suggestedFg,
                            bold = true
                        )
                    }

                    // Total score meter
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        LinearProgressIndicator(
                            progress = { assessment.scorePercent / 100f },
                            color = suggestedAccent,
                            trackColor = suggestedAccent.copy(alpha = 0.16f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                        )
                        Text(
                            text = assessment.formulaExplanation,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    HorizontalDivider()

                    // Criterion-by-criterion calculation breakdown
                    assessment.breakdown.forEach { row ->
                        CriterionBreakdownRow(entry = row)
                    }

                    // Mandatory human review disclaimer
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.VerifiedUser,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = assessment.reviewNotice,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenCriteriaSettings,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Configure Assessment Criteria")
                    }
                }
            }

            // Authorized Human Review Decision panel
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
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
                        Text(
                            text = "Authorized Human Review",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        val reviewBg = when (item.reviewStatus) {
                            ReviewStatus.PENDING_REVIEW -> MaterialTheme.colorScheme.surfaceVariant
                            ReviewStatus.CONFIRMED -> MaterialTheme.colorScheme.primaryContainer
                            ReviewStatus.OVERRIDDEN -> MaterialTheme.colorScheme.secondaryContainer
                        }
                        val reviewFg = when (item.reviewStatus) {
                            ReviewStatus.PENDING_REVIEW -> MaterialTheme.colorScheme.onSurfaceVariant
                            ReviewStatus.CONFIRMED -> MaterialTheme.colorScheme.onPrimaryContainer
                            ReviewStatus.OVERRIDDEN -> MaterialTheme.colorScheme.onSecondaryContainer
                        }
                        DetailPill(
                            text = item.reviewStatus.label,
                            containerColor = reviewBg,
                            contentColor = reviewFg
                        )
                    }

                    val reviewOptions = listOf(
                        NeedUrgency.URGENT,
                        NeedUrgency.TODAY,
                        NeedUrgency.FLEXIBLE
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        reviewOptions.forEachIndexed { index, urgency ->
                            SegmentedButton(
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = reviewOptions.size
                                ),
                                selected = selectedReviewUrgency == urgency,
                                onClick = { selectedReviewUrgency = urgency },
                                label = { Text(urgency.priorityLabel) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = reviewerName,
                        onValueChange = { reviewerName = it },
                        label = { Text("Authorized reviewer name") },
                        placeholder = { Text("e.g., Coordinator Priya") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = reviewNote,
                        onValueChange = { reviewNote = it },
                        label = { Text("Review rationale (optional)") },
                        placeholder = { Text("Document why priority was confirmed or adjusted.") },
                        minLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onRecordHumanReview(
                                item.id,
                                selectedReviewUrgency,
                                assessment.suggestedUrgency,
                                reviewerName,
                                reviewNote
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (selectedReviewUrgency == assessment.suggestedUrgency) {
                                "Confirm ${selectedReviewUrgency.priorityLabel} Priority"
                            } else {
                                "Adjust to ${selectedReviewUrgency.priorityLabel} Priority"
                            }
                        )
                    }
                }
            }

            // Complete Request Information card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Request Information",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider()
                    DetailInfoRow(
                        icon = Icons.Outlined.Person,
                        label = "Requester",
                        value = item.postedBy
                    )
                    DetailInfoRow(
                        icon = Icons.Outlined.LocationOn,
                        label = "Location",
                        value = item.neighborhood
                    )
                    DetailInfoRow(
                        icon = Icons.Outlined.AccountBalanceWallet,
                        label = "Support / Budget",
                        value = item.budgetLabel
                    )
                    DetailInfoRow(
                        icon = Icons.Outlined.CalendarToday,
                        label = "Submitted Date",
                        value = submittedText
                    )
                }
            }

            // Update Current Status card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Current Status",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        RequestStatus.entries.forEachIndexed { index, status ->
                            SegmentedButton(
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = RequestStatus.entries.size
                                ),
                                selected = item.status == status,
                                onClick = { onUpdateStatus(item.id, status) },
                                label = {
                                    Text(
                                        text = when (status) {
                                            RequestStatus.IN_PROGRESS -> "Active"
                                            else -> status.label
                                        }
                                    )
                                }
                            )
                        }
                    }
                    Text(
                        text = "Changing status immediately updates the timeline below and records the activity on the dashboard.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Status History Timeline
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                            text = "Status History (${item.statusHistory.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (item.statusHistory.isEmpty()) {
                        Text(
                            text = "No status updates recorded yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column {
                            item.statusHistory.forEachIndexed { index, entry ->
                                StatusTimelineRow(
                                    entry = entry,
                                    isFirst = index == 0,
                                    isLast = index == item.statusHistory.lastIndex
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CriterionBreakdownRow(entry: CriterionBreakdown) {
    val ratio = if (entry.maxWeightedPoints <= 0) {
        0f
    } else {
        entry.weightedPoints.toFloat() / entry.maxWeightedPoints.toFloat()
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = entry.criterion,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${entry.rawScore} × ${entry.weight} = ${entry.weightedPoints}/${entry.maxWeightedPoints}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Text(
            text = entry.inputSummary,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LinearProgressIndicator(
            progress = { ratio },
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
        )
    }
}

@Composable
private fun DetailInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun StatusTimelineRow(
    entry: StatusHistoryEntry,
    isFirst: Boolean,
    isLast: Boolean
) {
    val (accentColor, icon) = when (entry.status) {
        RequestStatus.OPEN -> MaterialTheme.colorScheme.primary to Icons.Rounded.RadioButtonUnchecked
        RequestStatus.IN_PROGRESS -> MaterialTheme.colorScheme.secondary to Icons.Rounded.PendingActions
        RequestStatus.COMPLETED -> MaterialTheme.colorScheme.primary to Icons.Rounded.CheckCircle
    }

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
                    imageVector = icon,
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
        }
    }
}

@Composable
private fun DetailPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    bold: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = containerColor
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Medium,
            color = contentColor
        )
    }
}

@Composable
private fun statusBadgeColors(status: RequestStatus): Pair<Color, Color> = when (status) {
    RequestStatus.OPEN ->
        MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    RequestStatus.IN_PROGRESS ->
        MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    RequestStatus.COMPLETED ->
        MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
}
