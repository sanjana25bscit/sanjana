package com.needora.app

import com.needora.app.data.model.ActivityCategory
import com.needora.app.data.model.ActivityCompletionStatus
import com.needora.app.data.model.ActivityLibrary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizResultTest {

    @Test
    fun buildAttempt_populatesReviewsWithSelectedAndCorrectAnswers() {
        val answers = mapOf(
            "q1" to ActivityLibrary.questions.first { it.id == "q1" }.correctOptionIndex,
            "q2" to (ActivityLibrary.questions.first { it.id == "q2" }.correctOptionIndex + 1) % 4
        )
        val attempt = ActivityLibrary.buildAttempt(
            answers = answers,
            category = ActivityCategory.PRIORITIZATION,
            completedAt = "2026-12-28 19:40"
        )

        assertTrue(attempt.isFinalized)
        assertEquals("2026-12-28 19:40", attempt.completedAt)
        assertEquals(4, attempt.reviews.size)
        assertEquals(2, attempt.answers.size)
        assertEquals(1, attempt.result.correctCount)
        assertEquals(25, attempt.result.percentage)

        val first = attempt.reviews.first { it.question.id == "q1" }
        assertTrue(first.isCorrect)
        assertEquals(first.question.options[first.question.correctOptionIndex], first.correctAnswer)
        assertEquals(first.correctAnswer, first.selectedAnswer)

        val second = attempt.reviews.first { it.question.id == "q2" }
        assertFalse(second.isCorrect)
        assertEquals(answers["q2"], second.selectedOptionIndex)
        assertEquals(second.question.options[answers["q2"]!!], second.selectedAnswer)
    }

    @Test
    fun completionStatus_reflectsProgressPassAndPractice() {
        val notStarted = ActivityLibrary.buildAttempt(emptyMap(), isFinalized = false)
        assertEquals(ActivityCompletionStatus.NOT_STARTED, notStarted.completionStatus)

        val inProgress = ActivityLibrary.buildAttempt(mapOf("q1" to 0), isFinalized = false)
        assertEquals(ActivityCompletionStatus.IN_PROGRESS, inProgress.completionStatus)

        val allCorrect = ActivityLibrary.questions.associate { it.id to it.correctOptionIndex }
        val passed = ActivityLibrary.buildAttempt(allCorrect)
        assertEquals(ActivityCompletionStatus.COMPLETED_PASSED, passed.completionStatus)
        assertTrue(passed.result.passed)

        val allWrong = ActivityLibrary.questions.associate { it.id to (it.correctOptionIndex + 1) % 4 }
        val practice = ActivityLibrary.buildAttempt(allWrong)
        assertEquals(ActivityCompletionStatus.COMPLETED_PRACTICE, practice.completionStatus)
        assertFalse(practice.result.passed)
        assertEquals(0, practice.result.correctCount)
    }

    @Test
    fun answerEncoding_roundTripsWithoutLoss() {
        val answers = mapOf("q12" to 2, "q1" to 0, "q7" to 1)
        val encoded = ActivityLibrary.encodeAnswers(answers)
        assertEquals("q1:0|q12:2|q7:1", encoded)
        assertEquals(answers, ActivityLibrary.decodeAnswers(encoded))
        assertEquals(emptyMap<String, Int>(), ActivityLibrary.decodeAnswers(""))
        assertEquals(mapOf("q5" to 3), ActivityLibrary.decodeAnswers("bad|q5:3|q6:x"))
    }

    @Test
    fun persistedAttempt_rebuildsSameScoreAndReviews() {
        val answers = ActivityLibrary.questions.associate { it.id to it.correctOptionIndex }
        val original = ActivityLibrary.buildAttempt(answers, completedAt = "2026-12-28 19:40")
        val reloaded = ActivityLibrary.buildAttempt(
            answers = ActivityLibrary.decodeAnswers(ActivityLibrary.encodeAnswers(original.answers)),
            category = original.category,
            completedAt = original.completedAt
        )

        assertEquals(original.result.percentage, reloaded.result.percentage)
        assertEquals(original.result.correctCount, reloaded.result.correctCount)
        assertEquals(original.reviews.map { it.correctAnswer }, reloaded.reviews.map { it.correctAnswer })
        assertEquals(original.completionStatus, reloaded.completionStatus)
    }
}
