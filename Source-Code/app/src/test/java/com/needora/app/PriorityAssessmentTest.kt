package com.needora.app

import com.needora.app.data.model.NeedUrgency
import com.needora.app.data.model.PriorityAssessmentEngine
import com.needora.app.data.model.PriorityCriteriaConfig
import com.needora.app.data.model.ReviewStatus
import com.needora.app.data.repository.NeedRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PriorityAssessmentTest {

    @Test
    fun assess_scoresUrgentMedicalRequestAsHighWithTransparentBreakdown() {
        val medical = NeedRepository.seedNeeds().first { it.id == "need-4" }
        val result = PriorityAssessmentEngine.assess(medical, PriorityCriteriaConfig.DEFAULT)

        assertEquals(NeedUrgency.URGENT, result.suggestedUrgency)
        assertEquals(4, result.breakdown.size)
        assertEquals(
            result.totalWeightedPoints,
            result.breakdown.sumOf { it.weightedPoints }
        )
        assertTrue(result.scorePercent >= PriorityCriteriaConfig.DEFAULT.highThresholdPercent)
        assertTrue(result.reviewNotice.contains("human review", ignoreCase = true))
        assertTrue(result.reviewNotice.contains("never automatically denies", ignoreCase = true))
    }

    @Test
    fun assess_changesSuggestionWhenCriteriaThresholdsChange() {
        val desk = NeedRepository.seedNeeds().first { it.id == "need-2" }
        val defaultResult = PriorityAssessmentEngine.assess(desk, PriorityCriteriaConfig.DEFAULT)

        val stricter = PriorityCriteriaConfig(
            urgencyWeight = 5,
            criticalityWeight = 1,
            actionabilityWeight = 0,
            queueAttentionWeight = 0,
            highThresholdPercent = 85,
            mediumThresholdPercent = 60
        )
        val strictResult = PriorityAssessmentEngine.assess(desk, stricter)

        assertEquals(NeedUrgency.FLEXIBLE, strictResult.suggestedUrgency)
        assertTrue(strictResult.scorePercent < defaultResult.scorePercent)
    }

    @Test
    fun assess_handlesAllZeroWeightsSafely() {
        val item = NeedRepository.seedNeeds().first()
        val zeroConfig = PriorityCriteriaConfig(
            urgencyWeight = 0,
            criticalityWeight = 0,
            actionabilityWeight = 0,
            queueAttentionWeight = 0
        )
        val result = PriorityAssessmentEngine.assess(item, zeroConfig)

        assertEquals(0, result.totalWeightedPoints)
        assertEquals(0, result.maxWeightedPoints)
        assertEquals(0, result.scorePercent)
        assertEquals(NeedUrgency.FLEXIBLE, result.suggestedUrgency)
    }

    @Test
    fun recordHumanReview_marksConfirmedOrOverriddenAndLogsHistory() {
        val repo = NeedRepository()
        val target = repo.needs.value.first { it.id == "need-2" }
        val initialHistory = target.statusHistory.size

        repo.recordHumanReview(
            id = target.id,
            finalUrgency = NeedUrgency.URGENT,
            suggestedUrgency = NeedUrgency.FLEXIBLE,
            reviewerName = "Coordinator Priya",
            note = "Elderly resident needs desk set up before recovery."
        )

        val updated = repo.needs.value.first { it.id == target.id }
        assertEquals(NeedUrgency.URGENT, updated.urgency)
        assertEquals(ReviewStatus.OVERRIDDEN, updated.reviewStatus)
        assertEquals("Coordinator Priya", updated.reviewedBy)
        assertEquals(initialHistory + 1, updated.statusHistory.size)

        repo.recordHumanReview(
            id = target.id,
            finalUrgency = NeedUrgency.URGENT,
            suggestedUrgency = NeedUrgency.URGENT,
            reviewerName = "Coordinator Priya",
            note = "Confirmed."
        )
        val confirmed = repo.needs.value.first { it.id == target.id }
        assertEquals(ReviewStatus.CONFIRMED, confirmed.reviewStatus)
    }
}
