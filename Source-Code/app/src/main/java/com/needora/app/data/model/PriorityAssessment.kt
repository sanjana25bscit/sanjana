package com.needora.app.data.model

import kotlin.math.roundToInt

enum class ReviewStatus(val label: String) {
    PENDING_REVIEW("Pending Human Review"),
    CONFIRMED("Confirmed by Reviewer"),
    OVERRIDDEN("Adjusted by Reviewer")
}

data class PriorityCriteriaConfig(
    val urgencyWeight: Int = 3,
    val criticalityWeight: Int = 3,
    val actionabilityWeight: Int = 2,
    val queueAttentionWeight: Int = 1,
    val highThresholdPercent: Int = 75,
    val mediumThresholdPercent: Int = 45
) {
    fun normalized(): PriorityCriteriaConfig {
        val safeMedium = mediumThresholdPercent.coerceIn(15, 80)
        val safeHigh = highThresholdPercent.coerceIn(safeMedium + 10, 95)
        return copy(
            urgencyWeight = urgencyWeight.coerceIn(0, 5),
            criticalityWeight = criticalityWeight.coerceIn(0, 5),
            actionabilityWeight = actionabilityWeight.coerceIn(0, 5),
            queueAttentionWeight = queueAttentionWeight.coerceIn(0, 5),
            highThresholdPercent = safeHigh,
            mediumThresholdPercent = safeMedium
        )
    }

    companion object {
        val DEFAULT = PriorityCriteriaConfig()
    }
}

data class CriterionBreakdown(
    val criterion: String,
    val inputSummary: String,
    val rawScore: Int,
    val maxRawScore: Int,
    val weight: Int,
    val weightedPoints: Int,
    val maxWeightedPoints: Int
)

data class PriorityAssessmentResult(
    val suggestedUrgency: NeedUrgency,
    val totalWeightedPoints: Int,
    val maxWeightedPoints: Int,
    val scorePercent: Int,
    val breakdown: List<CriterionBreakdown>,
    val formulaExplanation: String,
    val reviewNotice: String
)

object PriorityAssessmentEngine {

    const val REVIEW_NOTICE =
        "Advisory suggestion only. Final prioritization and assistance decisions require authorized human review. This system never automatically denies or guarantees assistance."

    private val highCriticalityKeywords = listOf(
        "medicine", "medical", "pharmacy", "prescription", "clinic",
        "hospital", "insulin", "urgent", "emergency", "health", "safety",
        "food", "water", "shelter", "elderly"
    )

    fun assess(
        item: NeedItem,
        rawConfig: PriorityCriteriaConfig = PriorityCriteriaConfig.DEFAULT
    ): PriorityAssessmentResult {
        val config = rawConfig.normalized()

        // 1. Time Sensitivity (1–3)
        val urgencyRaw = item.urgency.priorityRank
        val urgencySummary = when (item.urgency) {
            NeedUrgency.URGENT -> "Marked Urgent (time-critical)"
            NeedUrgency.TODAY -> "Marked Today (same-day target)"
            NeedUrgency.FLEXIBLE -> "Marked Flexible (no tight deadline)"
        }

        // 2. Need Criticality (category + transparent keyword cues, 1–3)
        val combinedText = "${item.title} ${item.description}".lowercase()
        val matchedKeywords = highCriticalityKeywords.filter { combinedText.contains(it) }
        val (criticalityRaw, criticalitySummary) = when {
            matchedKeywords.isNotEmpty() -> {
                3 to "Essential/safety cues matched: ${matchedKeywords.take(3).joinToString(", ")}"
            }
            item.category == NeedCategory.ERRANDS ||
                item.category == NeedCategory.WELLNESS ||
                item.category == NeedCategory.HOME ||
                item.category == NeedCategory.TECH -> {
                2 to "Standard support category (${item.category.label})"
            }
            else -> {
                1 to "General enrichment category (${item.category.label})"
            }
        }

        // 3. Detail & Actionability (description + location readiness, 1–3)
        val descLen = item.description.trim().length
        val hasLocation = item.neighborhood.trim().length >= 3
        val (actionabilityRaw, actionabilitySummary) = when {
            descLen >= 50 && hasLocation -> 3 to "Clear description (${descLen} chars) & location provided"
            descLen >= 20 && hasLocation -> 2 to "Basic details (${descLen} chars) & location provided"
            else -> 1 to "Brief details — reviewer may request clarification"
        }

        // 4. Queue Attention (status in the request lifecycle, 1–3)
        val (queueRaw, queueSummary) = when {
            item.status == RequestStatus.PENDING && item.submittedDateLabel.isNotBlank() ->
                3 to "Pending and awaiting coordinator review (submitted ${item.submittedDateLabel})"
            item.status == RequestStatus.PENDING ->
                2 to "Pending request awaiting review"
            item.status == RequestStatus.UNDER_REVIEW ->
                2 to "Under Review — coordinator assessment in progress"
            item.status == RequestStatus.APPROVED ->
                1 to "Approved — helper coordination underway"
            else ->
                1 to "Completed — retained for record transparency"
        }

        val breakdown = listOf(
            CriterionBreakdown(
                criterion = "Time Sensitivity",
                inputSummary = urgencySummary,
                rawScore = urgencyRaw,
                maxRawScore = 3,
                weight = config.urgencyWeight,
                weightedPoints = urgencyRaw * config.urgencyWeight,
                maxWeightedPoints = 3 * config.urgencyWeight
            ),
            CriterionBreakdown(
                criterion = "Need Criticality",
                inputSummary = criticalitySummary,
                rawScore = criticalityRaw,
                maxRawScore = 3,
                weight = config.criticalityWeight,
                weightedPoints = criticalityRaw * config.criticalityWeight,
                maxWeightedPoints = 3 * config.criticalityWeight
            ),
            CriterionBreakdown(
                criterion = "Detail & Actionability",
                inputSummary = actionabilitySummary,
                rawScore = actionabilityRaw,
                maxRawScore = 3,
                weight = config.actionabilityWeight,
                weightedPoints = actionabilityRaw * config.actionabilityWeight,
                maxWeightedPoints = 3 * config.actionabilityWeight
            ),
            CriterionBreakdown(
                criterion = "Queue Attention",
                inputSummary = queueSummary,
                rawScore = queueRaw,
                maxRawScore = 3,
                weight = config.queueAttentionWeight,
                weightedPoints = queueRaw * config.queueAttentionWeight,
                maxWeightedPoints = 3 * config.queueAttentionWeight
            )
        )

        val totalPoints = breakdown.sumOf { it.weightedPoints }
        val maxPoints = breakdown.sumOf { it.maxWeightedPoints }
        val scorePercent = if (maxPoints <= 0) {
            0
        } else {
            ((totalPoints.toDouble() / maxPoints.toDouble()) * 100.0).roundToInt()
        }

        val suggestedUrgency = when {
            scorePercent >= config.highThresholdPercent -> NeedUrgency.URGENT
            scorePercent >= config.mediumThresholdPercent -> NeedUrgency.TODAY
            else -> NeedUrgency.FLEXIBLE
        }

        val comparisonText = when (suggestedUrgency) {
            NeedUrgency.URGENT -> "$scorePercent% ≥ ${config.highThresholdPercent}% (High threshold)"
            NeedUrgency.TODAY -> "$scorePercent% ≥ ${config.mediumThresholdPercent}% and < ${config.highThresholdPercent}% (Medium range)"
            NeedUrgency.FLEXIBLE -> "$scorePercent% < ${config.mediumThresholdPercent}% (Low range)"
        }

        val explanation = if (maxPoints <= 0) {
            "All criteria weights are set to 0. Score defaults to 0% until at least one weight is enabled; reviewer sets priority directly."
        } else {
            "$totalPoints / $maxPoints weighted pts ($comparisonText) → Suggested: ${suggestedUrgency.priorityLabel} Priority."
        }

        return PriorityAssessmentResult(
            suggestedUrgency = suggestedUrgency,
            totalWeightedPoints = totalPoints,
            maxWeightedPoints = maxPoints,
            scorePercent = scorePercent,
            breakdown = breakdown,
            formulaExplanation = explanation,
            reviewNotice = REVIEW_NOTICE
        )
    }
}
