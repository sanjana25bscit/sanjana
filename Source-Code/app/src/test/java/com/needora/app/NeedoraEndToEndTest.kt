package com.needora.app

import com.needora.app.data.model.ActivityCategory
import com.needora.app.data.model.ActivityLibrary
import com.needora.app.data.model.NeedCategory
import com.needora.app.data.model.NeedSortOption
import com.needora.app.data.model.NeedUrgency
import com.needora.app.data.model.PriorityAssessmentEngine
import com.needora.app.data.model.PriorityCriteriaConfig
import com.needora.app.data.model.ProfileValidation
import com.needora.app.data.model.RequestStatus
import com.needora.app.data.model.RequestStatusFlow
import com.needora.app.data.model.ReviewStatus
import com.needora.app.data.repository.NeedRepository
import com.needora.app.data.repository.SavedProgressRepository
import com.needora.app.data.repository.toCachedEntity
import com.needora.app.data.repository.toNeedItem
import com.needora.app.ui.screens.AuthValidation
import com.needora.app.ui.screens.RequestValidation
import com.needora.app.viewmodel.NeedoraUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NeedoraEndToEndTest {

    @Test
    fun allForms_validateRejectInvalidAndAcceptValidInputs() {
        assertFalse(AuthValidation.validateLogin("bad", "123").isValid)
        assertTrue(AuthValidation.validateLogin("sanjana@needora.app", "Relief2026").isValid)

        assertFalse(AuthValidation.validateRegister("S", "bad", "weak", "mismatch").isValid)
        assertTrue(AuthValidation.validateRegister("Sanjana", "sanjana@needora.app", "Relief2026", "Relief2026").isValid)

        assertFalse(RequestValidation.validate("", "ab", NeedCategory.ALL, "short").isValid)
        assertTrue(
            RequestValidation.validate(
                requesterName = "Sanjana R",
                location = "Jayanagar 4th Block",
                category = NeedCategory.ERRANDS,
                description = "Pick up essential medicines before 7 PM from central clinic."
            ).isValid
        )

        assertFalse(ProfileValidation.validate("A", "bad-mail", "123", "x".repeat(200)).isValid)
        assertTrue(ProfileValidation.validate("Sanjana R", "sanjana@needora.app", "+91 9876543210", "Ready to help").isValid)
    }

    @Test
    fun submissionPrioritizationStatusAndPersistence_workEndToEnd() {
        val repo = NeedRepository()
        val initialSize = repo.needs.value.size

        repo.addNeed(
            title = "Urgent medicine delivery",
            description = "Need insulin prescription delivered safely from clinic pharmacy before evening.",
            category = NeedCategory.ERRANDS,
            neighborhood = "Malleshwaram",
            budgetLabel = "Volunteer",
            urgency = NeedUrgency.URGENT,
            requesterName = "Sanjana"
        )
        assertEquals(initialSize + 1, repo.needs.value.size)

        val submitted = repo.needs.value.first()
        assertEquals(RequestStatus.PENDING, submitted.status)
        assertEquals("High", submitted.urgency.priorityLabel)
        assertEquals(1, submitted.statusHistory.size)

        // Transparent priority assessment
        val assessment = PriorityAssessmentEngine.assess(submitted, PriorityCriteriaConfig.DEFAULT)
        assertEquals(NeedUrgency.URGENT, assessment.suggestedUrgency)
        assertTrue(assessment.reviewNotice.contains("human review", ignoreCase = true))

        // Authorized human review adjustment + confirmation
        repo.recordHumanReview(
            id = submitted.id,
            finalUrgency = NeedUrgency.TODAY,
            suggestedUrgency = assessment.suggestedUrgency,
            reviewerName = "Coordinator Asha",
            note = "Clinic extended pickup hours to tomorrow morning."
        )
        val reviewed = repo.needs.value.first { it.id == submitted.id }
        assertEquals(ReviewStatus.OVERRIDDEN, reviewed.reviewStatus)
        assertEquals(NeedUrgency.TODAY, reviewed.urgency)

        // Full 4-step status workflow + no-op guard on repeated status
        assertEquals(RequestStatus.UNDER_REVIEW, RequestStatusFlow.nextStatus(reviewed.status))
        repo.updateStatus(submitted.id, RequestStatus.UNDER_REVIEW, "Review begun", "Coordinator Asha")
        val historyAfterReview = repo.needs.value.first { it.id == submitted.id }.statusHistory.size
        repo.updateStatus(submitted.id, RequestStatus.UNDER_REVIEW, "Duplicate", "Coordinator Asha")
        assertEquals(historyAfterReview, repo.needs.value.first { it.id == submitted.id }.statusHistory.size)

        repo.updateStatus(submitted.id, RequestStatus.APPROVED, "Helper confirmed", "Coordinator Asha")
        repo.updateStatus(submitted.id, RequestStatus.COMPLETED, "Delivered", "Coordinator Asha")
        assertNull(RequestStatusFlow.nextStatus(RequestStatus.COMPLETED))

        // Bookmark + Room cache round-trip
        repo.toggleBookmark(submitted.id)
        val finalItem = repo.needs.value.first { it.id == submitted.id }
        val roundTripped = finalItem.toCachedEntity(123456L).toNeedItem()
        assertEquals(finalItem, roundTripped)

        // Prioritization board filtering & sorting include completed when enabled
        val boardState = NeedoraUiState(
            allNeeds = repo.needs.value,
            boardSortOption = NeedSortOption.PRIORITY_HIGH_LOW,
            boardIncludeCompleted = false
        )
        assertTrue(boardState.boardNeeds.none { it.id == submitted.id })
        assertTrue(boardState.copy(boardIncludeCompleted = true).boardNeeds.any { it.id == submitted.id })
    }

    @Test
    fun quizScoringAnswerEncodingAndChecklistPersistence_workAccurately() {
        val questions = ActivityLibrary.questionsFor(ActivityCategory.PREPAREDNESS)
        val allRight = questions.associate { it.id to it.correctOptionIndex }
        val attempt = ActivityLibrary.buildAttempt(
            answers = allRight,
            category = ActivityCategory.PREPAREDNESS,
            completedAt = "2026-12-28 22:10",
            isFinalized = true
        )
        assertEquals(100, attempt.result.percentage)
        assertTrue(attempt.result.passed)
        assertEquals(questions.size, attempt.reviews.count { it.isCorrect })

        val encoded = ActivityLibrary.encodeAnswers(attempt.answers)
        assertEquals(allRight, ActivityLibrary.decodeAnswers(encoded))

        // Out-of-range answer index is handled safely without crashing
        val invalidAttempt = ActivityLibrary.buildAttempt(
            answers = mapOf(questions.first().id to 99),
            category = ActivityCategory.PREPAREDNESS,
            isFinalized = true
        )
        assertNull(invalidAttempt.reviews.first().selectedAnswer)
        assertFalse(invalidAttempt.reviews.first().isCorrect)
        assertFalse(invalidAttempt.result.passed)

        // Checklist encoding round-trip
        val steps = setOf("Water", "First aid", "Torch")
        val decodedSteps = SavedProgressRepository.decodeChecklist(
            SavedProgressRepository.encodeChecklist(steps)
        )
        assertEquals(steps, decodedSteps)
    }
}
