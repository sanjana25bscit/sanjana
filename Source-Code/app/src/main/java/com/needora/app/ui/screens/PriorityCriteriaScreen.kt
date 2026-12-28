package com.needora.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.needora.app.data.model.NeedItem
import com.needora.app.data.model.PriorityAssessmentEngine
import com.needora.app.data.model.PriorityCriteriaConfig
import com.needora.app.ui.components.priorityAccentColor
import com.needora.app.ui.components.priorityColors

@Composable
fun PriorityCriteriaScreen(
    config: PriorityCriteriaConfig,
    sampleRequests: List<NeedItem>,
    onUpdateConfig: (PriorityCriteriaConfig) -> Unit,
    onResetConfig: () -> Unit,
    onOpenRequestDetails: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val safeConfig = config.normalized()
    val maxPossible = (safeConfig.urgencyWeight +
        safeConfig.criticalityWeight +
        safeConfig.actionabilityWeight +
        safeConfig.queueAttentionWeight) * 3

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
            // Honest governance banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Human-in-the-Loop Governance",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = PriorityAssessmentEngine.REVIEW_NOTICE,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // Weights card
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
                            imageVector = Icons.Outlined.Balance,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Configurable Assessment Weights (0–5)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = "Each criterion is scored 1–3, multiplied by its weight, and summed against $maxPossible max points.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    WeightSliderRow(
                        label = "Time Sensitivity",
                        description = "Urgent (3), Today (2), Flexible (1)",
                        value = safeConfig.urgencyWeight,
                        onValueChange = { onUpdateConfig(safeConfig.copy(urgencyWeight = it)) }
                    )
                    WeightSliderRow(
                        label = "Need Criticality",
                        description = "Safety/medical cues (3), standard category (2), general (1)",
                        value = safeConfig.criticalityWeight,
                        onValueChange = { onUpdateConfig(safeConfig.copy(criticalityWeight = it)) }
                    )
                    WeightSliderRow(
                        label = "Detail & Actionability",
                        description = "Clear description & area readiness (1–3)",
                        value = safeConfig.actionabilityWeight,
                        onValueChange = { onUpdateConfig(safeConfig.copy(actionabilityWeight = it)) }
                    )
                    WeightSliderRow(
                        label = "Queue Attention",
                        description = "Open unassigned requests receive higher review focus (1–3)",
                        value = safeConfig.queueAttentionWeight,
                        onValueChange = { onUpdateConfig(safeConfig.copy(queueAttentionWeight = it)) }
                    )
                }
            }

            // Thresholds card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Suggested Priority Thresholds",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    ThresholdSliderRow(
                        label = "Suggested High Priority",
                        valuePercent = safeConfig.highThresholdPercent,
                        valueRange = (safeConfig.mediumThresholdPercent + 10).toFloat()..95f,
                        hint = "Scores ≥ ${safeConfig.highThresholdPercent}% suggest High",
                        onValueChange = { onUpdateConfig(safeConfig.copy(highThresholdPercent = it)) }
                    )
                    ThresholdSliderRow(
                        label = "Suggested Medium Priority",
                        valuePercent = safeConfig.mediumThresholdPercent,
                        valueRange = 15f..(safeConfig.highThresholdPercent - 10).toFloat(),
                        hint = "Scores ${safeConfig.mediumThresholdPercent}%–${safeConfig.highThresholdPercent - 1}% suggest Medium; below ${safeConfig.mediumThresholdPercent}% suggests Low",
                        onValueChange = { onUpdateConfig(safeConfig.copy(mediumThresholdPercent = it)) }
                    )

                    OutlinedButton(
                        onClick = onResetConfig,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Reset Criteria to Defaults")
                    }
                }
            }

            // Live transparent preview on current requests
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Live Assessment Preview (${sampleRequests.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Tap any request to inspect its full step-by-step score calculation and record human review.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    sampleRequests.forEachIndexed { index, item ->
                        val result = PriorityAssessmentEngine.assess(item, safeConfig)
                        val (bg, fg) = priorityColors(result.suggestedUrgency)
                        val accent = priorityAccentColor(result.suggestedUrgency)

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenRequestDetails(item.id) }
                                .padding(vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(color = bg, shape = RoundedCornerShape(999.dp)) {
                                    Text(
                                        text = "Suggested: ${result.suggestedUrgency.priorityLabel}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = fg,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            LinearProgressIndicator(
                                progress = { result.scorePercent / 100f },
                                color = accent,
                                trackColor = accent.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                            )
                            Text(
                                text = "${result.totalWeightedPoints}/${result.maxWeightedPoints} pts (${result.scorePercent}%) • Current review: ${item.reviewStatus.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (index < sampleRequests.lastIndex) {
                            HorizontalDivider()
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun WeightSliderRow(
    label: String,
    description: String,
    value: Int,
    onValueChange: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilledTonalIconButton(
                    onClick = { onValueChange((value - 1).coerceAtLeast(0)) },
                    enabled = value > 0,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Decrease $label weight",
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                FilledTonalIconButton(
                    onClick = { onValueChange((value + 1).coerceAtMost(5)) },
                    enabled = value < 5,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Increase $label weight",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        LinearProgressIndicator(
            progress = { value / 5f },
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
        )
    }
}

@Composable
private fun ThresholdSliderRow(
    label: String,
    valuePercent: Int,
    valueRange: ClosedFloatingPointRange<Float>,
    hint: String,
    onValueChange: (Int) -> Unit
) {
    val minValue = valueRange.start.toInt()
    val maxValue = valueRange.endInclusive.toInt()
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = hint,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilledTonalIconButton(
                    onClick = { onValueChange((valuePercent - 5).coerceAtLeast(minValue)) },
                    enabled = valuePercent > minValue,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Decrease $label threshold",
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "$valuePercent%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                FilledTonalIconButton(
                    onClick = { onValueChange((valuePercent + 5).coerceAtMost(maxValue)) },
                    enabled = valuePercent < maxValue,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Increase $label threshold",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        LinearProgressIndicator(
            progress = { valuePercent / 100f },
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
        )
    }
}
