package com.needora.app

import com.needora.app.data.model.NeedCategory
import com.needora.app.data.model.NeedUrgency
import com.needora.app.data.repository.NeedRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NeedRepositoryTest {

    @Test
    fun seedNeeds_returnsInitialEntries() {
        val repository = NeedRepository()
        assertTrue(repository.needs.value.isNotEmpty())
    }

    @Test
    fun addNeed_prependsNewItemMarkedAsMine() {
        val repository = NeedRepository()
        val initialCount = repository.needs.value.size

        repository.addNeed(
            title = "Water indoor plants",
            description = "Need someone for 3 days while traveling.",
            category = NeedCategory.HOME,
            neighborhood = "Indiranagar",
            budgetLabel = "₹400",
            urgency = NeedUrgency.TODAY
        )

        val updated = repository.needs.value
        assertEquals(initialCount + 1, updated.size)
        assertEquals("Water indoor plants", updated.first().title)
        assertTrue(updated.first().isMine)
        assertFalse(updated.first().isCompleted)
    }

    @Test
    fun toggleBookmark_and_toggleComplete_updateTargetItem() {
        val repository = NeedRepository()
        val target = repository.needs.value.first()
        val wasBookmarked = target.isBookmarked
        val wasCompleted = target.isCompleted

        repository.toggleBookmark(target.id)
        repository.toggleComplete(target.id)

        val after = repository.needs.value.first { it.id == target.id }
        assertEquals(!wasBookmarked, after.isBookmarked)
        assertEquals(!wasCompleted, after.isCompleted)
        assertTrue(repository.activities.value.isNotEmpty())
        assertEquals("Just now", repository.activities.value.first().timeLabel)
    }

    @Test
    fun addNeed_recordsRecentActivityEntry() {
        val repository = NeedRepository()
        val initialActivities = repository.activities.value.size

        repository.addNeed(
            title = "Deliver food kit",
            description = "Urgent grocery drop for elderly neighbor.",
            category = NeedCategory.ERRANDS,
            neighborhood = "Jayanagar",
            budgetLabel = "Volunteer",
            urgency = NeedUrgency.URGENT
        )

        assertTrue(repository.activities.value.size >= initialActivities + 1)
        assertTrue(repository.activities.value.first().title.contains("urgent", ignoreCase = true))
    }
}
