package com.needora.app

import com.needora.app.data.model.AwarenessLibrary
import com.needora.app.data.model.AwarenessTopic
import com.needora.app.ui.navigation.NeedoraDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AwarenessContentTest {

    @Test
    fun library_coversAllFourCoreTopicsInOrder() {
        assertEquals(
            listOf(
                AwarenessTopic.PREPAREDNESS,
                AwarenessTopic.RELIEF_PROCEDURES,
                AwarenessTopic.SAFETY,
                AwarenessTopic.RESPONSIBLE_ACTIONS
            ),
            AwarenessLibrary.lessons.map { it.topic }
        )
        assertEquals(
            AwarenessTopic.entries.map { it.label }.toSet(),
            AwarenessLibrary.lessons.map { it.topic.label }.toSet()
        )
    }

    @Test
    fun everyLesson_hasSectionsChecklistAndRememberNote() {
        AwarenessLibrary.lessons.forEach { lesson ->
            assertTrue(lesson.intro.isNotBlank())
            assertTrue(lesson.sections.size >= 2)
            assertTrue(lesson.sections.all { it.heading.isNotBlank() && it.points.isNotEmpty() })
            assertTrue(lesson.checklist.size >= 3)
            assertTrue(lesson.remember.isNotBlank())
            assertEquals(lesson, AwarenessLibrary.lessonFor(lesson.topic))
        }
    }

    @Test
    fun wording_staysShortAndEasyToRead() {
        val allLines = AwarenessLibrary.lessons.flatMap { lesson ->
            listOf(lesson.intro) +
                lesson.sections.flatMap { it.points } +
                lesson.checklist +
                listOf(lesson.remember) +
                AwarenessLibrary.quickSafetyTips
        }
        assertTrue(allLines.size >= 40)
        assertTrue(allLines.all { it.length <= 110 })
        val avgWords = allLines
            .flatMap { it.split(Regex("\\s+")).filter { word -> word.isNotBlank() } }
            .size
            .toDouble() / allLines.size.toDouble()
        assertTrue("Average words per line was $avgWords", avgWords <= 14.0)
    }

    @Test
    fun content_includesActionableKeywords() {
        val fullText = buildString {
            AwarenessLibrary.lessons.forEach { lesson ->
                append(lesson.topic.label).append(' ')
                append(lesson.intro).append(' ')
                lesson.sections.forEach { section ->
                    append(section.heading).append(' ')
                    section.points.forEach { append(it).append(' ') }
                }
                lesson.checklist.forEach { append(it).append(' ') }
                append(lesson.remember).append(' ')
            }
            AwarenessLibrary.quickSafetyTips.forEach { append(it).append(' ') }
            append(AwarenessLibrary.EMERGENCY_NUMBER_NOTE).append(' ')
            append(AwarenessLibrary.HELPER_NOTE)
        }

        listOf(
            "water", "medicine", "meeting place",
            "Pending", "Under Review", "Approved", "Completed", "Status History",
            "higher ground", "Drop, Cover", "stairs",
            "rumors", "privacy", "Urgent", "112"
        ).forEach { keyword ->
            assertTrue("Missing keyword: $keyword", fullText.contains(keyword, ignoreCase = true))
        }
    }

    @Test
    fun learnDestination_isInDrawerButOutOfBottomBar() {
        assertEquals("learn", NeedoraDestination.LEARN.route)
        assertFalse(NeedoraDestination.LEARN.showInBottomBar)
        assertEquals(5, NeedoraDestination.entries.count { it.showInBottomBar })
        assertTrue(NeedoraDestination.entries.contains(NeedoraDestination.LEARN))
    }
}
