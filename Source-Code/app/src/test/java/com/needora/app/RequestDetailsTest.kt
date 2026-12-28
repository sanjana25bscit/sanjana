package com.needora.app

import com.needora.app.data.model.NeedCategory
import com.needora.app.data.model.NeedUrgency
import com.needora.app.data.model.RequestStatus
import com.needora.app.data.repository.NeedRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RequestDetailsTest {

    @Test
    fun seedNeeds_includeMetadataPriorityReasonAndHistory() {
        val repository = NeedRepository()
        repository.needs.value.forEach { item ->
            assertTrue(item.submittedDateLabel.isNotBlank())
            assertTrue(item.priorityReason.isNotBlank())
            assertTrue(item.statusHistory.isNotEmpty())
        }
    }

    @Test
    fun updateStatus_recordsHistoryAndSyncsCompletion() {
        val repository = NeedRepository()
        val target = repository.needs.value.first { it.id == "need-2" }
        val initialHistorySize = target.statusHistory.size

        repository.updateStatus(target.id, RequestStatus.IN_PROGRESS, "Helper accepted request.")
        val inProgress = repository.needs.value.first { it.id == target.id }
        assertEquals(RequestStatus.IN_PROGRESS, inProgress.status)
        assertFalse(inProgress.isCompleted)
        assertEquals(initialHistorySize + 1, inProgress.statusHistory.size)
        assertEquals("Helper accepted request.", inProgress.statusHistory.first().note)

        repository.updateStatus(target.id, RequestStatus.COMPLETED)
        val completed = repository.needs.value.first { it.id == target.id }
        assertEquals(RequestStatus.COMPLETED, completed.status)
        assertTrue(completed.isCompleted)
        assertEquals(initialHistorySize + 2, completed.statusHistory.size)
    }

    @Test
    fun addNeed_initializesStatusHistorySubmittedDateAndPriorityReason() {
        val repository = NeedRepository()
        repository.addNeed(
            title = "Deliver water bottles",
            description = "Two crates needed for community center visitors.",
            category = NeedCategory.ERRANDS,
            neighborhood = "Malleshwaram",
            budgetLabel = "Volunteer",
            urgency = NeedUrgency.URGENT,
            requesterName = "Sanjana"
        )

        val created = repository.needs.value.first()
        assertEquals(RequestStatus.OPEN, created.status)
        assertTrue(created.submittedDateLabel.isNotBlank())
        assertTrue(created.priorityReason.contains("High Priority"))
        assertEquals(1, created.statusHistory.size)
        assertEquals(RequestStatus.OPEN, created.statusHistory.first().status)
    }
}
