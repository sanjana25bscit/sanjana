package com.needora.app

import com.needora.app.data.model.NeedCategory
import com.needora.app.data.model.NeedUrgency
import com.needora.app.data.model.RequestStatus
import com.needora.app.data.repository.AuthMode
import com.needora.app.data.repository.NeedRepository
import com.needora.app.data.repository.NotificationRepository
import com.needora.app.ui.navigation.NeedoraDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppIntegrationTest {

    @Test
    fun destinations_haveUniqueRoutesAndLabels() {
        val routes = NeedoraDestination.entries.map { it.route }
        assertEquals(routes.size, routes.distinct().size)
        val labels = NeedoraDestination.entries.map { it.label }
        assertEquals(labels.size, labels.distinct().size)
    }

    @Test
    fun authMode_usesLocalMemberInsteadOfDemoUser() {
        val names = AuthMode.entries.map { it.name }
        assertTrue(names.contains("LOCAL_MEMBER"))
        assertTrue(names.contains("GUEST"))
        assertTrue(names.contains("SIGNED_OUT"))
        assertTrue(!names.contains("DEMO_USER"))
    }

    @Test
    fun derivedBookmarkReminder_navigatesToSavedScreen() {
        val reminders = NotificationRepository.deriveReminders(
            pendingRequests = 2,
            lastQuizAttempt = null,
            checklistProgress = emptyMap(),
            bookmarkedCount = 3
        )
        val bookmarkReminder = reminders.firstOrNull { it.id == "reminder_bookmarks" }
        assertEquals("saved", bookmarkReminder?.targetRoute)
        val pendingReminder = reminders.firstOrNull { it.id == "reminder_pending" }
        assertEquals("manage", pendingReminder?.targetRoute)
    }

    @Test
    fun fullRequestLifecycle_submitReviewApproveCompleteAndBookmark() {
        val repo = NeedRepository()
        repo.addNeed(
            title = "Emergency Blanket Drop",
            description = "Deliver 5 warm blankets to the East Wing shelter before nightfall.",
            category = NeedCategory.ERRANDS,
            neighborhood = "Indiranagar",
            budgetLabel = "Volunteer",
            urgency = NeedUrgency.URGENT,
            requesterName = "Sanjana"
        )
        val created = repo.needs.value.first()
        assertEquals(RequestStatus.PENDING, created.status)

        repo.toggleBookmark(created.id)
        repo.updateStatus(created.id, RequestStatus.UNDER_REVIEW, "Review started", "Coordinator")
        repo.recordHumanReview(
            id = created.id,
            finalUrgency = NeedUrgency.URGENT,
            suggestedUrgency = NeedUrgency.URGENT,
            reviewerName = "Coordinator",
            note = "Confirmed urgent."
        )
        repo.updateStatus(created.id, RequestStatus.APPROVED, "Volunteer assigned", "Coordinator")
        repo.updateStatus(created.id, RequestStatus.COMPLETED, "Delivered safely", "Coordinator")

        val finalItem = repo.needs.value.first { it.id == created.id }
        assertEquals(RequestStatus.COMPLETED, finalItem.status)
        assertTrue(finalItem.isCompleted)
        assertTrue(finalItem.isBookmarked)
        assertTrue(finalItem.statusHistory.size >= 4)
    }
}
