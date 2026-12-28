package com.needora.app

import com.needora.app.data.local.ActivityLogEntity
import com.needora.app.data.local.BookmarkedRequestEntity
import com.needora.app.data.local.CachedRequestEntity
import com.needora.app.data.local.NotificationEntity
import com.needora.app.data.local.ProgressEntity
import com.needora.app.data.local.QuizResultEntity
import com.needora.app.data.local.SavedProgressDao
import com.needora.app.data.model.ActivityItem
import com.needora.app.data.model.ActivityLibrary
import com.needora.app.data.model.ActivityType
import com.needora.app.data.model.NotificationCategory
import com.needora.app.data.model.RequestStatus
import com.needora.app.data.repository.NeedRepository
import com.needora.app.data.repository.NotificationRepository
import com.needora.app.data.repository.SavedProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class SavedProgressTest {

    @Test
    fun checklistEncoding_roundTrips() {
        val items = setOf("My family knows the meeting place.", "Emergency numbers are saved in my phone.")
        val encoded = SavedProgressRepository.encodeChecklist(items)
        assertEquals(items, SavedProgressRepository.decodeChecklist(encoded))
        assertEquals(emptySet<String>(), SavedProgressRepository.decodeChecklist(""))
        assertEquals("learning_checklist_PREPAREDNESS", SavedProgressRepository.checklistKey("PREPAREDNESS"))
    }

    @Test
    fun needRepository_syncBookmarks_restoresSavedFlagsWithoutAddingActivity() {
        val repository = NeedRepository()
        val initialActivities = repository.activities.value.size
        repository.syncBookmarks(setOf("need-3", "need-6"))

        val needs = repository.needs.value
        assertEquals(setOf("need-3", "need-6"), needs.filter { it.isBookmarked }.map { it.id }.toSet())
        assertEquals(initialActivities, repository.activities.value.size)
    }

    @Test
    fun repository_seedsOnceAndPersistsActivitiesBookmarksQuizAndProgress() = runBlocking {
        val dao = FakeSavedProgressDao()
        val repository = SavedProgressRepository(dao)
        val seedActivity = ActivityItem("act-seed", "Bookmarked request", "Water kit", "Just now", ActivityType.SAVED)

        repository.seedIfNeeded(listOf(seedActivity), listOf("need-1", "need-3"))
        repository.seedIfNeeded(listOf(ActivityItem("act-other", "Ignored", "", "", ActivityType.UPDATE)), emptyList())

        assertEquals(1, repository.observeActivities.first().size)
        assertEquals("Bookmarked request", repository.observeActivities.first().first().title)
        assertEquals(ActivityType.SAVED, repository.observeActivities.first().first().type)
        assertEquals(setOf("need-1", "need-3"), repository.observeBookmarkedIds.first())

        repository.setBookmark("need-3", false)
        repository.setBookmark("need-9", true)
        assertEquals(setOf("need-1", "need-9"), repository.observeBookmarkedIds.first())

        val answers = ActivityLibrary.questions.associate { it.id to it.correctOptionIndex }
        val attempt = ActivityLibrary.buildAttempt(answers, completedAt = "2026-12-28 20:00")
        repository.saveQuizAttempt(attempt)
        assertEquals(1, repository.observeQuizResults.first().size)
        val restored = repository.observeQuizResults.first().first()
        assertEquals(100, restored.result.percentage)
        assertEquals(12, restored.reviews.size)
        assertEquals("2026-12-28 20:00", restored.completedAt)

        repository.saveProgress(SavedProgressRepository.checklistKey("PREPAREDNESS"), "Item A|Item B")
        assertEquals(
            setOf("Item A", "Item B"),
            SavedProgressRepository.decodeChecklist(
                repository.observeProgress.first()[SavedProgressRepository.checklistKey("PREPAREDNESS")]!!
            )
        )
    }

    private class FakeSavedProgressDao : SavedProgressDao {
        private val activities = MutableStateFlow<List<ActivityLogEntity>>(emptyList())
        private val quizResults = MutableStateFlow<List<QuizResultEntity>>(emptyList())
        private val bookmarks = MutableStateFlow<List<BookmarkedRequestEntity>>(emptyList())
        private val progress = MutableStateFlow<List<ProgressEntity>>(emptyList())

        override fun observeActivities(): Flow<List<ActivityLogEntity>> = activities
        override suspend fun insertActivity(activity: ActivityLogEntity) {
            activities.value = (activities.value.filterNot { it.id == activity.id } + activity)
                .sortedByDescending { it.createdAt }
        }
        override suspend fun insertActivities(activities: List<ActivityLogEntity>) {
            activities.forEach { insertActivity(it) }
        }
        override suspend fun clearActivities() {
            activities.value = emptyList()
        }

        override fun observeQuizResults(): Flow<List<QuizResultEntity>> = quizResults
        override suspend fun insertQuizResult(result: QuizResultEntity) {
            quizResults.value = listOf(result) + quizResults.value.filterNot { it.answers == result.answers }
        }
        override suspend fun clearQuizResults() {
            quizResults.value = emptyList()
        }

        override fun observeBookmarks(): Flow<List<BookmarkedRequestEntity>> = bookmarks
        override suspend fun insertBookmark(bookmark: BookmarkedRequestEntity) {
            bookmarks.value = (bookmarks.value.filterNot { it.requestId == bookmark.requestId } + bookmark)
                .sortedByDescending { it.savedAt }
        }
        override suspend fun insertBookmarks(bookmarks: List<BookmarkedRequestEntity>) {
            bookmarks.forEach { insertBookmark(it) }
        }
        override suspend fun deleteBookmark(requestId: String) {
            bookmarks.value = bookmarks.value.filterNot { it.requestId == requestId }
        }
        override suspend fun clearBookmarks() {
            bookmarks.value = emptyList()
        }

        override fun observeProgress(): Flow<List<ProgressEntity>> = progress
        override suspend fun getProgressValue(key: String): String? =
            progress.value.firstOrNull { it.key == key }?.value
        override suspend fun insertProgress(entry: ProgressEntity) {
            progress.value = (progress.value.filterNot { it.key == entry.key } + entry)
        }
        override suspend fun deleteProgress(key: String) {
            progress.value = progress.value.filterNot { it.key == key }
        }

        private val notifications = MutableStateFlow<List<NotificationEntity>>(emptyList())
        override fun observeNotifications(): Flow<List<NotificationEntity>> = notifications
        override suspend fun insertNotification(notification: NotificationEntity) {
            notifications.value = listOf(notification) +
                notifications.value.filterNot { it.id == notification.id }
        }
        override suspend fun markNotificationRead(id: String) {
            notifications.value = notifications.value.map {
                if (it.id == id) it.copy(isRead = true) else it
            }
        }
        override suspend fun markAllNotificationsRead() {
            notifications.value = notifications.value.map { it.copy(isRead = true) }
        }
        override suspend fun deleteNotification(id: String) {
            notifications.value = notifications.value.filterNot { it.id == id }
        }
        override suspend fun clearNotifications() {
            notifications.value = emptyList()
        }

        private val cachedRequests = MutableStateFlow<List<CachedRequestEntity>>(emptyList())
        override fun observeCachedRequests(): Flow<List<CachedRequestEntity>> = cachedRequests
        override suspend fun insertCachedRequest(request: CachedRequestEntity) {
            cachedRequests.value = listOf(request) +
                cachedRequests.value.filterNot { it.id == request.id }
        }
        override suspend fun insertCachedRequests(requests: List<CachedRequestEntity>) {
            requests.forEach { insertCachedRequest(it) }
        }
    }

    @Test
    fun notificationRepository_startsEmptyAndRecordsOnlyRealEvents() = runBlocking {
        val repository = NotificationRepository(FakeSavedProgressDao())
        assertEquals(emptyList<Any>(), repository.notifications.first())

        repository.recordStatusChange(
            requestId = "need-1",
            requestTitle = "Water delivery",
            previousStatus = RequestStatus.PENDING,
            newStatus = RequestStatus.APPROVED,
            note = "Volunteer assigned",
            actor = "Coordinator"
        )
        repository.recordCriteriaUpdate("Weights updated.")
        repository.recordQuizResult(ActivityLibrary.buildAttempt(emptyMap(), isFinalized = false))
        assertEquals(2, repository.notifications.first().size)

        repository.recordQuizResult(
            ActivityLibrary.buildAttempt(
                ActivityLibrary.questions.associate { it.id to it.correctOptionIndex },
                completedAt = "2026-12-28 20:00"
            )
        )
        repository.recordChecklistMilestone("PREPAREDNESS", 5)
        val items = repository.notifications.first()
        assertEquals(4, items.size)
        assertEquals(NotificationCategory.ACTIVITY_REMINDER, items.first().category)
        assertEquals("Checklist complete: PREPAREDNESS", items.first().title)
        assertEquals("request_details/need-1", items.last().targetRoute)
        assertEquals(NotificationCategory.STATUS_CHANGE, items.last().category)

        repository.markRead(items.first().id)
        assertEquals(1, repository.notifications.first().count { it.isRead })
        repository.markAllRead()
        assertEquals(0, repository.notifications.first().count { !it.isRead })
        repository.dismiss(items.first().id)
        assertEquals(3, repository.notifications.first().size)
        repository.clearAll()
        assertEquals(emptyList<Any>(), repository.notifications.first())
    }

    @Test
    fun deriveReminders_reflectOnlyRealState() {
        assertEquals(
            emptyList<Any>(),
            NotificationRepository.deriveReminders(0, null, emptyMap(), 0)
        )
        val checklist = mapOf(
            SavedProgressRepository.checklistKey("PREPAREDNESS") to "Step 1|Step 2"
        )
        val reminders = NotificationRepository.deriveReminders(
            pendingRequests = 2,
            lastQuizAttempt = ActivityLibrary.buildAttempt(emptyMap(), completedAt = "2026-12-28 20:00"),
            checklistProgress = checklist,
            bookmarkedCount = 1
        )
        assertEquals(4, reminders.size)
        assertEquals("reminder_pending", reminders[0].id)
        assertEquals("manage", reminders[0].targetRoute)
        assertEquals("reminder_checklist_${checklist.keys.first()}", reminders[1].id)
        assertEquals("reminder_quiz_practice", reminders[2].id)
        assertEquals("reminder_bookmarks", reminders[3].id)
    }
}
