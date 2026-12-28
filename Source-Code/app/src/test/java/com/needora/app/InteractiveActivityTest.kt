package com.needora.app

import com.needora.app.data.model.ActivityCategory
import com.needora.app.data.model.ActivityLibrary
import com.needora.app.ui.navigation.NeedoraDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InteractiveActivityTest {

    @Test
    fun questions_coverAllThreeCategoriesWithValidOptions() {
        assertEquals(12, ActivityLibrary.questions.size)
        assertEquals(
            ActivityLibrary.questions.map { it.id }.toSet().size,
            ActivityLibrary.questions.size
        )
        ActivityCategory.entries.forEach { category ->
            assertEquals(
                "Expected 4 questions for ${category.label}",
                4,
                ActivityLibrary.questions.count { it.category == category }
            )
            assertEquals(4, ActivityLibrary.questionsFor(category).size)
        }
        ActivityLibrary.questions.forEach { question ->
            assertEquals(4, question.options.size)
            assertTrue(question.correctOptionIndex in question.options.indices)
            assertTrue(question.prompt.isNotBlank() && question.prompt.length <= 150)
            assertTrue(question.explanation.isNotBlank())
            assertTrue(question.options.all { it.isNotBlank() })
        }
    }

    @Test
    fun score_withNoAnswers_returnsZero() {
        val result = ActivityLibrary.score(emptyMap())
        assertEquals(0, result.correctCount)
        assertEquals(12, result.totalQuestions)
        assertEquals(0, result.percentage)
        assertFalse(result.passed)
        assertTrue(result.headline.isNotBlank())
    }

    @Test
    fun score_withAllCorrectAnswers_returnsFullMarks() {
        val answers = ActivityLibrary.questions.associate { it.id to it.correctOptionIndex }
        val result = ActivityLibrary.score(answers)

        assertEquals(12, result.correctCount)
        assertEquals(100, result.percentage)
        assertTrue(result.passed)
        assertTrue(result.categoryScores.values.all { it.correct == 4 && it.percentage == 100 })
        assertTrue(result.headline.contains("Excellent"))
    }

    @Test
    fun score_calculatesPercentageAndCategoryBreakdown() {
        val answers = ActivityLibrary.questions.associate { question ->
            val pickCorrect = when (question.category) {
                ActivityCategory.PRIORITIZATION -> true
                ActivityCategory.PREPAREDNESS -> question.id == "q5" || question.id == "q7"
                ActivityCategory.RESPONSIBLE_DECISIONS -> false
            }
            question.id to if (pickCorrect) question.correctOptionIndex else (question.correctOptionIndex + 1) % 4
        }

        val result = ActivityLibrary.score(answers)

        assertEquals(6, result.correctCount)
        assertEquals(50, result.percentage)
        assertFalse(result.passed)
        assertEquals(4, result.categoryScores[ActivityCategory.PRIORITIZATION]?.correct)
        assertEquals(2, result.categoryScores[ActivityCategory.PREPAREDNESS]?.correct)
        assertEquals(0, result.categoryScores[ActivityCategory.RESPONSIBLE_DECISIONS]?.correct)
    }

    @Test
    fun score_forSingleCategory_usesOnlyThatCategoryQuestions() {
        val answers = mapOf("q1" to ActivityLibrary.questions.first { it.id == "q1" }.correctOptionIndex)
        val result = ActivityLibrary.score(answers, ActivityCategory.PRIORITIZATION)

        assertEquals(1, result.correctCount)
        assertEquals(4, result.totalQuestions)
        assertEquals(25, result.percentage)
        assertFalse(result.passed)
        assertEquals(0, result.categoryScores[ActivityCategory.PREPAREDNESS]?.total)
        assertEquals(4, result.categoryScores[ActivityCategory.PRIORITIZATION]?.total)
    }

    @Test
    fun activityDestination_isInBottomNavigationBar() {
        assertEquals("activity", NeedoraDestination.ACTIVITY.route)
        assertEquals("Activities", NeedoraDestination.ACTIVITY.label)
        assertTrue(NeedoraDestination.ACTIVITY.showInBottomBar)
        assertEquals(10, NeedoraDestination.entries.size)
        assertEquals(5, NeedoraDestination.entries.count { it.showInBottomBar })
    }
}
