package com.needora.app

import com.needora.app.data.model.NeedCategory
import com.needora.app.data.model.NeedItem
import com.needora.app.data.model.NeedUrgency
import com.needora.app.data.model.RequestStatus
import com.needora.app.data.model.ReviewStatus
import com.needora.app.data.model.StatusHistoryEntry
import com.needora.app.data.network.OfflinePolicy
import com.needora.app.data.repository.NeedRepository
import com.needora.app.data.repository.SavedProgressRepository
import com.needora.app.data.repository.toCachedEntity
import com.needora.app.data.repository.toNeedItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineSupportTest {

    @Test
    fun statusHistory_encodesAndDecodesFullTimeline() {
        val entries = listOf(
            StatusHistoryEntry(
                status = RequestStatus.COMPLETED,
                timestampLabel = "28 Dec 2026, 09:30 PM",
                note = "Delivered kit safely",
                changedBy = "Coordinator Priya"
            ),
            StatusHistoryEntry(
                status = RequestStatus.PENDING,
                timestampLabel = "28 Dec 2026, 08:00 AM",
                note = "Initial request submitted",
                changedBy = "Sanjana"
            )
        )
        val encoded = SavedProgressRepository.encodeStatusHistory(entries)
        val decoded = SavedProgressRepository.decodeStatusHistory(encoded)
        assertEquals(entries, decoded)
    }

    @Test
    fun cachedRequestEntity_roundTripsNeedItemWithCompletedAndReviewState() {
        val original = NeedItem(
            id = "offline-1",
            title = "Water supply kit",
            description = "Two crates for community shelter.",
            category = NeedCategory.ERRANDS,
            neighborhood = "Jayanagar",
            budgetLabel = "Volunteer",
            urgency = NeedUrgency.URGENT,
            isBookmarked = true,
            isCompleted = true,
            postedBy = "Sanjana",
            isMine = true,
            status = RequestStatus.COMPLETED,
            priorityReason = "Verified urgent need",
            submittedDateLabel = "28 Dec 2026, 09:00 AM",
            statusHistory = listOf(
                StatusHistoryEntry(
                    status = RequestStatus.COMPLETED,
                    timestampLabel = "28 Dec 2026, 11:00 AM",
                    note = "Completed offline-synced entry",
                    changedBy = "Coordinator"
                )
            ),
            reviewStatus = ReviewStatus.CONFIRMED,
            reviewedBy = "Coordinator",
            reviewNote = "Confirmed priority"
        )
        val restored = original.toCachedEntity(1000L).toNeedItem()
        assertEquals(original, restored)
    }

    @Test
    fun hydrateFromCache_restoresOfflineRequestsIncludingCompletedOnes() {
        val repository = NeedRepository()
        val cached = listOf(
            NeedRepository.seedNeeds().first().copy(
                id = "cached-done-1",
                status = RequestStatus.COMPLETED,
                isCompleted = true,
                isBookmarked = true
            )
        )
        repository.hydrateFromCache(cached)
        assertEquals(1, repository.needs.value.size)
        assertTrue(repository.needs.value.first().isCompleted)
        assertTrue(repository.needs.value.first().isBookmarked)

        // Authoritative bookmark set from Room overrides stale cached flag
        repository.hydrateFromCache(cached, bookmarkedIds = emptySet())
        assertTrue(!repository.needs.value.first().isBookmarked)
    }

    @Test
    fun offlinePolicy_listsBothAvailableAndUnavailableFeaturesClearly() {
        assertTrue(OfflinePolicy.availableOfflineFeatures.isNotEmpty())
        assertTrue(OfflinePolicy.unavailableOnlineFeatures.isNotEmpty())
    }
}
