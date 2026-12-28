package com.needora.app

import com.needora.app.data.model.RequestStatus
import com.needora.app.data.model.RequestStatusFlow
import com.needora.app.data.repository.NeedRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RequestManagementTest {

    @Test
    fun statusFlow_definesPendingToCompletedLifecycle() {
        assertEquals(RequestStatus.UNDER_REVIEW, RequestStatusFlow.nextStatus(RequestStatus.PENDING))
        assertEquals(RequestStatus.APPROVED, RequestStatusFlow.nextStatus(RequestStatus.UNDER_REVIEW))
        assertEquals(RequestStatus.COMPLETED, RequestStatusFlow.nextStatus(RequestStatus.APPROVED))
        assertNull(RequestStatusFlow.nextStatus(RequestStatus.COMPLETED))
        assertEquals(4, RequestStatus.entries.size)
    }

    @Test
    fun fullLifecycle_appendOrderedHistoryEntriesWithActorAndNote() {
        val repository = NeedRepository()
        val target = repository.needs.value.first { it.id == "need-2" }
        val initialHistory = target.statusHistory.size

        repository.updateStatus(target.id, RequestStatus.UNDER_REVIEW, "Reviewer assigned.", "Coordinator Priya")
        repository.updateStatus(target.id, RequestStatus.APPROVED, "Helper confirmed.", "Coordinator Priya")
        repository.updateStatus(target.id, RequestStatus.COMPLETED, "Assembly finished.", "Coordinator Priya")

        val updated = repository.needs.value.first { it.id == target.id }
        assertEquals(RequestStatus.COMPLETED, updated.status)
        assertTrue(updated.isCompleted)
        assertEquals(initialHistory + 3, updated.statusHistory.size)
        assertEquals(
            listOf(
                RequestStatus.COMPLETED,
                RequestStatus.APPROVED,
                RequestStatus.UNDER_REVIEW
            ),
            updated.statusHistory.take(3).map { it.status }
        )
        assertEquals("Assembly finished.", updated.statusHistory.first().note)
        assertEquals("Coordinator Priya", updated.statusHistory.first().changedBy)
        assertTrue(updated.statusHistory.all { it.timestampLabel.isNotBlank() })
    }

    @Test
    fun updateStatus_sameStatus_doesNotDuplicateHistoryOrActivity() {
        val repository = NeedRepository()
        val target = repository.needs.value.first { it.id == "need-2" }
        val initialHistory = target.statusHistory.size
        val initialActivities = repository.activities.value.size

        repository.updateStatus(target.id, target.status, "No-op update")

        assertEquals(initialHistory, repository.needs.value.first { it.id == target.id }.statusHistory.size)
        assertEquals(initialActivities, repository.activities.value.size)
    }

    @Test
    fun toggleComplete_reopensToPendingAndRestoresActiveState() {
        val repository = NeedRepository()
        val target = repository.needs.value.first { it.id == "need-3" }
        assertTrue(target.isCompleted)
        val initialHistory = target.statusHistory.size

        repository.toggleComplete(target.id)

        val reopened = repository.needs.value.first { it.id == target.id }
        assertEquals(RequestStatus.PENDING, reopened.status)
        assertFalse(reopened.isCompleted)
        assertEquals(initialHistory + 1, reopened.statusHistory.size)
        assertEquals(RequestStatus.PENDING, reopened.statusHistory.first().status)
        assertEquals("Coordinator", reopened.statusHistory.first().changedBy)
    }

    @Test
    fun seedNeeds_coverAllFourStatusesWithNonEmptyHistory() {
        val needs = NeedRepository.seedNeeds()
        val counts = RequestStatusFlow.counts(needs)

        assertEquals(4, RequestStatus.entries.count { (counts[it] ?: 0) > 0 })
        assertTrue(needs.all { it.statusHistory.isNotEmpty() })
        assertTrue(needs.all { it.statusHistory.first().status == it.status })
        assertTrue(needs.all { it.statusHistory.all { entry -> entry.changedBy.isNotBlank() } })
    }

    @Test
    fun updateStatus_defaultsNoteAndActorWhenBlank() {
        val repository = NeedRepository()
        val target = repository.needs.value.first { it.id == "need-5" }

        repository.updateStatus(target.id, RequestStatus.UNDER_REVIEW, "   ", "  ")

        val updated = repository.needs.value.first { it.id == target.id }
        assertEquals("Coordinator", updated.statusHistory.first().changedBy)
        assertEquals(NeedRepository.defaultStatusNote(RequestStatus.UNDER_REVIEW), updated.statusHistory.first().note)
    }
}
